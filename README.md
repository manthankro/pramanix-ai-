# Pramanix

An engineering workspace for web and Android. Pramanix turns a goal into a bounded sequence of investigation and drafting steps, using project context and real source-reading tools.

## What it does

- **Agent studio:** plan, read evidence, create draft files, and explain conclusions. Every tool call is visible. Stop a run at any time; completed drafts remain available.
- **Repository intelligence:** inspect public GitHub metadata, directory listings, and source files. Statistics come from GitHub rather than sample data.
- **Project builder:** draft specifications, acceptance criteria, architecture decisions, and implementation roadmaps.
- **Workspace:** edit project files and notes, manage tasks, and save reviewed artifacts. Web exports files and project backups; Android supports projects, local persistence, and sharing.
- **Code review:** inspect supplied code, discuss complexity, propose changes, and draft regression tests. Code is not executed.
- **Viva practice:** contextual questions, answer evaluation, and follow-up questions across a conversation.
- **Engineering tutor:** worked examples and adaptive explanations.
- **Study notes:** extract text from PDFs or use source documents to create notes, flashcards, and practice questions.
- **Research desk:** look up real publication metadata through Crossref and compare supplied sources. Publication metadata is not proof of a paper's findings.
- **Career coach:** grounded resume revisions and interview practice without invented achievements.
- **Conversation:** follow-up questions retain recent conversation context.

These are specialist instructions over the same tool-using agent engine. They require a working Groq connection; the app does not substitute canned answers when inference fails.

## Web development

Use Node.js 22.18+ (Node 24 recommended) and npm. The lockfile is committed.

```bash
npm ci
npm run server
# In another terminal:
npm run dev
```

Vite listens on port 3000 and proxies `/api` to Express on port 3001. `PORT` changes the Express port; update the Vite proxy too if you change it.

Open Settings and provide a Groq key, or configure `GROQ_API_KEY` in the server environment. Keys entered in the web UI go directly to Groq and stay in memory unless you explicitly choose to remember them in browser storage. Server keys never enter the frontend bundle. Use **Test connection** to verify actual inference. A health response reporting a configured key does not validate it.

Supported models: `llama-3.3-70b-versatile` and `llama-3.1-8b-instant`. No key is needed to edit projects or run mocked tests.

```bash
npm run typecheck
npm test
npm run build
npm run test:e2e
```

Browser tests use a system Chromium if available (or `PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH`); otherwise install Playwright Chromium with `npx playwright install chromium`. Tests cover desktop and phone viewports. Provider responses are explicitly mocked in browser tests; unit tests exercise agent sequencing, validation, tool failure, cancellation, bounded execution, and provider error handling.

### Deployment

Netlify uses `netlify.toml`, `dist`, and `netlify/functions`. Vercel uses `/api/groq/chat.ts`; the web client uses the portable `/api/groq/chat` route. Local, Netlify, and Vercel handlers share request validation and provider behavior in `shared/chat.ts`.

For a shared deployment, set `GROQ_API_KEY` securely and configure platform authentication, request quotas, and distributed rate limiting before exposing a shared paid key publicly. Express has a per-process 30-request/minute/IP limit; serverless handlers need platform rate limiting. An agent may make up to ten inference calls per run. This project does not provide multi-user authentication or cloud synchronization.

## Android development

Use JDK 21, Android SDK platform 35, build tools 36.0.0, and the committed Gradle 9.3.1 wrapper. The wrapper verifies its distribution checksum.

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. Android 6.0 (API 23) or newer is required. Debug builds use standard local Android debug signing. Release builds require your own signing configuration; the repository does not sign releases with a debug key.

Android provides the same bounded action protocol, workspace/repository reading, Crossref lookup, draft review, follow-up context, cancellation, PDF/text import, and source-grounded specialist modes. Projects and completed module conversations persist on device. Groq keys are encrypted with an Android Keystore key. Application backup and cleartext network traffic are disabled. Uninstalling the app removes local data.

Native JVM tests use scripted model responses and do not verify real Groq access, hardware-backed Keystore behavior, device rendering, or Android lifecycle behavior. Validate those on a physical device or emulator before a store release.

## Agent boundaries and data

The model chooses JSON actions from a fixed allowlist: plan, read a workspace file, read a connected public GitHub repository, search publication metadata, create a draft artifact, or finish. Each run has a ten-turn limit and bounded context. Tool failures are returned to the agent for recovery and remain visible in the activity log. Sources are treated as untrusted reference data.

The agent cannot run code, deploy services, edit arbitrary files, or push to GitHub. Artifacts change the local workspace only when a user saves them. Generated code and citations need review. There is no claim of flawless output or measured performance without evidence.

Source text, relevant project context, and recent conversation are sent to Groq when running the agent. Public repository requests go to `api.github.com`; research metadata requests go to `api.crossref.org`. Do not add documents you are not permitted to send to your configured provider.

PDFs need an extractable text layer. OCR, speech recognition, arbitrary web browsing, private repository authentication, background scheduling, cross-device sync, and autonomous deployments are not implemented. Web PDFs are limited to 10 MB / 100 pages / 150,000 extracted characters; text uploads are limited to 150 KB. Android document imports use similar limits.

See [VALIDATION.md](VALIDATION.md) for the checks performed for this release and remaining release gates.
