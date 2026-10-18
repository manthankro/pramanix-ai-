# Pramanix AI — Codethon deployment

## Deploy the web app on Vercel

This repository contains a Vite/React frontend and Vercel serverless endpoints in `api/`. The Android app is separate and is not deployed by the web deployment.

1. Open https://vercel.com/new and import `manthankro/pramanix-ai-` from GitHub.
2. Use the repository root as the project root. Vercel should detect Vite; use `npm run build` as the build command and `dist` as the output directory if prompted.
3. In Project Settings → Environment Variables, add:
   - `GROQ_API_KEY` — your private Groq API key (mark it sensitive/encrypted if offered).
   - `GROQ_MODEL` — `llama-3.3-70b-versatile` (optional; this is the default).
4. Deploy or redeploy after adding environment variables.
5. Test `https://YOUR-DEPLOYMENT/api/health`. It should return JSON with `status: "ok"` and `groqEnabled: true`.
6. Open the deployed app and test one AI interaction. If `groqEnabled` is false, check the environment variable and redeploy.

## Local development

Use Node.js 22 or newer.

```bash
npm install
cp .env.example .env
# Add GROQ_API_KEY to .env if you want server-side AI
npm run server
# In a second terminal:
npm run dev
```

Open http://localhost:3000. Vite proxies `/api/*` to the Express server on port 3001.

## Security notes

- Never commit a real API key or paste it into source files.
- A key entered by a user in the app is stored in that browser's local storage and is sent to Groq from that browser. Use the server environment variable for a shared showcase deployment.
- The health endpoint reports whether a server-side key exists; it never returns the key.
- The health endpoint only confirms that the server is running, not that Groq credentials or model access are valid. Test a real chat request too.
