import type { Message } from "./types";
export interface Settings {
  key: string;
  model: string;
  remember: boolean;
  accessToken?: string;
}
export async function complete(
  messages: Message[],
  settings: Settings,
  signal?: AbortSignal,
): Promise<string> {
  const direct = Boolean(settings.key.trim());
  const response = await fetch(
    direct
      ? "https://api.groq.com/openai/v1/chat/completions"
      : "/api/groq/chat",
    {
      method: "POST",
      signal: signal
        ? AbortSignal.any([signal, AbortSignal.timeout(60000)])
        : AbortSignal.timeout(60000),
      headers: {
        "Content-Type": "application/json",
        ...(direct ? { Authorization: `Bearer ${settings.key.trim()}` } : {}),
        ...(!direct && settings.accessToken
          ? { "X-Pramanix-Access-Token": settings.accessToken }
          : {}),
      },
      body: JSON.stringify(
        direct
          ? {
              model: settings.model,
              messages,
              temperature: 0.3,
              max_tokens: 4000,
            }
          : { model: settings.model, messages },
      ),
    },
  );
  const data = await response.json().catch(() => ({}));
  if (!response.ok)
    throw new Error(
      typeof data.error === "string"
        ? data.error
        : data.error?.message || `AI service returned HTTP ${response.status}.`,
    );
  const reply = direct ? data.choices?.[0]?.message?.content : data.reply;
  if (typeof reply !== "string" || !reply.trim())
    throw new Error("The AI service returned an empty response. Try again.");
  return reply;
}
