import express from "express";
import dotenv from "dotenv";
import { chat, ChatError } from "./shared/chat";
dotenv.config();
const app = express();
app.use(express.json({ limit: "256kb" }));
app.get("/api/health", (_req, res) => {
  res.json({
    status: "ok",
    app: "Pramanix Engine",
    groqEnabled: Boolean(process.env.GROQ_API_KEY),
    groqModel: process.env.GROQ_MODEL || "llama-3.3-70b-versatile",
  });
});
// A bounded per-process limiter protects the local/server deployment. Serverless hosts
// should additionally configure their platform's distributed rate limiting.
const requests = new Map<string, { count: number; until: number }>();
app.post("/api/groq/chat", async (req, res) => {
  const now = Date.now();
  for (const [k, v] of requests) if (v.until < now) requests.delete(k);
  const key = req.ip || "local";
  const entry = requests.get(key) || { count: 0, until: now + 60000 };
  requests.set(key, entry);
  if (++entry.count > 30) {
    res
      .status(429)
      .json({ error: "Too many requests. Try again in a minute." });
    return;
  }
  try {
    res.json(
      await chat(
        req.body,
        req.headers.authorization,
        fetch,
        req.get("X-Pramanix-Access-Token"),
      ),
    );
  } catch (e) {
    res.status(e instanceof ChatError ? e.status : 500).json({
      error: e instanceof ChatError ? e.message : "Unexpected server error.",
    });
  }
});
app.use(
  (
    err: { type?: string },
    _req: express.Request,
    res: express.Response,
    _next: express.NextFunction,
  ) => {
    res.status(err.type === "entity.too.large" ? 413 : 400).json({
      error:
        err.type === "entity.too.large"
          ? "Request body is too large."
          : "Invalid JSON request.",
    });
  },
);
if (process.env.VERCEL !== "1")
  app.listen(Number(process.env.PORT) || 3001, () =>
    console.log(
      "[Pramanix] API listening on port",
      Number(process.env.PORT) || 3001,
    ),
  );
export default app;
