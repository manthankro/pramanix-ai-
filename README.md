<div align="center">

<img src="docs/assets/pramanix-banner.svg" alt="PRAMANIX AI by Pramanix Labs — Intelligence. Innovation. Beyond Limits. An AI engineering workspace for web and Android." width="100%" />

# PRAMANIX AI

**Intelligence. Innovation. Beyond Limits.**

An AI-powered product by **Pramanix Labs**.\
Turn engineering questions and source material into clear plans, informed reviews, and useful drafts.

[![Web and Android checks](https://github.com/manthankro/pramanix-ai-/actions/workflows/validate.yml/badge.svg?branch=feat%2Fagentic-studio)](https://github.com/manthankro/pramanix-ai-/actions/workflows/validate.yml)
[![CI](https://github.com/manthankro/pramanix-ai-/actions/workflows/ci.yml/badge.svg?branch=feat%2Fagentic-studio)](https://github.com/manthankro/pramanix-ai-/actions/workflows/ci.yml)
[MIT licensed](LICENSE)

<img src="docs/assets/technology-stack.svg" alt="Powered by React 19, TypeScript, Vite 6, Tailwind CSS 4, Kotlin, Jetpack Compose, Groq API, and Node.js 24." width="720" />

[Explore the product](#capabilities) · [See the interface](#interface) · [Get started](#installation) · [Architecture](#architecture) · [Contribute](#contributing)

</div>

<a href="docs/assets/agent-studio.png"><img src="docs/assets/agent-studio.png" alt="Actual Pramanix AI web studio: module navigation, starter goals, project context, and the agent composer." width="100%" /></a>

<p align="center"><sub>The actual web studio. Choose a goal, add context, and follow the work as it happens.</sub></p>

> **Current scope:** a working development release with web and Android builds, automated tests, and a bounded agent workflow. Live inference requires a valid Groq key. Production deployment and Android device validation remain separate release gates; see [validation evidence](VALIDATION.md).

## Explore

[About](#about) · [Vision & mission](#vision-and-mission) · [The problem](#the-problem) · [The solution](#our-solution) · [Capabilities](#capabilities) · [Interface](#interface) · [How it works](#how-it-works) · [Architecture](#architecture) · [Stack](#technology-stack) · [Structure](#repository-structure) · [Installation](#installation) · [Configuration](#configuration) · [Local development](#running-locally) · [API](#api-reference) · [Models & tools](#models-and-tools) · [Security](#security-and-privacy) · [Testing](#testing) · [Deployment](#deployment) · [Roadmap](#roadmap) · [Contributing](#contributing) · [License](#license) · [Contact](#pramanix-labs-and-contact)

## About

Pramanix AI is an engineering workspace that brings project context, source investigation, and AI-assisted drafting into one place. It supports developers and learners working through architecture decisions, code reviews, research questions, study material, and project defenses.

The product has a **React web studio** and a **native Kotlin Android app**. Each implements a tool-using agent loop: the model proposes an action, the client validates and performs an allowed operation, and the result informs the next step. Users can inspect the activity and review generated files before saving them.

The result is a workspace for developing an idea with context—not just receiving an isolated answer.

## Vision and mission

**Our vision:** make thoughtful, rigorous engineering assistance more accessible.

**Our mission:** connect AI reasoning with a user's actual project material, make the work understandable, and help people turn questions into artifacts they can examine, improve, and use.

## The problem

Engineering work rarely begins with a perfect prompt. Requirements live in notes, implementation details live in repositories, and supporting evidence lives in documents. Moving between them can make it difficult to:

- Get advice that reflects the project's actual constraints.
- Separate source-backed observations from model assumptions.
- Understand which actions an AI assistant performed.
- Turn a useful conversation into an editable specification, review, or study resource.

## Our solution

Pramanix AI combines **project context**, **bounded tool use**, and **human review**.

| Principle                | What the product provides                                                           |
| ------------------------ | ----------------------------------------------------------------------------------- |
| Work from context        | Read selected workspace files, public GitHub content, and publication metadata.     |
| Make progress visible    | Show plans, tool activity, failures, and completion state.                          |
| Deliver something useful | Create draft specifications, code suggestions, research notes, and study resources. |
| Keep the user involved   | Preview, save, download, or share artifacts; stop an agent run when needed.         |

The specialist modes use the same underlying agent engine with task-specific instructions. They do not run independently trained models or silently substitute canned answers when inference fails.

## Capabilities

**Ten AI workflows. One project workspace.**

| Workflow                    | Implemented capability                                                                                                    |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------- |
| **Agent studio**            | Investigate an engineering goal, plan next steps, use source-reading tools, and create drafts.                            |
| **Repository intelligence** | Read public GitHub metadata, directory listings, and text files; use actual repository evidence.                          |
| **Project builder**         | Draft scope, architecture, requirements, acceptance criteria, milestones, and risks.                                      |
| **Code review**             | Inspect supplied code; discuss correctness, security, and complexity; propose changes and tests.                          |
| **Viva practice**           | Ask contextual defense questions, evaluate supplied answers, and continue with follow-up questions.                       |
| **Engineering tutor**       | Explain concepts with worked examples, misconceptions, and understanding checks.                                          |
| **Study notes**             | Use PDF text or uploaded source material to draft notes, flashcards, and practice questions.                              |
| **Research desk**           | Search Crossref publication metadata and compare supplied sources without treating metadata as full-paper evidence.       |
| **Career coach**            | Review resumes, refine project descriptions, and practice interviews using supplied experience.                           |
| **Conversation**            | Carry recent conversation context into follow-up questions.                                                               |
| **Project workspace**       | Edit files and notes, manage tasks, and retain reviewed artifacts locally. AI is not required for these local operations. |

### Platform capabilities

| Capability                              | Web studio                                      | Android app                                |
| --------------------------------------- | ----------------------------------------------- | ------------------------------------------ |
| Bounded agent loop and visible activity | Implemented                                     | Implemented                                |
| Public GitHub and Crossref tools        | Implemented                                     | Implemented                                |
| PDF/text import                         | PDF.js text extraction                          | PDFBox Android text extraction             |
| Draft review and saving                 | Preview, save, download                         | Preview, save, share                       |
| Project storage                         | Browser storage; project JSON export            | On-device preferences; project selection   |
| Provider key handling                   | Memory by default; optional browser persistence | Encryption with an Android Keystore key    |
| Interface validation                    | Desktop and phone browser tests                 | Build and JVM tests; device checks pending |

**Document limits:** web imports accept text-layer PDFs up to 10 MB / 100 pages / 150,000 extracted characters, and text files up to 150 KB. Android document imports are capped at 10 MB / 150,000 characters, with a 100-page PDF limit. Draft artifacts are capped at 20,000 characters. Browser/device data is local; export a web project backup before clearing site data, and remember that uninstalling the Android app removes its local data.

**Boundaries:** generated code is not executed. The agent cannot deploy services, push to GitHub, or edit arbitrary system files. Scanned PDFs need OCR, which is not implemented. Model-generated conclusions and scores require review.

## Interface

The following are **screenshots of the running application**, not concept renders. The workspace image uses manually entered example project notes and tasks; it does not imply a completed AI run.

<table>
  <tr>
    <th align="left">Project workspace</th>
    <th align="left">Responsive web studio</th>
  </tr>
  <tr>
    <td width="75%" valign="top"><a href="docs/assets/project-workspace.png"><img src="docs/assets/project-workspace.png" alt="Pramanix project workspace with editable project details, engineering notes, tasks, and a source file." width="100%" /></a></td>
    <td width="25%" valign="top"><a href="docs/assets/mobile-web.png"><img src="docs/assets/mobile-web.png" alt="Pramanix web studio at a phone-sized viewport, with starter goals and the agent composer." width="100%" /></a></td>
  </tr>
</table>

The phone preview shows the responsive **web application**. Native Android device screenshots are not included because device rendering has not yet been validated. The official [Pramanix logo](assets/pramanix-logo.jpg) is reused unchanged in the brand banner.

## How it works

1. **Set the context.** Add project details, notes, a public repository, or source documents.
2. **Choose a workflow.** Describe the outcome you need, such as a review or a specification.
3. **Follow the agent.** The client validates model-proposed actions and records tool activity. Source results inform subsequent turns.
4. **Review the result.** Read the response, inspect draft files, and check the underlying evidence.
5. **Keep what helps.** Save artifacts into the workspace, download them on web, or share them on Android. Follow up with another question.

Every run is limited to **ten model turns**. Tool failures remain visible and are returned to the agent for recovery. The web engine also makes one repair attempt for a malformed action response. Context and file sizes are bounded; this is not an unbounded background agent.

## Architecture

### Product architecture

```mermaid
flowchart LR
    Web["Web studio<br/>React + TypeScript"]
    Android["Android app<br/>Kotlin + Compose"]
    Engine["Client-side agent loop<br/>Validate · act · observe<br/>Up to ten model turns"]
    Context["Local project context<br/>Files · notes · tasks"]
    Tools["Reading tools<br/>GitHub · Crossref<br/>Workspace files"]
    API["Web API bridge<br/>Express / Netlify / Vercel"]
    Groq["Groq inference<br/>Llama 3.3 70B / 3.1 8B"]
    Draft["Answer + draft artifacts<br/>User review before saving"]

    Web --> Engine
    Android --> Engine
    Context <--> Engine
    Engine <--> Tools
    Engine <-->|"Browser / Android key"| Groq
    Engine -->|"Web server key"| API
    API <--> Groq
    Engine --> Draft
    Draft -->|"Explicit save"| Context

    classDef core fill:#0b1730,stroke:#3b82f6,color:#e6f2ff
    classDef service fill:#0c202d,stroke:#22d3ee,color:#e6f2ff
    class Engine,Web,Android,API core
    class Groq,Tools,Context,Draft service
```

The two clients implement equivalent action protocols; they do not share one server-side agent process. The web API is a completion bridge, while tool orchestration runs in the clients.

### AI request-to-response workflow

```mermaid
sequenceDiagram
    actor User
    participant Client as Web / Android agent
    participant Model as Groq model
    participant Tool as Allowed reading tool
    participant Workspace as Local workspace

    User->>Client: Goal, context, and selected workflow
    Client->>Workspace: Read project context
    loop Until finish, stop, or ten turns
        Client->>Model: Instructions and bounded conversation
        Note over Client,Model: Web may use the server API bridge
        Model-->>Client: JSON action proposal
        Client->>Client: Validate the action and arguments
        alt Read workspace, GitHub, or Crossref
            Client->>Tool: Perform the permitted read
            Tool-->>Client: Observation or error
            Client->>Client: Record visible activity for the next turn
        else Create an artifact
            Client-->>User: Show a draft for review
        else Finish
            Client-->>User: Findings, evidence, and limitations
        end
    end
    User->>Client: Save a reviewed artifact
    Client->>Workspace: Persist the selected draft
```

This is a JSON action protocol implemented in application code, not a claim of native model function calling, sandboxed code execution, or a third-party agent framework.

## Technology stack

| Layer                | Technologies in the repository                                              |
| -------------------- | --------------------------------------------------------------------------- |
| Web interface        | React 19, TypeScript, Vite 6, Tailwind CSS 4, Lucide icons                  |
| Rich responses       | React Markdown and remark-gfm                                               |
| API server           | Node.js, Express 4, dotenv, shared request validation                       |
| AI inference         | Groq's OpenAI-compatible chat-completions endpoint; configured Llama models |
| Source investigation | GitHub REST API and Crossref REST API                                       |
| Document extraction  | PDF.js on web; PDFBox Android on native                                     |
| Android interface    | Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, coroutines       |
| Native build         | Android Gradle Plugin 9.1.1; checksum-pinned Gradle 9.3.1 wrapper; JDK 21   |
| Quality checks       | TypeScript, Node test runner through tsx, Playwright Chromium, JUnit        |
| Hosting adapters     | Netlify Functions and Vercel Node handlers                                  |
| Automation           | GitHub Actions for web checks, Android build/tests, and debug APK upload    |

No LangChain, vector database, local LLM runtime, or alternative inference provider is integrated in the current execution path.

## Repository structure

```text
pramanix-ai-/
├── src/
│   ├── App.tsx                    # Web studio, workspace, and settings
│   ├── agent/
│   │   ├── engine.ts              # Action loop, GitHub, and Crossref tools
│   │   ├── provider.ts            # Direct Groq or server-bridge transport
│   │   ├── documents.ts           # PDF text extraction
│   │   ├── storage.ts             # Local persistence and downloads
│   │   └── types.ts               # Workflows and shared web data types
│   └── components/icons.ts        # Selected UI icons
├── app/src/main/                  # Native Android application
│   └── java/com/aistudio/pramanix/
│       ├── data/                  # Agent engine, provider, models, persistence
│       └── ui/                    # Compose screens, components, ViewModel, theme
├── app/src/test/                  # Native agent JVM tests
├── shared/                       # Web API validation and provider behavior
├── server.ts                     # Local Express API
├── api/                          # Vercel handlers
├── netlify/functions/             # Netlify handlers
├── tests/                        # Web unit tests, browser tests, PDF fixture
├── assets/pramanix-logo.jpg       # Official Pramanix brand asset
├── docs/assets/                   # Brand banner and real product screenshots
├── .github/workflows/             # Both CI workflows
├── gradle/                       # Version catalog and pinned wrapper
├── .env.example                  # Configuration template; includes legacy fields
├── DEPLOYMENT.md                 # Hosting and distribution instructions
└── VALIDATION.md                 # Validation evidence and release gates
```

## Installation

### Prerequisites

| Target       | Required tools                                                                                |
| ------------ | --------------------------------------------------------------------------------------------- |
| Web          | Node.js **24 recommended**; Node 22.18+ is documented for development. npm and Git.           |
| Android      | **JDK 21**, Android SDK platform **35**, build tools **36.0.0**; the included Gradle wrapper. |
| AI workflows | A valid [Groq API key](https://console.groq.com/keys) with access to a supported model.       |

You can edit the workspace and run deterministic automated tests without a Groq key.

### Get the code

```bash
git clone https://github.com/manthankro/pramanix-ai-.git
cd pramanix-ai-
# The agentic studio release is currently on this branch.
git switch feat/agentic-studio
npm ci
```

If the repository is already checked out, use that checkout. CI uses Node 24 and frozen installation through `npm ci`.

### Configure AI access

Choose one route:

- **Personal key:** start the app, open **Settings**, enter your Groq key, and use **Test connection**. No `.env` file is needed for this route.
- **Server key:** copy the template below, enter the key in your local `.env` or hosting secret settings, and start the API server. Never commit the real value.

```bash
cp .env.example .env
```

## Configuration

The active application reads these values:

| Variable       | Purpose                     | Default / behavior                                                                                      |
| -------------- | --------------------------- | ------------------------------------------------------------------------------------------------------- |
| `GROQ_API_KEY` | Server-side Groq credential | Optional for workspace use; required for server-key inference. A request's bearer key takes precedence. |
| `PRAMANIX_SERVER_ACCESS_TOKEN` | Shared server-key access | Required separate random 32–256 character token for server-key inference; enter in browser Settings; memory only. |
| `GROQ_MODEL`   | Backend model fallback      | `llama-3.3-70b-versatile`; an explicit request model takes precedence.                                  |
| `PORT`         | Express listening port      | `3001`; Vite's API proxy targets this port by default.                                                  |
| `DISABLE_HMR`  | Vite development behavior   | Set to `true` to disable HMR and file watching.                                                         |

A minimal local configuration is:

```dotenv
# Fill the value locally; never commit an actual credential.
GROQ_API_KEY=
PRAMANIX_SERVER_ACCESS_TOKEN=
GROQ_MODEL=llama-3.3-70b-versatile
PORT=3001
```

Only Groq is integrated for inference. The template contains only implemented settings; legacy provider and GitHub-token fields have been removed. Public GitHub reads remain unauthenticated. Express's limiter is fixed at **30 inference requests per minute per IP per process**; one agent run can issue multiple requests. Configure deployment-level authentication, quotas and rate limits before sharing a server key publicly.

For a managed outbound proxy, Node 24 supports `NODE_USE_ENV_PROXY=1` **before the server process starts**. Preserve the provided proxy and CA trust; never disable TLS verification. Android uses its own in-app model/key settings rather than this `.env` file.

## Running locally

### Web studio

Start the API in one terminal:

```bash
npm run server
```

Start the frontend in another:

```bash
npm run dev
```

Open `http://localhost:3000`. Vite proxies `/api` requests to Express at `http://localhost:3001`. If you change `PORT`, also update the proxy target in [vite.config.ts](vite.config.ts).

**Try a first workflow:** open Workspace, add a short project description and a source file, then return to Agent studio. Ask: “Read my source material and draft an implementation plan with acceptance criteria.” Inspect the activity and review any artifact before saving it.

### Native Android

Point `ANDROID_HOME` at your installed SDK and ensure `JAVA_HOME` points to JDK 21:

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows, use `gradlew.bat` and configure the equivalent environment variables. Open the repository in Android Studio to run it on a device or emulator.

- Minimum supported version: **Android 6.0 / API 23**.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Enter the Groq key in the app's settings; the Android client calls Groq directly.
- The web Express server is not required for the native app.

## API reference

The web app exposes a small API bridge. Its handlers share the implementation in [shared/chat.ts](shared/chat.ts).

| Method | Endpoint         | Behavior                                                                                                     |
| ------ | ---------------- | ------------------------------------------------------------------------------------------------------------ |
| `GET`  | `/api/health`    | Reports service status, whether a server key exists, and the configured model. It does not test credentials. |
| `POST` | `/api/groq/chat` | Validates conversation input, forwards it to Groq, and returns a reply.                                      |

With the server key and separate access token configured, replace the access-token placeholder locally in this representative request:

```bash
curl http://localhost:3001/api/groq/chat \
  -H 'Content-Type: application/json' \
  -H 'X-Pramanix-Access-Token: <deployment-access-token>' \
  -d '{
    "model": "llama-3.3-70b-versatile",
    "messages": [
      {"role": "user", "content": "Explain the trade-offs of a database index."}
    ]
  }'
```

Response shape—the reply below is a placeholder, not a captured model response:

```json
{
  "reply": "<model-generated response>",
  "model": "llama-3.3-70b-versatile"
}
```

<details>
<summary><strong>Request limits, compatibility, and errors</strong></summary>

- `messages` accepts 1–24 messages with roles `system`, `user`, or `assistant`; at least one must have role `user`.
- Content must be nonempty, at most 60,000 characters per message and 100,000 characters in total.
- The legacy `{ "systemPrompt": "...", "userPrompt": "...", "model": "..." }` shape is also accepted.
- An optional `Authorization: Bearer <user-key>` header overrides the configured server key. Store credentials securely; do not include them in public examples or issues.
- Express and the Netlify handler enforce a 256 KB request-body limit. Hosting platforms may impose additional limits.
- `401`: shared deployment access token missing/incorrect. `503`: shared access token not configured (32–256 characters).
- `400`: malformed input or unsupported model. `413`: body too large where enforced. `429`: local or provider rate limit. `502`: upstream failure, rejected credential, or empty provider output. `503`: no configured key. Unexpected handler errors return `500`.
- Serverless handlers return `405` for unsupported methods.

This endpoint is not a public API for executing agent tools. The client supplies the action protocol and performs permitted operations.

</details>

## Models and tools

### Implemented inference

| Provider | Model identifier          | Selection                             |
| -------- | ------------------------- | ------------------------------------- |
| Groq     | `llama-3.3-70b-versatile` | Default model in the current clients. |
| Groq     | `llama-3.1-8b-instant`    | Alternative available in settings.    |

Requests use `https://api.groq.com/openai/v1/chat/completions`. The OpenAI-compatible API format does **not** mean the OpenAI service is integrated. Model availability and account quotas are controlled by Groq; use **Test connection** to confirm access. No latency or output-quality benchmark is claimed here.

### Allowed agent actions

| Action            | Actual operation                                                                       |
| ----------------- | -------------------------------------------------------------------------------------- |
| `plan`            | Record a short plan in the activity log.                                               |
| `workspace_read`  | Read a named file from the active local project.                                       |
| `github_read`     | Read metadata, directories, or text files from the connected public GitHub repository. |
| `research_search` | Retrieve up to five publication metadata records from Crossref.                        |
| `artifact`        | Create a draft file for the user's review; it is not automatically applied.            |
| `finish`          | Return the final answer, including evidence and limitations.                           |

GitHub requests use `api.github.com`; research lookup uses `api.crossref.org`. Unauthenticated service limits apply. Crossref metadata can establish bibliographic details, not verify a publication's findings or scientific quality.

## Security and privacy

### Where your data goes

Relevant project context, selected source content, and recent conversation are sent to **Groq** during agent runs. Repository and publication lookups contact **GitHub** and **Crossref**. Upload only material you are permitted to send to those services.

### Local storage and credentials

- **Web:** workspace data and run history are stored in the current browser. Keys stay in memory unless you choose “Remember key on this device”; remembered keys are accessible to that browser profile. Project JSON export provides a local backup, not cloud synchronization.
- **Android:** projects and completed module conversations persist on device. Provider keys use AES-GCM encryption with an Android Keystore key. Application backup and cleartext network traffic are disabled. Device-specific behavior still needs validation.
- **Server:** keep `GROQ_API_KEY` in local or hosting secret settings. Server keys are not embedded in the frontend bundle. The `.env` file is ignored by Git.

The tools have an explicit allowlist and bounded arguments. Source material is treated as untrusted reference data in the agent instructions; this is not a guarantee that a model cannot be misled. Review generated files, code, citations, and evaluations before using them.

For a deployment with a shared server key, configure **hosting access controls, quotas, and distributed rate limiting**. Express's in-memory limit does not protect a horizontally scaled or serverless deployment. A shared deployment token gate is implemented; individual accounts, per-user identity/quotas, a cloud project database and cross-device sync are not implemented.

## Testing

```bash
npm run typecheck
npm test
npm run build

# First-time browser setup; Linux runners may also need --with-deps.
npx playwright install chromium
npm run test:e2e

# Native build and JVM tests
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Playwright starts its own test server on **port 3010**. It uses system Chromium when available, `PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH` when supplied, or its installed Chromium otherwise. Port 3010 must be free.

| Check                       | What it exercises                                                                                                                              |
| --------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| Web unit tests              | Agent sequencing, context, invalid actions, tool failures, recovery, limits, cancellation, and provider behavior.                              |
| Desktop/phone browser tests | Every specialist's instructions/context, navigation, persistence, artifact saving, follow-ups, error states, key handling, and PDF extraction. |
| Android JVM tests           | Plan/read/draft completion, invalid artifact recovery, turn limits, and conversation continuity.                                               |
| Builds                      | TypeScript production assets and an Android debug APK.                                                                                         |

Both [CI](https://github.com/manthankro/pramanix-ai-/actions/runs/41072083095) and [web + Android validation](https://github.com/manthankro/pramanix-ai-/actions/runs/41072082566) passed for implementation commit `4bb0d1c`. The documented baseline contains **9 web unit tests, 10 browser tests, and 4 Android JVM tests**. These are validation counts, not product-performance claims.

Model responses are scripted or mocked in automated tests. Green CI does not verify live inference quality, production deployment, Android device rendering, or hardware-backed Keystore behavior. See [VALIDATION.md](VALIDATION.md) for evidence and release gates.

## Deployment

| Target      | Repository support                                                              | Required follow-through                                                                          |
| ----------- | ------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| **Netlify** | `netlify.toml`, `dist`, and `netlify/functions`; `/api` redirects are included. | Use Node 24, configure credentials securely, and verify a deployed model/tool run.               |
| **Vercel**  | Vite build output and handlers in `api/`.                                       | Use the Vite preset, Node 24, build `npm run build`, output `dist`, and verify deployed routing. |
| **Android** | Pinned wrapper, debug build, and CI APK artifact upload.                        | Test on a device; configure your own signing for a release.                                      |

For a successful GitHub validation run, download **`pramanix-debug`** from the run's Artifacts section. It is a development APK, not a production-signed store release.

The Express server is an API service; `npm run build` alone does not make it serve `dist`. Use the configured hosting adapters or provide a separate static frontend host and appropriate routing.

Follow [DEPLOYMENT.md](DEPLOYMENT.md) for setup and post-deployment checks. This repository includes deployment adapters; no production deployment is claimed.

## Roadmap

The following separates shipped implementation from proposed development priorities. Unchecked items are **not implemented features or delivery commitments**.

- [x] Web and native Android agent workflows.
- [x] Public repository reading, Crossref lookup, and text-layer PDF import.
- [x] Visible activity, bounded execution, local persistence, and reviewed artifacts.
- [x] Automated web/native checks and CI debug APK generation.
- [ ] Validate live model/tool behavior with configured provider access.
- [ ] Complete Android device, lifecycle, accessibility, and release-signing checks.
- [ ] Verify hosted deployments and shared-key access controls.
- [ ] Evaluate OCR for scanned documents and authenticated private-repository access.
- [ ] Design opt-in accounts and synchronization before adding a cloud workspace.

Speech interaction, arbitrary web browsing, vector retrieval, scheduled background agents, and autonomous deployments are outside the current implementation.

## Contributing

Contributions that improve reliability, usability, accessibility, and evidence quality are welcome.

1. [Open an issue](https://github.com/manthankro/pramanix-ai-/issues) describing the problem or proposed change. Include a reproducible example for bugs.
2. Fork the repository and create a focused branch from the implementation branch you intend to target.
3. Run `npm ci` and the relevant checks in [Testing](#testing). For native changes, build and run the JVM tests too.
4. Add meaningful regression coverage, update affected documentation, and explain any behavior changes.
5. Submit a pull request with the problem, resulting behavior, and validation performed.

Keep secrets and personal documents out of commits, screenshots, logs, and issues. Preserve lockfiles, wrapper verification, and the distinction between model output and verified execution. Do not replace failing integrations with fabricated success responses.

## License

Released under the [MIT License](LICENSE).

Copyright © 2026 **Manthan Kumar Roy / Pramanix AI**, as recorded in the repository license.

## Pramanix Labs and contact

**PRAMANIX AI** is an AI-powered product by **Pramanix Labs**.

- [Source code](https://github.com/manthankro/pramanix-ai-)
- [Issues and feature requests](https://github.com/manthankro/pramanix-ai-/issues)
- [Maintainer: Manthan Kumar Roy](https://github.com/manthankro)
- [Contact the maintainer](mailto:manthankro8@gmail.com), using the address published in [LICENSE](LICENSE).

<div align="center">

<img src="assets/pramanix-logo.jpg" alt="Official Pramanix logo" width="72" />

**PRAMANIX AI · PRAMANIX LABS**\
Intelligence. Innovation. Beyond Limits.

[Back to top](#pramanix-ai)

</div>

## Reliability and shared-key update

Shared server-key inference now requires `PRAMANIX_SERVER_ACCESS_TOKEN` and an exact `X-Pramanix-Access-Token` request header. Configure a separate random 32–256 character secret through hosting settings and distribute it privately. Browser Settings keeps it in memory only; it is never forwarded to Groq. Requests with a personal Groq key remain independent of that shared credential. This is a shared-secret access gate, not individual accounts, MFA or distributed quotas. Existing deployments using only `GROQ_API_KEY` must add this setting before shared inference works.

Public GitHub and Crossref response bodies are capped at 256 KiB while reading, including chunked replies with misleading length headers. Vite now defaults to loopback access; use an explicit `--host` override only when LAN access is intended. Local Node entry points use `node --import tsx` to avoid CLI IPC-socket requirements. See [reliability evidence](docs/RELIABILITY_PASS.md).
