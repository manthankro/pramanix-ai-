# Reliability pass — 1 November 2026

## Changes

- Added an exact shared access-token gate before server-key inference, consistently enforced by Express/Vercel/Netlify adapters. The deployment token is separate from the Groq key, constant-time compared after length validation, never logged, not saved to browser storage and not sent to the provider. Server configuration requires 32–256 characters. Personal-key operation remains available.
- Bounded public GitHub/Crossref response reading to 256 KiB decoded bytes, cancelled oversized streams and preserved UTF-8 across chunks. Malformed JSON remains an explicit failure.
- Removed unused legacy provider/token/rate configuration and the incorrect Gemini capability metadata.
- Switched local Node entry points to `node --import tsx` after reproducing a CLI IPC-socket failure in the managed executor. Vite binds to loopback by default after reproducing an all-interface discovery failure here; LAN access remains an explicit CLI choice.

## Verification

Type checking, 14 unit tests, the production web build and all 10 desktop/phone browser journeys passed after these changes. Tests cover blocked missing/wrong/unconfigured shared tokens before provider access, permitted matching tokens, deployment-token exclusion from direct Groq requests, oversized/chunked metadata cancellation, valid split UTF-8, invalid JSON and both lookup adapters. Browser coverage checks that the access token is absent from local storage and gone after reload.

## Remaining acceptance

Live Groq/GitHub/Crossref inference/tool usefulness, public hosted routing, per-user identity/quotas, distributed abuse controls, physical Android behaviour and production signing remain separate gates. A shared access token is not a multi-user account system. Automated inference is scripted and does not establish live model quality. Android GitHub/Crossref reads now use a shared 256 KiB stream cap that closes oversized responses; two JVM regressions cover rejection/closure and split UTF-8. Android build/JVM verification runs in the existing GitHub workflow; physical-device acceptance remains outstanding.
