import type { ApiRequest, ApiResponse } from "../../shared/http";
import { chat, ChatError } from "../../shared/chat";
export default async function handler(req: ApiRequest, res: ApiResponse) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Method not allowed." });
  }
  let body: unknown;
  try {
    body = typeof req.body === "string" ? JSON.parse(req.body) : req.body;
  } catch {
    return res.status(400).json({ error: "Invalid JSON request." });
  }
  try {
    return res
      .status(200)
      .json(
        await chat(
          body,
          req.headers.authorization,
          fetch,
          typeof req.headers["x-pramanix-access-token"] === "string"
            ? req.headers["x-pramanix-access-token"]
            : undefined,
        ),
      );
  } catch (e) {
    return res.status(e instanceof ChatError ? e.status : 500).json({
      error: e instanceof ChatError ? e.message : "Unexpected server error.",
    });
  }
}
