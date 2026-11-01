# Release validation

Validated in the managed Linux environment on 30 October 2026.

| Check                     | Result                                                                                                                               |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ |
| npm dependency audit      | Passed, 0 known vulnerabilities after replacing legacy hosting tooling                                                               |
| Web TypeScript            | Passed (`npm run typecheck`)                                                                                                         |
| Agent/provider unit tests | 9 passed, 0 failed                                                                                                                   |
| Chromium browser tests    | 10 passed, 0 failed across desktop and Pixel 7 viewports                                                                             |
| Production web build      | Passed; main JS 455 KB (140 KB gzip), PDF parser loaded separately                                                                   |
| Local API and Vite proxy  | Both health endpoints returned 200; invalid context/model and malformed JSON returned 400; missing provider credentials returned 503 |
| Android debug build       | Passed using committed Gradle 9.3.1 wrapper, JDK 21, SDK 35                                                                          |
| Android agent JVM tests   | 4 passed, 0 failed, 0 skipped                                                                                                        |
| Native debug APK          | Generated at `app/build/outputs/apk/debug/app-debug.apk` (approximately 28 MB)                                                       |
| Visual review             | Desktop and phone web layouts inspected; contrast and legacy dark-theme leakage corrected                                            |

Browser tests cover persistence of edited project details, files and task states; navigation through every module; each specialist's context/instructions; multi-step agent actions; artifact saving; follow-up conversation; provider failures; cancellation; memory-only key handling; phone layout width; and extraction of text from a real PDF fixture.

Agent tests use deterministic provider responses to verify actual orchestration behavior. They do not establish live model quality or provider authorization. Android JVM tests cover plan/read/artifact completion, invalid artifact recovery, step limits, and conversation continuity.

## Remaining release gates

- **Live inference:** no Groq key was supplied. Configure one securely and test a real goal and follow-up. A saved key or health flag alone is insufficient.
- **External tools:** GitHub and Crossref adapters are implemented, with deterministic GitHub-tool tests. Live tool access from this managed instance depends on applying the saved network settings. Model-created research conclusions still require source review.
- **Android device checks:** no emulator or physical device session was available. Exercise document picking, Keystore persistence/migration, cancellation during network I/O, rotation/background lifecycle, sharing, and screen-reader navigation on a device before a store release.
- **Hosting:** Netlify/Vercel adapters share validation and inference code; no production deployment was performed. Configure authentication and platform rate limits for any shared server key.
- **CI:** a workflow is included for web checks, desktop/phone browser tests, Android tests/build, and debug APK upload. A local pass does not establish a remote workflow pass.

The build emits a nonfatal SDK XML-version warning and packages one Compose native library without stripping it. Neither prevented APK generation or tests. The generated debug APK is for development, not a production-signed release.

## Reliability pass — 1 November 2026

TypeScript, 14 Node unit tests, production build and all 10 desktop/phone browser journeys pass. New coverage checks the shared server-key access gate, deployment-token privacy and bounded external metadata reads. See docs/RELIABILITY_PASS.md. Provider replies remain scripted; no live inference or hosted readiness is asserted. The Android metadata reader now shares the same byte cap; two JVM tests were added and the GitHub workflow rechecks Android tests/build.
