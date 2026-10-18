import express, { Request, Response } from 'express';
import dotenv from 'dotenv';

dotenv.config();

const app = express();
const port = Number(process.env.PORT) || 3001;

app.use(express.json({ limit: '1mb' }));

app.get('/api/health', (_req: Request, res: Response) => {
  res.json({
    status: 'ok',
    app: 'Pramanix Engine',
    groqEnabled: Boolean(process.env.GROQ_API_KEY),
    groqModel: process.env.GROQ_MODEL || 'llama-3.3-70b-versatile',
  });
});

app.post('/api/groq/chat', async (req: Request, res: Response) => {
  try {
    const { systemPrompt, userPrompt, model } = req.body ?? {};
    if (typeof userPrompt !== 'string' || !userPrompt.trim()) {
      return res.status(400).json({ error: 'userPrompt must be a non-empty string.' });
    }

    const headerKey = req.headers.authorization?.startsWith('Bearer ')
      ? req.headers.authorization.slice('Bearer '.length)
      : undefined;
    const apiKey = process.env.GROQ_API_KEY || headerKey;

    if (!apiKey) {
      return res.status(503).json({
        error: 'AI is not configured. Add GROQ_API_KEY to the deployment environment or enter your own Groq key in app settings.',
      });
    }

    const targetModel =
      (typeof model === 'string' && model.trim()) ||
      process.env.GROQ_MODEL ||
      'llama-3.3-70b-versatile';

    const groqRes = await fetch('https://api.groq.com/openai/v1/chat/completions', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${apiKey}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        model: targetModel,
        messages: [
          ...(typeof systemPrompt === 'string' && systemPrompt.trim()
            ? [{ role: 'system', content: systemPrompt }]
            : []),
          { role: 'user', content: userPrompt },
        ],
        temperature: 0.7,
        max_tokens: 1500,
      }),
    });

    if (!groqRes.ok) {
      const err = (await groqRes.json().catch(() => ({}))) as {
        error?: { message?: string };
      };
      return res.status(groqRes.status).json({
        error: err.error?.message || `Groq API responded with status ${groqRes.status}`,
      });
    }

    const data = (await groqRes.json()) as {
      choices?: Array<{ message?: { content?: string } }>;
    };
    const reply = data.choices?.[0]?.message?.content || '';
    return res.json({ reply, model: targetModel });
  } catch (err: unknown) {
    const message = err instanceof Error ? err.message : 'Internal Server Error';
    return res.status(500).json({ error: message });
  }
});

// Vercel invokes the exported Express app as a serverless function.
// Locally, start a listener for the development backend.
if (process.env.VERCEL !== '1') {
  app.listen(port, () => {
    console.log(`[Pramanix] Groq API Server running on port ${port}`);
  });
}

export default app;
