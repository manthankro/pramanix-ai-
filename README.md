<div align="center">\n  <img src="assets/pramanix-logo.jpg" alt="Pramanix logo" width="220" />
  <br />
  <h1>P R A M A N I X</h1>
  <h3>Autonomous AI Engineering Mentor, Capstone Project Architect & Oral Viva Defense Studio</h3>
  <p><b>Powered by Groq Language Processing Units (LPUs) • Dual-Platform Web Studio & Android Native App</b></p>

  <p>
    <a href="https://github.com/manthankro/pramanix-ai-"><img src="https://img.shields.io/badge/Repository-manthankro%2Fpramanix--ai--cyan?style=for-the-badge&logo=github" alt="Repo" /></a>
    <img src="https://img.shields.io/badge/Groq_Inference-~180ms_Latency-emerald?style=for-the-badge&logo=lightning" alt="Groq LPUs" />
    <img src="https://img.shields.io/badge/Android-Kotlin_2.1_+_Compose_M3-3DDC84?style=for-the-badge&logo=android" alt="Android" />
    <img src="https://img.shields.io/badge/Web-React_19_+_TypeScript_+_Vite-61DAFB?style=for-the-badge&logo=react" alt="React 19" />
    <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="License" />
  </p>

  <p>Created by <b>Manthan</b> (<a href="https://github.com/manthankro">@manthankro</a>) • Designed for Computer Science & Engineering University Capstones</p>\n  <p><b>Related repository:</b> <a href="https://github.com/manthankro/pramanix-ai">pramanix-ai — companion repository</a></p>
</div>

---

## 📖 Table of Contents

- [1. Executive Overview](#1-executive-overview)
- [2. System Architecture & High-Speed Inference](#2-system-architecture--high-speed-inference)
  - [Groq LPUs vs Traditional Cloud LLMs](#groq-lpus-vs-traditional-cloud-llms)
  - [Supported Model Profiles](#supported-model-profiles)
- [3. Dual-Platform Implementation](#3-dual-platform-implementation)
  - [📱 Android Native Architecture (Kotlin + Jetpack Compose)](#-android-native-architecture-kotlin--jetpack-compose)
  - [🌐 Web Studio Architecture (React 19 + TypeScript + Express)](#-web-studio-architecture-react-19--typescript--express)
- [4. Deep-Dive: The 10 Core Engineering Modules](#4-deep-dive-the-10-core-engineering-modules)
  - [Module 1: GitHub Repository Intelligence](#module-1-github-repository-intelligence)
  - [Module 2: Capstone Project Builder & Automated SRS Generator](#module-2-capstone-project-builder--automated-srs-generator)
  - [Module 3: Project Workspace & 4-Milestone Delivery Roadmap](#module-3-project-workspace--4-milestone-delivery-roadmap)
  - [Module 4: Oral Viva Defense Simulator & Examiner Rubrics](#module-4-oral-viva-defense-simulator--examiner-rubrics)
  - [Module 5: Algorithmic Debugger & Big-O Complexity Auditor](#module-5-algorithmic-debugger--big-o-complexity-auditor)
  - [Module 6: Engineering Conceptual Theory Tutor](#module-6-engineering-conceptual-theory-tutor)
  - [Module 7: PDF Notes & Semester Exam Predictor](#module-7-pdf-notes--semester-exam-predictor)
  - [Module 8: Academic Research Assistant & Citation Generator](#module-8-academic-research-assistant--citation-generator)
  - [Module 9: Technical Placement Hub & XYZ Resume Optimizer](#module-9-technical-placement-hub--xyz-resume-optimizer)
  - [Module 10: AI General Chat & Engineering Companion](#module-10-ai-general-chat--engineering-companion)
- [5. Complete Dual-Platform Directory Structure](#5-complete-dual-platform-directory-structure)
- [6. Installation & Execution Guide](#6-installation--execution-guide)
  - [📱 Android Native App Setup (CLI & Android Studio)](#-android-native-app-setup-cli--android-studio)
  - [🌐 Web Platform Studio Setup (Vite + Express)](#-web-platform-studio-setup-vite--express)
- [7. Environment Configuration & API Keys](#7-environment-configuration--api-keys)
- [8. Groq API Integration & REST Specification](#8-groq-api-integration--rest-specification)
- [9. Academic Milestones & Defense Rubric](#9-academic-milestones--defense-rubric)
- [10. Author, Credits & License](#10-author-credits--license)

---

## 1. Executive Overview

**Pramanix** is a university-grade engineering mentor and capstone architect built for computer science, software engineering, electrical, and systems engineering students.

Traditional AI assistants provide generic code solutions that routinely fail external examiner scrutiny during university viva defenses. Pramanix is engineered from first principles to simulate a **ruthless external examiner**, auditing systems for:
- **Asymptotic Big-O Complexity:** Proving worst-case $O(N)$ and space bounds under high concurrency.
- **Formal SRS Verification:** Aligning system contracts, Functional Requirements (FRs), and Non-Functional Requirements (NFRs).
- **Supply-Chain Security & Multi-Stage Containers:** Isolating microservice attack surfaces.
- **Live Oral Defense Simulation:** Scoring student answers from 1 to 10 with actionable examiner rubric feedback.

Pramanix is engineered as a **Dual-Platform Solution**:
1. **Android Native Application:** Built in Kotlin 2.1 with Jetpack Compose (Material 3), MVVM reactive architecture, `StateFlow`, and direct native `HttpURLConnection` Groq streaming.
2. **Web Platform Studio:** Built in React 19, TypeScript, Tailwind CSS, Vite 6, and a Node.js/Express backend for instant browser accessibility.

---

## 2. System Architecture & High-Speed Inference

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                                     CLIENT PLATFORMS                                    │
│   📱 Native Android (Kotlin + Jetpack Compose)   │   🌐 Web Studio (React 19 + Vite)   │
└───────────────────────────┬────────────────────────────────────────────┬───────────────┘
                            │                                            │
                            ▼ (Direct Client HTTPS)                      ▼ (Express REST)
             ┌──────────────────────────────┐              ┌────────────────────────────┐
             │ GroqApiService.kt (Android) │              │ server.ts (/api/groq/chat) │
             │ - SharedPreferences Key      │              │ - Environment Key (.env)   │
             │ - Latency Ping Benchmark     │              │ - Serverless HTTP Router   │
             └──────────────┬───────────────┘              └─────────────┬──────────────┘
                            │                                            │
                            └────────────────────┬───────────────────────┘
                                                 │
                                                 ▼
               ┌──────────────────────────────────────────────────────────────────┐
               │              GROQ LANGUAGE PROCESSING UNITS (LPUs)               │
               │               https://api.groq.com/openai/v1                     │
               │                                                                  │
               │   ⚡ Llama 3.3 70B Versatile  ─── Deep Viva & Big-O Derivation   │
               │   ⚡ Llama 3.1 8B Instant     ─── Ultra-Fast Calculations (~120ms)│
               │   ⚡ Mixtral 8x7B (32k)       ─── Extended Codebase Context      │
               └──────────────────────────────────────────────────────────────────┘
```

### Groq LPUs vs Traditional Cloud LLMs

| Feature | Standard Cloud APIs | Pramanix with Groq LPUs | Engineering Impact |
| :--- | :--- | :--- | :--- |
| **First-Token Latency** | 1,800ms – 4,500ms | **~150ms – 220ms** | Enables natural, interruption-free oral viva questioning |
| **Generation Speed** | 30 – 60 tokens/sec | **280 – 420 tokens/sec** | Instant code audits and full SRS generation without waiting |
| **Context Processing** | Batch queued | **Instant Deterministic Streaming** | Real-time AST syntax validation and complexity analysis |
| **Architectural Model** | General conversational | **Llama 3.3 70B & Llama 3.1 8B** | Rigorous mathematical and algorithmic reasoning |

### Supported Model Profiles

1. **`llama-3.3-70b-versatile` (Default & Recommended):**
   - 70-Billion parameter instruction-tuned model.
   - Ideal for: Oral viva defense cross-examination, Software Requirements Specifications (SRS), multi-stage Docker audits, and algorithmic proofs.
2. **`llama-3.1-8b-instant`:**
   - Ultra-low latency profile (~120ms).
   - Ideal for: Real-time chat, quick math derivations, Big-O lookup tables, and fast syntax checks.
3. **`mixtral-8x7b-32768`:**
   - Sparse Mixture of Experts with 32,768 token context window.
   - Ideal for: Ingesting entire multi-file repositories, dependencies, and complex data flows.

---

## 3. Dual-Platform Implementation

### 📱 Android Native Architecture (Kotlin + Jetpack Compose)

The mobile codebase lives in the `/app` module and strictly follows Google's official Android Clean Architecture guidelines:
- **Presentation Layer:** 100% Jetpack Compose with Material Design 3 (M3). Custom responsive navigation via `ModalNavigationDrawer`, integrated `BackHandler` routing, and custom theme tokens (`PrimaryIndigo`, `BackgroundDark`, `AccentCyan`, `AccentEmerald`).
- **ViewModel Layer (`PramanixViewModel.kt`):** Subclasses `AndroidViewModel` to provide lifetime-scoped state via Kotlin coroutines and `StateFlow` primitives. Exposes single-parameter reflection constructor for `AndroidViewModelFactory` compatibility.
- **Service Layer (`GroqApiService.kt`):** Zero-overhead HTTP client executing on `Dispatchers.IO`. Directly connects to Groq endpoints using `HttpURLConnection` with custom latency timers and persistent key storage via encrypted `SharedPreferences`.
- **Domain & Repository Layer (`PramanixRepository.kt`):** In-memory reactive state manager with task toggling, progress calculations, and file serialization.

### 🌐 Web Studio Architecture (React 19 + TypeScript + Express)

The web codebase lives in `/src` and `/server.ts`:
- **Frontend:** React 19, TypeScript, Tailwind CSS, Vite 6 with instant Hot Module Replacement (HMR).
- **Client Storage:** Synchronized `localStorage` caching with cross-tab persistence.
- **Direct & Proxy Inference:** Supports client-side direct Groq streaming using browser `fetch` or proxying through `server.ts` (`/api/groq/chat`) for secured team deployments.

---

## 4. Deep-Dive: The 10 Core Engineering Modules

### Module 1: GitHub Repository Intelligence
- **Repository Audit:** Connects to any GitHub repository (default: `manthankro/pramanix-ai-`).
- **Dependency & AST Inspection:** Inspects `pyproject.toml`, `requirements.txt`, Dockerfiles, and directory trees.
- **Examiner Trap Question Generator:** Scans codebase entry points to predict potential questions external examiners will ask.
- **1-Click Archive Export:** Direct instant `.zip` download of repository source code.

### Module 2: Capstone Project Builder & Automated SRS Generator
- **Domain Wizard:** 6 specialized engineering domains:
  1. *Distributed Systems & Cloud Platforms* (Consensus, RPC, async queues)
  2. *IoT & Embedded Firmware* (FreeRTOS, MQTT, low-power telemetry)
  3. *Cybersecurity & Cryptography* (Zero-trust, AES-GCM, token auth)
  4. *Computer Vision & Edge AI* (TensorRT, OpenCV, model quantization)
  5. *Robotics & Control Automation* (PID controllers, ROS2 nodes)
  6. *Microservices & Cloud-Native DevOps* (Kubernetes, Docker, Envoy)
- **Automated SRS Generation:** Generates IEEE 830-compliant specifications with Functional Requirements (FR-1 through FR-4), Non-Functional Requirements (NFR-1 through NFR-4), and system boundaries.
- **1-Click Workspace Deployment:** Directly initializes the project inside the workspace with starter files (`main.py`, `Dockerfile`, `SRS.md`) and milestone tasks.

### Module 3: Project Workspace & 4-Milestone Delivery Roadmap
- **Structured Academic Roadmap:**
  - **M1 (Architecture & SRS):** Problem statement, FR/NFR specification, and architecture blueprint.
  - **M2 (Core Subsystems):** Async message queues, database schemas, and microservice containerization.
  - **M3 (Integration & Big-O):** Stress testing, algorithmic benchmarking, and unit test suites.
  - **M4 (Viva Defense & Slide Deck):** External examiner defense rehearsals and presentation slides.
- **Interactive Kanban Board:** Status progression (`todo` ➔ `in_progress` ➔ `done`), priority indicators (`high`, `medium`, `low`), and progress percentages.
- **In-App Syntax-Aware Code Editor:** Edit, save, and export project files (`.py`, `.dockerfile`, `.md`).
- **Engineering Scratchpad:** Auto-saving notes panel for architecture drafts.

### Module 4: Oral Viva Defense Simulator & Examiner Rubrics
- **External Examiner Persona:** Simulates a rigorous university professor challenging architectural choices, distributed failure modes, and Big-O bounds.
- **Live Rubric Scoring (1 to 10):** Evaluates student oral/written answers based on:
  - Technical accuracy and metric citation (latency, memory overhead).
  - Justification of trade-offs vs monolithic or alternative designs.
  - Mitigation of race conditions, deadlocks, and network partitions.
- **Exemplar Model Answers:** Reveal textbook benchmark answers explaining the underlying mathematics and engineering principles.

### Module 5: Algorithmic Debugger & Big-O Complexity Auditor
- **Mathematical Derivation:** Computes exact worst-case and average-case Time $\mathcal{O}(N)$ and Space $\mathcal{O}(N)$ complexity bounds.
- **Vulnerability Scanner:** Detects unchecked null references, unbuffered streams, memory leaks, and concurrency race conditions.
- **Idiomatic Refactoring:** Generates clean, vectorized, production-grade implementations.
- **Automated Test Generation:** Creates comprehensive `unittest` and `pytest` suites covering nominal execution and boundary edge-cases.

### Module 6: Engineering Conceptual Theory Tutor
- **Core Engineering Disciplines:** Deep first-principle breakdowns across:
  - *Operating Systems:* Virtual memory, paging, CPU scheduling, semaphore synchronization.
  - *Database Management Systems (DBMS):* ACID properties, 2-Phase Locking, B+ Trees, WAL.
  - *Computer Networks:* TCP 3-way handshake, sliding window flow control, DNS, TLS 1.3.
  - *Data Structures & Algorithms:* Balanced trees, graph traversals, amortized complexity.
- **Interactive Flashcards:** Tap-to-flip cards summarizing critical formulas, architectural laws (Amdahl's Law, CAP Theorem), and boundary conditions.
- **Scored Concept Quizzes:** Practice multiple-choice questions with immediate answer validation and detailed explanations.

### Module 7: PDF Notes & Semester Exam Predictor
- **Cheat-Sheet Extraction:** Compresses dense semester lecture notes into high-yield formula sheets and architectural summary cards.
- **Exam Prediction Engine:** Predicts the top 5–10 written and viva defense questions most likely to be asked by university examiners.

### Module 8: Academic Research Assistant & Citation Generator
- **Literature Review Synthesis:** Generates formal problem statements and evaluates state-of-the-art methodology comparisons.
- **Comparative Benchmarks:** Produces structured Markdown comparison tables (Throughput, Latency, Fault-Tolerance).
- **Multi-Format Citation Generator:** Outputs standard citations in **IEEE**, **APA**, **ACM**, and **Harvard** formats.

### Module 9: Technical Placement Hub & XYZ Resume Optimizer
- **Google XYZ Resume Bullet Generator:** Converts raw project tasks into high-impact accomplishments: *"Accomplished [X], as measured by [Y], by doing [Z]"*.
- **FAANG System Design Interview Prep:** Practice questions covering distributed rate limiters, token bucket algorithms, and caching strategies.

### Module 10: AI General Chat & Engineering Companion
- **Conversational Mentor:** Real-time conversational interface with Groq LPUs for rapid mathematical proofs, debugging assistance, and viva coaching.

---

## 5. Complete Dual-Platform Directory Structure

```
pramanix/
├── app/                                        # 📱 NATIVE ANDROID MOBILE APP (Kotlin + Jetpack Compose)
│   ├── build.gradle.kts                        # Android app Gradle build configuration (SDK 36, Java 21)
│   ├── proguard-rules.pro                      # R8/Proguard code shrinking rules
│   └── src/main/
│       ├── AndroidManifest.xml                 # Activity declarations & network permissions
│       ├── java/com/aistudio/pramanix/
│       │   ├── MainActivity.kt                 # Edge-to-edge Compose root activity
│       │   ├── data/
│       │   │   ├── model/
│       │   │   │   └── ProjectModels.kt        # Data classes (Projects, Tasks, Viva, RepoData)
│       │   │   ├── repository/
│       │   │   │   └── PramanixRepository.kt   # Reactive state repository with StateFlow
│       │   │   └── service/
│       │   │       └── GroqApiService.kt       # Direct Groq LPU API client (~180ms latency)
│       │   └── ui/
│       │       ├── components/
│       │       │   ├── GroqSettingsDialog.kt   # In-app Groq API Key & model config modal
│       │       │   ├── PramanixDrawer.kt       # Navigation drawer with module selector
│       │       │   └── PramanixHeader.kt       # Top bar with Groq status pill & ZIP button
│       │       ├── screens/
│       │       │   ├── MainScreen.kt           # Navigation router & scaffold coordinator
│       │       │   ├── GithubMentorScreen.kt   # Module 1: Repo intelligence
│       │       │   ├── ProjectBuilderScreen.kt # Module 2: SRS & architecture wizard
│       │       │   ├── ProjectWorkspaceScreen.kt# Module 3: Tasks, Gantt, code editor, notes
│       │       │   ├── EngineeringTutorScreen.kt# Module 6: Core theory, quizzes, flashcards
│       │       │   ├── DoubtVivaHelpScreen.kt  # Module 4: Oral viva examiner & rubrics
│       │       │   ├── CodingAssistantScreen.kt# Module 5: Big-O auditor & bug scanner
│       │       │   ├── PdfNotesAssistantScreen.kt# Module 7: Cheat-sheets & exam predictor
│       │       │   ├── ResearchAssistantScreen.kt# Module 8: Paper review & citations
│       │       │   ├── CareerPrepScreen.kt     # Module 9: XYZ bullets & system design
│       │       │   └── GeneralChatScreen.kt    # Module 10: Real-time mentor companion
│       │       ├── theme/
│       │       │   ├── Color.kt                # Material 3 Dark palette tokens
│       │       │   ├── Theme.kt                # Pramanix centralized theme wrapper
│       │       │   └── Type.kt                 # Typography hierarchy
│       │       └── viewmodel/
│       │           └── PramanixViewModel.kt    # AndroidViewModel with StateFlow & Groq actions
│       └── res/
│           ├── drawable/                       # Vector graphics, logo & launcher assets
│           ├── mipmap-anydpi-v26/              # Adaptive launcher icon definitions
│           ├── mipmap-*/                       # Raster icon densities (mdpi to xxxhdpi)
│           └── values/
│               ├── colors.xml                  # Resource color values
│               ├── strings.xml                 # App title and localized strings
│               └── themes.xml                  # Window theme styles
│
├── src/                                        # 🌐 HIGH-PERFORMANCE WEB STUDIO (React 19 + TypeScript)
│   ├── types/
│   │   └── index.ts                            # TypeScript domain interfaces
│   ├── services/
│   │   └── api.ts                              # Groq client & GitHub API services
│   ├── App.tsx                                 # Web single-page application & module views
│   ├── main.tsx                                # React DOM root bootstrap
│   └── index.css                               # Tailwind CSS configuration
│
├── server.ts                                   # ⚡ Node.js / Express backend with Groq chat proxy
├── vite.config.ts                              # Vite bundler configuration (port 3000)
├── tsconfig.json                               # TypeScript strict compiler options
├── package.json                                # Web dependencies and scripts
│
├── build.gradle.kts                            # Root Gradle project configuration
├── settings.gradle.kts                         # Subproject inclusion & dependency resolution
├── gradle.properties                           # Gradle JVM memory settings (2048MB heap)
├── gradle/libs.versions.toml                   # Centralized Version Catalog
│
├── .env.example                                # Environment variable documentation template
├── LICENSE                                     # MIT License
├── metadata.json                               # Platform identity metadata
└── README.md                                   # Comprehensive documentation
```

---

## 6. Installation & Execution Guide

### 📱 Android Native App Setup (CLI & Android Studio)

#### Prerequisites:
- **JDK 21** (Java Development Kit 21 LTS)
- **Android SDK 36** (API Level 36, Android 16)
- **Android Studio** (Koala Feature Drop 2024.1 or newer recommended)

#### Command-Line Build:
```bash
# 1. Clone the repository
git clone https://github.com/manthankro/pramanix-ai-.git
cd pramanix-ai-

# 2. Compile the debug APK
gradle :app:assembleDebug

# 3. Locate the generated APK
ls -lh app/build/outputs/apk/debug/app-debug.apk
```

#### Android Studio Setup:
1. Open Android Studio → Select **Open...** → Choose the `pramanix-ai-` folder.
2. Allow Gradle sync to complete using the Version Catalog (`gradle/libs.versions.toml`).
3. Select your target device or emulator in the device manager.
4. Click the green **Run (▶)** button or press `Shift + F10`.

---

### 🌐 Web Platform Studio Setup (Vite + Express)

#### Prerequisites:
- **Node.js 22.x LTS** or higher
- **npm 10.x**

#### Launching the Web Studio:
```bash
# 1. Install dependencies
npm install

# 2. Configure environment (Optional if using in-browser key input)
cp .env.example .env

# 3. Start the Vite development studio
npm run dev
```
Open **[http://localhost:3000](http://localhost:3000)** in your browser.

#### Running the Node.js Groq API Backend (Optional):
```bash
npm run server
```
Runs the Express proxy at **[http://localhost:3000/api/health](http://localhost:3000/api/health)**.

---

## 7. Environment Configuration & API Keys

Pramanix is designed for zero-friction setup:
- You can enter your Groq API key directly inside the app UI on both Android and Web.
- Alternatively, you can configure your API key through the `.env` file for server-side proxying.

### Configuration Template (`.env`):

```env
# ==============================================================================
# PRAMANIX ENGINE ENVIRONMENT CONFIGURATION
# ==============================================================================

# High-Speed Groq Inference (https://console.groq.com)
GROQ_API_KEY=gsk_your_groq_api_key_here
GROQ_MODEL=llama-3.3-70b-versatile

# Fallback Google Gemini Configuration (Optional)
GEMINI_MODEL=models/gemini-2.5-flash

# Default Connected GitHub Repository
DEFAULT_REPO=manthankro/pramanix-ai-

# Server Configuration
PORT=3000
RATE_LIMIT_PER_MIN=60
```

### Acquiring a Free Groq API Key:
1. Navigate to **[https://console.groq.com/keys](https://console.groq.com/keys)**.
2. Sign in with GitHub or Google.
3. Click **Create API Key** → Copy your key (`gsk_...`).
4. Paste it into Pramanix by tapping the **"⚡ Groq LPU"** button in the header.

---

## 8. Groq API Integration & REST Specification

Pramanix utilizes Groq's OpenAI-compatible completions API endpoint:
`POST https://api.groq.com/openai/v1/chat/completions`

### Example Request Payload:
```json
{
  "model": "llama-3.3-70b-versatile",
  "temperature": 0.7,
  "max_tokens": 1500,
  "messages": [
    {
      "role": "system",
      "content": "You are a strict External University Engineering Examiner evaluating an oral capstone defense."
    },
    {
      "role": "user",
      "content": "The student implemented a distributed ring buffer. Question: What is the Big-O time and space complexity and what happens during network partition?"
    }
  ]
}
```

### Example Response Payload:
```json
{
  "id": "chatcmpl-pramanix-groq-01",
  "object": "chat.completion",
  "created": 1773830400,
  "model": "llama-3.3-70b-versatile",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "### 🎓 Examiner Rubric Evaluation\n\n**SCORE: 9/10**\n\n**Rubric Critique:**\n1. **Complexity:** Correctly identified amortized O(1) enqueue/dequeue and O(N) bounded memory.\n2. **Partition Resilience:** Highlighted split-brain prevention using consensus quorum.\n3. **Follow-up Probe:** Ask the student how tail-latency spikes are mitigated during high GC pauses."
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 68,
    "completion_tokens": 114,
    "total_tokens": 182
  }
}
```

---

## 9. Academic Milestones & Defense Rubric

University engineering faculties grade capstones using rigorous milestone evaluations. Pramanix maps your project deliverables directly to standard university evaluation criteria:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        ACADEMIC CAPSTONE TIMELINE & RUBRIC                             │
├────────────────────┬─────────────────────────┬─────────────────────────────────────────┤
│ Milestone          │ Target Deliverables     │ Examiner Defense Criteria               │
├────────────────────┼─────────────────────────┼─────────────────────────────────────────┤
│ M1: Architecture   │ SRS Document, FRs/NFRs, │ Problem justification, literature review│
│ & Problem Scope    │ System Boundaries       │ validity, comparison with existing tools│
├────────────────────┼─────────────────────────┼─────────────────────────────────────────┤
│ M2: Core           │ Microservice layers,    │ Concurrency model, container isolation, │
│ Subsystems         │ Multi-stage Dockerfile  │ dependency vulnerability verification   │
├────────────────────┼─────────────────────────┼─────────────────────────────────────────┤
│ M3: Integration    │ Unit tests, Big-O       │ Benchmark graphs, edge-case coverage,   │
│ & Benchmarking     │ throughput validation   │ memory leak & race-condition mitigation │
├────────────────────┼─────────────────────────┼─────────────────────────────────────────┤
│ M4: Final Viva     │ Live demonstration,     │ Oral defense cross-examination, rubric  │
│ & Oral Defense     │ Presentation slides     │ scoring (1-10), failure recovery proofs │
└────────────────────┴─────────────────────────┴─────────────────────────────────────────┘
```

---

## 10. Author, Credits & License

- **Lead Architect & Developer:** **Manthan** ([@manthankro](https://github.com/manthankro))
- **Connected Repository:** [manthankro/pramanix-ai-](https://github.com/manthankro/pramanix-ai-)
- **Inference Infrastructure:** [Groq Inc.](https://groq.com)
- **License:** Distributed under the **MIT License**. Free for academic, university, and personal engineering capstone use.

```
Copyright (c) 2026 Manthan (@manthankro)

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```
