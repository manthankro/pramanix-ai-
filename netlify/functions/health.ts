import type { Handler } from "@netlify/functions";

export const handler: Handler = async () => ({
  statusCode: 200,
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    status: "ok",
    app: "Pramanix Engine",
    groqEnabled: Boolean(process.env.GROQ_API_KEY),
    groqModel: process.env.GROQ_MODEL || "llama-3.3-70b-versatile",
  }),
});
