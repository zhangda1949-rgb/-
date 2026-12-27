package com.novaai.app.data

import com.novaai.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class ChatRequest(val message: String, val history: List<ChatTurn> = emptyList())
data class ChatTurn(val role: String, val content: String)
data class ChatReply(val text: String)

interface ChatApi {
    @POST("chat")
    suspend fun chat(@Body request: ChatRequest): ChatReply
}

object ApiClient {
    val api: ChatApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.CHAT_API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatApi::class.java)
    }
}
