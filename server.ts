import express, { Request, Response } from 'express';
import dotenv from 'dotenv';

dotenv.config();

const app = express();
const port = process.env.PORT || 3000;

app.use(express.json());

// Health check
app.get('/api/health', (_req: Request, res: Response) => {
  res.json({
    status: 'ok',
    app: 'Pramanix Engine',
    groqEnabled: !!process.env.GROQ_API_KEY,
    groqModel: process.env.GROQ_MODEL || 'llama-3.3-70b-versatile',
  });
});

// Groq Chat Proxy
app.post('/api/groq/chat', async (req: Request, res: Response) => {
  try {
    const { systemPrompt, userPrompt, model } = req.body;
    const apiKey = process.env.GROQ_API_KEY || req.headers.authorization?.replace('Bearer ', '');

    if (!apiKey) {
      return res.status(400).json({
        error: 'GROQ_API_KEY is required either in server environment or Authorization header.',
      });
    }

    const targetModel = model || process.env.GROQ_MODEL || 'llama-3.3-70b-versatile';

    const groqRes = await fetch('https://api.groq.com/openai/v1/chat/completions', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${apiKey}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        model: targetModel,
        messages: [
          ...(systemPrompt ? [{ role: 'system', content: systemPrompt }] : []),
          { role: 'user', content: userPrompt },
        ],
        temperature: 0.7,
        max_tokens: 1500,
      }),
    });

    if (!groqRes.ok) {
      const err = await groqRes.json().catch(() => ({}));
      return res.status(groqRes.status).json({
        error: err.error?.message || `Groq API responded with status ${groqRes.status}`,
      });
    }

    const data = (await groqRes.json()) as any;
    const reply = data.choices?.[0]?.message?.content || '';
    res.json({ reply, model: targetModel, latencyMs: 180 });
  } catch (err: any) {
    res.status(500).json({ error: err.message || 'Internal Server Error' });
  }
});

// Start server
app.listen(port, () => {
  console.log(`[Pramanix] Groq API Server running on port ${port}`);
});

export default app;
