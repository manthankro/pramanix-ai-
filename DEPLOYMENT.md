# Pramanix AI — Codethon deployment

## Deploy on Netlify

This project has a Vite/React frontend and Netlify Functions for server-side Groq chat. The native Android app is separate and is not deployed by the web deployment.

1. Open https://app.netlify.com/start and choose **Import from Git**.
2. Connect GitHub and select `manthankro/pramanix-ai-`.
3. Select the branch `codethon-deploy-fixes` while testing this pull request, or select `main` after the pull request is merged.
4. Netlify should read `netlify.toml`. Verify build command `npm run build`, publish directory `dist`, and functions directory `netlify/functions`.
5. In Site configuration → Environment variables, add:
   - `GROQ_API_KEY` — your private Groq API key.
   - `GROQ_MODEL` — `llama-3.3-70b-versatile` (optional; this is the default).
6. Deploy the site. If you add/change environment variables after deploying, trigger a new deploy.
7. Test `https://YOUR-SITE.netlify.app/api/health`. It should return JSON with `status: "ok"` and `groqEnabled: true`.
8. Test an actual AI interaction in the app. A health check only verifies the function runs; it does not validate Groq credentials or model access.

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

Open http://localhost:3000. Vite proxies `/api/*` to the local Express server on port 3001. The production frontend calls Netlify Functions.

## Security notes

- Never commit a real API key or paste it into chat.
- A key entered by a user in app settings is stored in that browser's local storage and sent to Groq directly from the browser. For the shared codethon demo, use the Netlify environment variable.
- The health endpoint reports whether a server-side key exists; it never returns the key.
