import { test } from "node:test";
import assert from "node:assert/strict";
import { chat, ChatError } from "../shared/chat";
import { complete } from "../src/agent/provider";

const token = "synthetic-access-token-for-fixtures-only";

test("shared server key cannot be used without configured and matching access", async (context) => {
  const previousKey = process.env.GROQ_API_KEY;
  process.env.GROQ_API_KEY = "synthetic-provider-fixture";
  context.after(() => {
    if (previousKey === undefined) delete process.env.GROQ_API_KEY;
    else process.env.GROQ_API_KEY = previousKey;
  });
  // Restore environment without printing any existing configuration values.
  const previous = process.env.PRAMANIX_SERVER_ACCESS_TOKEN;
  context.after(() => {
    if (previous === undefined) delete process.env.PRAMANIX_SERVER_ACCESS_TOKEN;
    else process.env.PRAMANIX_SERVER_ACCESS_TOKEN = previous;
  });
  let calls = 0;
  const provider: typeof fetch = async () => {
    calls++;
    return Response.json({ choices: [{ message: { content: "fixture" } }] });
  };
  delete process.env.PRAMANIX_SERVER_ACCESS_TOKEN;
  await assert.rejects(
    () => chat({ userPrompt: "fixture" }, undefined, provider),
    (e: ChatError) => e.status === 503,
  );
  process.env.PRAMANIX_SERVER_ACCESS_TOKEN = token;
  for (const bad of [undefined, "wrong", "x".repeat(token.length)])
    await assert.rejects(
      () => chat({ userPrompt: "fixture" }, undefined, provider, bad),
      (e: ChatError) => e.status === 401,
    );
  assert.equal(calls, 0);
  assert.equal(
    (await chat({ userPrompt: "fixture" }, undefined, provider, token)).reply,
    "fixture",
  );
  assert.equal(calls, 1);
});

test("deployment access token is sent only to same-origin shared inference", async (context) => {
  const captured: { url: string; headers: Record<string, string> }[] = [];
  context.mock.method(globalThis, "fetch", async (url, init) => {
    captured.push({ url: String(url), headers: init.headers });
    return Response.json({
      reply: "fixture",
      choices: [{ message: { content: "fixture" } }],
    });
  });
  const messages = [{ role: "user" as const, content: "fixture" }];
  await complete(messages, {
    key: "",
    model: "llama-3.3-70b-versatile",
    remember: false,
    accessToken: token,
  });
  await complete(messages, {
    key: "synthetic-personal",
    model: "llama-3.3-70b-versatile",
    remember: false,
    accessToken: token,
  });
  assert.equal(captured[0].url, "/api/groq/chat");
  assert.equal(captured[0].headers["X-Pramanix-Access-Token"], token);
  assert.equal(captured[1].headers["X-Pramanix-Access-Token"], undefined);
});
