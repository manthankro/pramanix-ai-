import type { ApiRequest, ApiResponse } from "../shared/http";

export default function handler(_req: ApiRequest, res: ApiResponse) {
  return res.status(200).json({
    status: "ok",
    app: "Pramanix Engine",
    groqEnabled: Boolean(process.env.GROQ_API_KEY),
    groqModel: process.env.GROQ_MODEL || "llama-3.3-70b-versatile",
  });
}
