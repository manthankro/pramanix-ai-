import type { VercelRequest, VercelResponse } from "@vercel/node";

export default async function handler(req: VercelRequest, res: VercelResponse) {
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Method not allowed." });
  }

  try {
    const body = typeof req.body === "string" ? JSON.parse(req.body) : (req.body ?? {});
    const { systemPrompt, userPrompt, model } = body as {
      systemPrompt?: unknown;
      userPrompt?: unknown;
      model?: unknown;
    };

    if (typeof userPrompt !== "string" || !userPrompt.trim()) {
      return res.status(400).json({ error: "userPrompt must be a non-empty string." });
    }

    const authorization = req.headers.authorization;
    const userKey = authorization?.startsWith("Bearer ")
      ? authorization.slice("Bearer ".length)
      : "";
    const apiKey = process.env.GROQ_API_KEY || userKey;

    if (!apiKey) {
      return res.status(503).json({
        error: "AI is not configured. Add GROQ_API_KEY in the hosting environment or enter your own Groq API key in Pramanix settings.",
      });
    }

    const targetModel =
      (typeof model === "string" && model.trim()) ||
      process.env.GROQ_MODEL ||
      "llama-3.3-70b-versatile";

    const groqRes = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${apiKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        model: targetModel,
        messages: [
          ...(typeof systemPrompt === "string" && systemPrompt.trim()
            ? [{ role: "system", content: systemPrompt }]
            : []),
          { role: "user", content: userPrompt },
        ],
        temperature: 0.7,
        max_tokens: 1500,
      }),
    });

    const data = await groqRes.json().catch(() => ({})) as {
      error?: { message?: string };
      choices?: Array<{ message?: { content?: string } }>;
    };

    if (!groqRes.ok) {
      return res.status(groqRes.status).json({
        error: data.error?.message || `Groq API responded with status ${groqRes.status}.`,
      });
    }

    return res.status(200).json({
      reply: data.choices?.[0]?.message?.content || "",
      model: targetModel,
    });
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : "Unexpected server error.";
    return res.status(500).json({ error: message });
  }
}
