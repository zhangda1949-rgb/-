# Nova AI — Android starter (v0.1.0)

A Kotlin + Jetpack Compose Android client with an animated dark interface.

## Included
- Animated Nova interface and Compose UI
- Text input and conversation layout
- Basic connection/error handling
- Optional FastAPI backend proxy

## Build
See [README-CLOUD-BUILD.md](README-CLOUD-BUILD.md) for cloud APK build instructions.

## AI connection status
The app can be built and installed without an API key, but live AI replies require a reachable compatible HTTPS backend. The included FastAPI backend calls the OpenAI Responses API and requires a separately configured server-side API key. A ChatGPT subscription and API billing are separate. No key is bundled in this repository or APK.

## Security
Do not expose the included unauthenticated backend publicly. Add authentication, rate limiting, quotas, and abuse protection before deployment. Do not place secrets in the Android app or repository.
