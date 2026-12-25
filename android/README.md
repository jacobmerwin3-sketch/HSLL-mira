# Mira AI Android app

This Android app is an early, provider-neutral chat client for OpenAI-compatible `/chat/completions` endpoints.

## Run
1. Build the Android app with the repository's Android CI workflow or Android Studio.
2. Install the generated debug APK on an Android device.
3. Enter an HTTPS API base URL ending in `/v1` (or the compatible API prefix), a model ID, and an optional API key.
4. Test the connection, then send a message.

The app calls `POST {baseUrl}/chat/completions` with a non-streaming chat-completions JSON body. It does not proxy through Mira servers. The endpoint receives conversation content and, if entered, the bearer key.

## Security and limits
- Use HTTPS for remote hosts. Only Android emulator loopback HTTP addresses are allowed by the app's URL guard.
- The API key and chat history remain in app memory only; they are not persisted by this preview.
- Do not enter credentials for an untrusted endpoint. A remote endpoint receives prompts and conversation context.
- This preview does not yet provide local model inference, streaming, attachments, voice, multimodal input, account sync, encrypted persistent memory, or verified age credentials.
- Adult/EDU policy and HSE verifier integration are not yet wired into the Android chat UI. The SDK's typed age evidence is a test seam, not proof.
- Do not use this preview as a production minor-safety or age-assurance control.
