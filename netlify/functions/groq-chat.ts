import type { Handler } from "@netlify/functions";

export const handler: Handler = async (event) => {
  if (event.httpMethod !== "POST") {
    return {
      statusCode: 405,
      headers: { Allow: "POST", "Content-Type": "application/json" },
      body: JSON.stringify({ error: "Method not allowed." }),
    };
  }

  try {
    const body = JSON.parse(event.body || "{}") as {
      systemPrompt?: unknown;
      userPrompt?: unknown;
      model?: unknown;
    };

    if (typeof body.userPrompt !== "string" || !body.userPrompt.trim()) {
      return {
        statusCode: 400,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ error: "userPrompt must be a non-empty string." }),
      };
    }

    const authorization = event.headers.authorization || event.headers.Authorization || "";
    const userKey = authorization.startsWith("Bearer ") ? authorization.slice(7) : "";
    const apiKey = process.env.GROQ_API_KEY || userKey;

    if (!apiKey) {
      return {
        statusCode: 503,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          error: "AI is not configured. Add GROQ_API_KEY in Netlify site environment variables or enter your own key in Pramanix settings.",
        }),
      };
    }

    const model =
      (typeof body.model === "string" && body.model.trim()) ||
      process.env.GROQ_MODEL ||
      "llama-3.3-70b-versatile";

    const groqResponse = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${apiKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        model,
        messages: [
          ...(typeof body.systemPrompt === "string" && body.systemPrompt.trim()
            ? [{ role: "system", content: body.systemPrompt }]
            : []),
          { role: "user", content: body.userPrompt },
        ],
        temperature: 0.7,
        max_tokens: 1500,
      }),
    });

    const data = await groqResponse.json().catch(() => ({})) as {
      error?: { message?: string };
      choices?: Array<{ message?: { content?: string } }>;
    };

    if (!groqResponse.ok) {
      return {
        statusCode: groqResponse.status,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          error: data.error?.message || `Groq API responded with status ${groqResponse.status}.`,
        }),
      };
    }

    return {
      statusCode: 200,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        reply: data.choices?.[0]?.message?.content || "",
        model,
      }),
    };
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : "Unexpected server error.";
    return {
      statusCode: 500,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ error: message }),
    };
  }
};
