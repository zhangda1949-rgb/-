import os
from typing import List, Literal

import httpx
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Nova AI API")

class Turn(BaseModel):
    role: Literal["user", "assistant"]
    content: str

class ChatRequest(BaseModel):
    message: str
    history: List[Turn] = Field(default_factory=list)

class ChatReply(BaseModel):
    text: str

@app.get("/health")
async def health():
    return {"ok": True}

@app.post("/chat", response_model=ChatReply)
async def chat(body: ChatRequest):
    key = os.getenv("OPENAI_API_KEY")
    if not key:
        raise HTTPException(503, "Server API key is not configured")
    inputs = [{"role": turn.role, "content": turn.content} for turn in body.history[-12:]]
    inputs.append({"role": "user", "content": body.message})
    payload = {"model": os.getenv("OPENAI_MODEL", "gpt-5"), "input": inputs}
    async with httpx.AsyncClient(timeout=90) as client:
        try:
            response = await client.post(
                "https://api.openai.com/v1/responses",
                headers={"Authorization": f"Bearer {key}"},
                json=payload,
            )
            response.raise_for_status()
        except httpx.HTTPStatusError as exc:
            raise HTTPException(exc.response.status_code, exc.response.text[:1000])
        except httpx.HTTPError as exc:
            raise HTTPException(502, str(exc))
    data = response.json()
    chunks = [
        part.get("text", "")
        for item in data.get("output", [])
        for part in item.get("content", [])
        if part.get("type") == "output_text"
    ]
    return ChatReply(text="\n".join(chunks) or "模型没有返回文本内容。")
