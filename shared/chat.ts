import { timingSafeEqual } from "node:crypto";
export class ChatError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}
export interface ProviderMessage {
  role: "system" | "user" | "assistant";
  content: string;
}
export function parseChat(body: unknown): {
  messages: ProviderMessage[];
  model: string;
} {
  if (!body || typeof body !== "object")
    throw new ChatError(400, "A JSON request body is required.");
  const b = body as Record<string, unknown>;
  const messages = Array.isArray(b.messages)
    ? b.messages
    : [
        ...(typeof b.systemPrompt === "string" && b.systemPrompt.trim()
          ? [{ role: "system", content: b.systemPrompt }]
          : []),
        { role: "user", content: b.userPrompt },
      ];
  if (
    !messages.length ||
    messages.length > 24 ||
    messages.some(
      (m) =>
        !m ||
        !["system", "user", "assistant"].includes(m.role) ||
        typeof m.content !== "string" ||
        !m.content.trim() ||
        m.content.length > 60000,
    ) ||
    messages.reduce((n, m) => n + (m.content?.length || 0), 0) > 100000 ||
    !messages.some((m) => m.role === "user")
  )
    throw new ChatError(
      400,
      "Provide 1–24 valid messages, including a user message, within the 100,000 character context limit.",
    );
  const model =
    typeof b.model === "string"
      ? b.model
      : process.env.GROQ_MODEL || "llama-3.3-70b-versatile";
  if (!["llama-3.3-70b-versatile", "llama-3.1-8b-instant"].includes(model))
    throw new ChatError(400, "Choose a supported Groq model.");
  return { messages, model };
}
export async function chat(
  body: unknown,
  authorization?: string,
  providerFetch: typeof fetch = fetch,
  accessToken?: string,
) {
  const { messages, model } = parseChat(body);
  const userKey = authorization?.startsWith("Bearer ")
    ? authorization.slice(7).trim()
    : "";
  const key = userKey || process.env.GROQ_API_KEY;
  if (!key)
    throw new ChatError(
      503,
      "AI is not connected. Add a Groq key in Settings or configure GROQ_API_KEY on the server.",
    );
  if (!userKey) {
    const expected = process.env.PRAMANIX_SERVER_ACCESS_TOKEN || "";
    if (expected.length < 32 || expected.length > 256)
      throw new ChatError(
        503,
        "Shared AI access is not configured. Ask the administrator to configure PRAMANIX_SERVER_ACCESS_TOKEN or use your own Groq key.",
      );
    const actualBytes = Buffer.from(accessToken || "");
    const expectedBytes = Buffer.from(expected);
    if (
      actualBytes.length !== expectedBytes.length ||
      !timingSafeEqual(actualBytes, expectedBytes)
    )
      throw new ChatError(
        401,
        "Enter the deployment access token in Settings to use shared AI.",
      );
  }
  let response: Response;
  try {
    response = await providerFetch(
      "https://api.groq.com/openai/v1/chat/completions",
      {
        method: "POST",
        signal: AbortSignal.timeout(55000),
        headers: {
          Authorization: `Bearer ${key}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          model,
          messages,
          temperature: 0.3,
          max_tokens: 4000,
        }),
      },
    );
  } catch {
    throw new ChatError(
      502,
      "Unable to reach Groq. Check provider access and try again.",
    );
  }
  const data = await response.json().catch(() => ({}));
  if (!response.ok)
    throw new ChatError(
      response.status === 429 ? 429 : 502,
      response.status === 401
        ? "Groq rejected the API key. Update it in Settings."
        : response.status === 429
          ? "Groq rate limit reached. Wait a moment and retry."
          : "Groq could not complete this request. Check your model access and retry.",
    );
  const reply = data.choices?.[0]?.message?.content;
  if (typeof reply !== "string" || !reply.trim())
    throw new ChatError(502, "Groq returned an empty response. Please retry.");
  return { reply, model };
}
