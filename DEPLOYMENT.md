# Deploying Pramanix

## Local development

Use Node 24, `npm ci`, then run `npm run server` and `npm run dev` in separate terminals. The frontend uses port 3000 and the backend uses port 3001. Enter a personal key in Settings, or configure both `GROQ_API_KEY` and `PRAMANIX_SERVER_ACCESS_TOKEN` securely on the server and enter the deployment token in Settings. Optional `GROQ_MODEL` defaults to `llama-3.3-70b-versatile`.

In managed environments with an outbound proxy, Node 24 supports `NODE_USE_ENV_PROXY=1 npm run server`. Preserve proxy settings and platform CA trust. This initialization applies before Node starts. Do not disable certificate verification.

## Netlify

Import the repository and select the release branch. `netlify.toml` configures `npm run build`, `dist`, functions in `netlify/functions`, and `/api` redirects. Select Node 24 or configure `NODE_VERSION=24`.

For a private/shared-key deployment, set `GROQ_API_KEY` securely in site settings, protect access with your hosting platform's authentication, and configure request quotas and distributed rate limiting. Without a server key, users can supply their own key in app Settings. Changes to environment values may require redeployment.

## Vercel

Use the Vite framework preset, build command `npm run build`, and output directory `dist`. `/api/groq/chat.ts` and `/api/health.ts` implement the API. Configure Node 24 and provider credentials securely. Apply platform authentication/rate limits for a shared server key.

## Validation after deployment

1. Verify `/api/health` returns `status: ok`. `groqEnabled` means a key is present, not that it is valid.
2. Use Settings → Test connection to verify a real provider response.
3. Run a small goal, inspect each tool action, and verify the final response.
4. Inspect a public repository and compare returned metadata to GitHub.
5. Upload a small text-layer PDF and verify the extracted document before using it.
6. Create an artifact, save it to the workspace, reload, and verify persistence.

No deployment is performed by a successful build or Git push. The app stores work locally in a browser/device, with no server-side account database or cross-device sync.

## Android distribution

`./gradlew :app:assembleDebug :app:testDebugUnitTest` creates a debug APK. GitHub Actions uploads it as a workflow artifact after successful validation. Install on a physical device or emulator for interaction, lifecycle, document-picker, network, and Keystore tests.

Release builds need your own signing key and a separate release-validation process. Never publish a debug-signed APK as a production release.

## Shared inference access gate

Configure `GROQ_API_KEY` plus a separate random `PRAMANIX_SERVER_ACCESS_TOKEN` of 32–256 characters in server/hosting secrets. Users enter the deployment token in browser Settings; it is held only in memory and must be entered again after reload. All Express, Vercel and Netlify chat adapters enforce the same gate before using the server provider key. API clients send `X-Pramanix-Access-Token`. Missing/bad caller token returns 401, missing/invalid server token configuration returns 503; no provider request is made. Personal-key requests do not consume the server key and do not need this token.

This intentionally changes existing shared-key setup: `GROQ_API_KEY` alone no longer grants anonymous inference. Shared tokens are not user accounts; keep HTTPS, hosting authentication, distributed limits, usage monitoring and rotation procedures. Native Android calls Groq directly with its personal provider key.

The Vite development server binds to `127.0.0.1` by default. Opt into another bind address explicitly only when needed.
