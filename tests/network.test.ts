import { test } from "node:test";
import assert from "node:assert/strict";
import { readJsonBounded } from "../src/agent/network";
import { githubRead, researchSearch } from "../src/agent/engine";

test("metadata byte cap stops a streamed response with a false length", async () => {
  let cancelled = false;
  const body = new ReadableStream<Uint8Array>({
    pull(controller) {
      controller.enqueue(new TextEncoder().encode("界".repeat(100)));
    },
    cancel() {
      cancelled = true;
    },
  });
  await assert.rejects(
    () =>
      readJsonBounded(
        new Response(body, { headers: { "content-length": "1" } }),
        500,
      ),
    /too large/,
  );
  assert(cancelled);
});

test("valid UTF-8 metadata survives chunk boundaries; invalid JSON fails", async () => {
  const bytes = new TextEncoder().encode('{"title":"界"}');
  const body = new ReadableStream<Uint8Array>({
    start(c) {
      c.enqueue(bytes.slice(0, 11));
      c.enqueue(bytes.slice(11));
      c.close();
    },
  });
  assert.deepEqual(await readJsonBounded(new Response(body)), { title: "界" });
  await assert.rejects(() => readJsonBounded(new Response("{broken")));
});

test("both external metadata tools enforce the response budget", async (context) => {
  context.mock.method(
    globalThis,
    "fetch",
    async () => new Response("x".repeat(262145)),
  );
  await assert.rejects(
    () => githubRead("owner/repo", "README.md"),
    /too large/,
  );
  await assert.rejects(() => researchSearch("synthetic fixture"), /too large/);
});
