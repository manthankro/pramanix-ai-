import { RepoData } from "../types";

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
    console.error(e);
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
    console.error(e);
  }
}

export async function sendGroqChat(
  systemPrompt: string,
  userPrompt: string,
  model = getStoredGroqModel()
): Promise<string> {
  const apiKey = getStoredGroqApiKey();
  if (apiKey) {
    // Direct client Groq API call
    const res = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${apiKey}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model,
        messages: [
          ...(systemPrompt ? [{ role: "system", content: systemPrompt }] : []),
          { role: "user", content: userPrompt }
        ],
        temperature: 0.7,
        max_tokens: 1500
      })
    });

    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.error?.message || `Groq HTTP error ${res.status}`);
    }

    const data = await res.json();
    return data.choices?.[0]?.message?.content || "";
  }

  // Fallback to local server proxy if available
  const res = await fetch("/api/groq/chat", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ systemPrompt, userPrompt, model })
  }).catch(() => null);

  if (res && res.ok) {
    const data = await res.json();
    return data.reply || "";
  }

  // Offline mentor fallback
  return generateOfflineMentorReply(userPrompt);
}

function generateOfflineMentorReply(query: string): string {
  const q = query.toLowerCase();
  if (q.includes("viva") || q.includes("defense")) {
    return "### 🎓 Viva Defense Advice\nExternal university examiners evaluate: 1. Core Problem Statement, 2. Architectural Trade-offs, 3. Big-O Complexity, and 4. Failure mitigation.\n\n*Configure your Groq API key in the top bar for live LPU reasoning (~180ms).*";
  }
  if (q.includes("complexity") || q.includes("big o")) {
    return "### ⏱️ Complexity Derivation\n- Hash Map Lookup: O(1) average, O(N) worst-case collision\n- Topological Sort: O(V + E)\n- QuickSort Partitioning: O(N log N) average, O(N²) worst-case";
  }
  return "### 🚀 Pramanix Engineering Mentor\nFocus on clean architecture, defensive argument validation, and explicit test coverage. Configure your Groq API key in the header to unlock real-time Groq LPU inference.";
}

export function getDownloadZipUrl(repo = "manthankro/pramanix-ai-", branch = "main"): string {
  return `https://github.com/${repo}/archive/refs/heads/${branch}.zip`;
}
