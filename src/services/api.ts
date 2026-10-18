export function getStoredGroqApiKey(): string {
  try {
    return localStorage.getItem("pramanix_groq_api_key") || "";
  } catch {
    return "";
  }
}

export function setStoredGroqApiKey(key: string): void {
  try {
    localStorage.setItem("pramanix_groq_api_key", key.trim());
  } catch (e) {
    console.error("Unable to save Groq API key in this browser.", e);
  }
}

export function getStoredGroqModel(): string {
  try {
    return localStorage.getItem("pramanix_groq_model") || "llama-3.3-70b-versatile";
  } catch {
    return "llama-3.3-70b-versatile";
  }
}

export function setStoredGroqModel(model: string): void {
  try {
    localStorage.setItem("pramanix_groq_model", model);
  } catch (e) {
    console.error("Unable to save Groq model in this browser.", e);
  }
}

export async function sendGroqChat(
  systemPrompt: string,
  userPrompt: string,
  model = getStoredGroqModel()
): Promise<string> {
  const apiKey = getStoredGroqApiKey();

  // When a user supplies their own key, use it directly; otherwise use the server proxy.
  const endpoint = apiKey
    ? "https://api.groq.com/openai/v1/chat/completions"
    : (import.meta.env.DEV ? "/api/groq/chat" : "/.netlify/functions/groq-chat");
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (apiKey) headers.Authorization = `Bearer ${apiKey}`;

  const payload = apiKey
    ? {
        model,
        messages: [
          ...(systemPrompt ? [{ role: "system", content: systemPrompt }] : []),
          { role: "user", content: userPrompt },
        ],
        temperature: 0.7,
        max_tokens: 1500,
      }
    : { systemPrompt, userPrompt, model };

  let res: Response;
  try {
    res = await fetch(endpoint, {
      method: "POST",
      headers,
      body: JSON.stringify(payload),
    });
  } catch {
    throw new Error(
      "Could not reach the AI service. Check your internet connection and confirm the Pramanix API is deployed."
    );
  }

  const data = await res.json().catch(() => ({})) as {
    error?: string | { message?: string };
    choices?: Array<{ message?: { content?: string } }>;
    reply?: string;
  };

  if (!res.ok) {
    const apiError =
      typeof data.error === "string"
        ? data.error
        : data.error?.message;
    throw new Error(apiError || `AI request failed (HTTP ${res.status}). Check your Groq configuration.`);
  }

  const reply = apiKey ? data.choices?.[0]?.message?.content : data.reply;
  if (typeof reply !== "string" || !reply.trim()) {
    throw new Error("The AI service returned an empty response. Please try again.");
  }
  return reply;
}

export function getDownloadZipUrl(repo = "manthankro/pramanix-ai-", branch = "main"): string {
  return `https://github.com/${repo}/archive/refs/heads/${branch}.zip`;
}
