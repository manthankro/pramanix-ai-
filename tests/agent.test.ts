import { test } from "node:test";
import assert from "node:assert/strict";
import { runAgent, normalizeRepo, parseAction } from "../src/agent/engine";
import { chat, parseChat, ChatError } from "../shared/chat";
import type { Project, Run } from "../src/agent/types";
const project: Project = {
  id: "p",
  name: "Test",
  repo: "owner/repo",
  description: "Test project",
  files: [
    { id: "f", name: "design.md", content: "Use PostgreSQL", createdAt: 1 },
  ],
  tasks: [],
  notes: "",
};
const initial = (): Run => ({
  id: "r",
  module: "builder",
  goal: "Design a system",
  createdAt: 1,
  status: "running",
  steps: [],
  messages: [{ role: "user", content: "Design a system" }],
  artifacts: [],
});
test("agent plans, reads real workspace data, creates a draft, and finishes", async () => {
  const actions = [
    { action: "plan", steps: ["Read source", "Write spec"] },
    { action: "workspace_read", name: "design.md" },
    { action: "artifact", name: "SRS.md", content: "# PostgreSQL system" },
    { action: "finish", answer: "Based on design.md, use PostgreSQL." },
  ];
  let i = 0;
  let observed = false;
  const result = await runAgent(
    initial(),
    project,
    { key: "", model: "test", remember: false },
    new AbortController().signal,
    () => {},
    async (messages) => {
      if (i === 2)
        observed = messages.some((m) => m.content.includes("Use PostgreSQL"));
      return JSON.stringify(actions[i++]);
    },
  );
  assert.equal(observed, true);
  assert.equal(result.status, "done");
  assert.equal(result.artifacts[0].name, "SRS.md");
  assert.equal(result.steps.length, 3);
  assert.ok(result.steps.every((s) => s.status === "done"));
});
test("tool failure is visible and fed back for recovery", async () => {
  let i = 0;
  const r = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async (history) => {
      if (i++ === 0)
        return JSON.stringify({ action: "workspace_read", name: "missing" });
      assert.match(history.at(-1)!.content, /does not exist/);
      return JSON.stringify({
        action: "finish",
        answer: "Please add the missing source.",
      });
    },
  );
  assert.equal(r.status, "done");
  assert.equal(r.steps[0].status, "error");
});
test("invalid responses fail honestly without invented output", async () => {
  const r = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async () => "{bad",
  );
  assert.equal(r.status, "error");
  assert.equal(r.artifacts.length, 0);
});
test("bounded loop terminates and cancellation prevents further work", async () => {
  let calls = 0;
  const r = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async () => {
      calls++;
      return JSON.stringify({ action: "workspace_read", name: "design.md" });
    },
  );
  assert.equal(calls, 10);
  assert.equal(r.status, "error");
  const c = new AbortController();
  c.abort();
  let invoked = false;
  const stopped = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    c.signal,
    () => {},
    async () => {
      invoked = true;
      return "";
    },
  );
  assert.equal(stopped.status, "cancelled");
  assert.equal(invoked, false);
});
test("rejects traversal artifact names and malformed repository identities", async () => {
  assert.equal(normalizeRepo("https://github.com/a/b.git"), "a/b");
  assert.throws(() => normalizeRepo("https://evil.example/repo"));
  assert.throws(() => parseAction("[]"));
  let i = 0;
  const r = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async () =>
      JSON.stringify(
        i++ === 0
          ? { action: "artifact", name: "../secret", content: "x" }
          : { action: "finish", answer: "No artifact." },
      ),
  );
  assert.equal(r.artifacts.length, 0);
  assert.equal(r.steps[0].status, "error");
});
test("chat validates context and preserves conversation with provider", async () => {
  assert.throws(() => parseChat({ messages: [] }));
  assert.throws(() =>
    parseChat({ messages: [{ role: "evil", content: "x" }] }),
  );
  assert.throws(() => parseChat({ userPrompt: "x", model: "unknown" }));
  const messages = [
    { role: "user", content: "First" },
    { role: "assistant", content: "Reply" },
    { role: "user", content: "Follow up" },
  ];
  let sent: unknown;
  const result = await chat({ messages }, "Bearer test", async (_url, init) => {
    sent = JSON.parse(String(init?.body));
    return Response.json({
      choices: [{ message: { content: "Contextual reply" } }],
    });
  });
  assert.deepEqual((sent as { messages: unknown }).messages, messages);
  assert.equal(result.reply, "Contextual reply");
});
test("provider failures and empty output cannot pass as success", async () => {
  await assert.rejects(
    () =>
      chat(
        { userPrompt: "x" },
        "Bearer test",
        async () => new Response("", { status: 401 }),
      ),
    (e: ChatError) => e.status === 502 && e.message.includes("rejected"),
  );
  await assert.rejects(
    () =>
      chat({ userPrompt: "x" }, "Bearer test", async () =>
        Response.json({ choices: [] }),
      ),
    /empty/,
  );
});

test("malformed model action is repaired once", async () => {
  let calls = 0;
  const result = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async (messages) => {
      if (calls++ === 0) return "I should plan this.";
      assert.match(messages.at(-1)!.content, /valid JSON/);
      return JSON.stringify({
        action: "finish",
        answer: "Recovered successfully.",
      });
    },
  );
  assert.equal(result.status, "done");
  assert.equal(result.steps[0].tool, "response_validation");
});

test("repository tool reads real metadata shape and propagates source evidence", async (context) => {
  context.mock.method(globalThis, "fetch", async () =>
    Response.json({
      full_name: "owner/repo",
      stargazers_count: 7,
      default_branch: "main",
    }),
  );
  let calls = 0;
  const result = await runAgent(
    initial(),
    project,
    { key: "", model: "", remember: false },
    new AbortController().signal,
    () => {},
    async (history) => {
      if (calls++ === 0)
        return JSON.stringify({ action: "github_read", path: "__overview__" });
      assert.match(history.at(-1)!.content, /"stars":7/);
      return JSON.stringify({
        action: "finish",
        answer: "GitHub reports 7 stars.",
      });
    },
  );
  assert.equal(result.status, "done");
  assert.equal(result.steps[0].tool, "github_read");
});
