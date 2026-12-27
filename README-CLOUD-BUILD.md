# Nova AI — Cloud APK build

GitHub Actions builds a debug APK in the cloud. No local Android Studio is required.

## Build
1. Open the repository's **Actions** tab.
2. Select **Build Nova AI APK** and choose **Run workflow** (a push to main also starts a build).
3. When successful, open the run and download the **NovaAI-debug-apk** artifact.
4. Extract the artifact and install `app-debug.apk` on your Android phone.

## Important limitation
This starter APK can be built and installed without an API key, but actual AI replies require a reachable HTTPS backend. The included FastAPI backend currently calls the OpenAI Responses API and therefore requires a separately configured OpenAI API key on the server. A ChatGPT Plus subscription does not include API usage. Since no API key is being configured, the app's chat requests will show a connection/configuration error until a compatible backend is provided.

Do not put API keys in Android source, APKs, GitHub files, or chat messages. Keep secrets in the backend host's environment variables.

## Security
The included backend is a development starter, not a hardened public service. Add authentication, rate limits, quotas, request-size limits, abuse protection, and secret management before exposing it publicly. Do not deploy the unauthenticated `/chat` endpoint as a public service.

## Current scope
Animated Compose interface and basic text chat client. Streaming, image upload, local chat history, and voice are not implemented. This is a debug APK, not a signed production release.
