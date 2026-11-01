import { test, expect } from "@playwright/test";
async function nav(page: import("@playwright/test").Page, name: string) {
  if (
    await page
      .getByRole("button", { name: "Open navigation", exact: true })
      .isVisible()
  )
    await page
      .getByRole("button", { name: "Open navigation", exact: true })
      .click();
  await page
    .getByRole("navigation", { name: "Modules" })
    .getByRole("button", { name, exact: true })
    .click();
}
test.beforeEach(async ({ page }) => {
  await page.route("**/api/health", (r) =>
    r.fulfill({ json: { status: "ok", groqEnabled: true } }),
  );
});
test("workspace edits persist; all modules open; responsive layout fits", async ({
  page,
}) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { name: /Big ideas/ })).toBeVisible();
  await nav(page, "Workspace");
  await page
    .getByLabel("Project name", { exact: true })
    .fill("Campus scheduler");
  await page
    .getByLabel("New task", { exact: true })
    .fill("Validate booking constraints");
  await page.getByRole("button", { name: "Add task", exact: true }).click();
  await page
    .getByLabel("Status for Validate booking constraints")
    .selectOption("done");
  await page.reload();
  await nav(page, "Workspace");
  await expect(page.getByLabel("Project name", { exact: true })).toHaveValue(
    "Campus scheduler",
  );
  await expect(
    page.getByLabel("Status for Validate booking constraints"),
  ).toHaveValue("done");
  await page.getByRole("button", { name: "New file", exact: true }).click();
  await page.getByLabel("File name", { exact: true }).fill("requirements.md");
  await page
    .getByLabel("File content", { exact: true })
    .fill("Prevent overlapping bookings.");
  await page
    .getByRole("button", { name: "Close file editor", exact: true })
    .click();
  await expect(
    page.getByRole("button", { name: /requirements.md/ }),
  ).toBeVisible();
  for (const name of [
    "Repository",
    "Project builder",
    "Code review",
    "Viva practice",
    "Engineering tutor",
    "Study notes",
    "Research desk",
    "Career coach",
    "Conversation",
  ]) {
    await nav(page, name);
    await expect(
      page.getByRole("heading", { name, exact: true }),
    ).toBeVisible();
  }
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= innerWidth,
    ),
  ).toBe(true);
});
test("agent performs multiple steps, saves artifact, and carries follow-up context", async ({
  page,
}) => {
  let turn = 0;
  let followUpContext = false;
  await page.route("**/api/groq/chat", async (route) => {
    const body = route.request().postDataJSON();
    const actions = [
      { action: "plan", steps: ["Write a useful specification"] },
      {
        action: "artifact",
        name: "SRS.md",
        content: "# Booking system\n\nPrevent overlapping bookings.",
      },
      {
        action: "finish",
        answer: "Created a specification with acceptance criteria.",
      },
      { action: "finish", answer: "The overlap constraint is essential." },
    ];
    if (turn === 3)
      followUpContext = body.messages.some((m: { content: string }) =>
        m.content.includes("Created a specification"),
      );
    await route.fulfill({
      json: { reply: JSON.stringify(actions[Math.min(turn++, 3)]) },
    });
  });
  await page.goto("/");
  await page
    .getByLabel("Your goal", { exact: true })
    .fill("Specify a booking system");
  await page.getByRole("button", { name: "Run agent", exact: true }).click();
  await expect(page.getByText("Run completed", { exact: true })).toBeVisible();
  await expect(
    page.getByText("Created a specification with acceptance criteria.", {
      exact: true,
    }),
  ).toBeVisible();
  await page
    .getByRole("button", { name: "Save to workspace", exact: true })
    .click();
  await page
    .getByLabel("Your goal", { exact: true })
    .fill("Explain the overlap constraint");
  await page.getByRole("button", { name: "Run agent", exact: true }).click();
  await expect(
    page.getByText("The overlap constraint is essential.", { exact: true }),
  ).toBeVisible();
  expect(followUpContext).toBe(true);
  await nav(page, "Workspace");
  await expect(page.getByRole("button", { name: /SRS.md/ })).toBeVisible();
});
test("provider errors and cancellation are clear; secrets default to memory", async ({
  page,
}) => {
  await page.route("**/api/groq/chat", (r) =>
    r.fulfill({ status: 503, json: { error: "AI needs a configured key." } }),
  );
  await page.goto("/");
  await page
    .getByLabel("Your goal", { exact: true })
    .fill("Help with my project");
  await page.getByRole("button", { name: "Run agent", exact: true }).click();
  await expect(page.getByRole("alert")).toContainText(
    "AI needs a configured key.",
  );
  await page.getByRole("button", { name: "Settings", exact: true }).click();
  await page
    .getByLabel("Groq API key", { exact: true })
    .fill("test-memory-only");
  await page
    .getByLabel("Deployment access token", { exact: true })
    .fill("synthetic-deployment-token-memory-only");
  await page
    .getByRole("button", { name: "Save settings", exact: true })
    .click();
  expect(
    await page.evaluate(() =>
      JSON.parse(localStorage.getItem("pramanix.key.v2") || '""'),
    ),
  ).toBe("");
  await page.route("https://api.groq.com/**", async (r) => {
    await new Promise((resolve) => setTimeout(resolve, 1500));
    await r
      .fulfill({
        json: {
          choices: [
            {
              message: {
                content: '{"action":"finish","answer":"Should be cancelled"}',
              },
            },
          ],
        },
      })
      .catch(() => {});
  });
  await page.getByLabel("Your goal", { exact: true }).fill("A longer run");
  await page.getByRole("button", { name: "Run agent", exact: true }).click();
  await page.getByRole("button", { name: "Stop run", exact: true }).click();
  await expect(
    page.getByText("Run stopped", { exact: true }).first(),
  ).toBeVisible();
  await expect(page.getByText("Should be cancelled")).toHaveCount(0);
  expect(await page.evaluate(() => JSON.stringify(localStorage))).not.toContain(
    "synthetic-deployment-token-memory-only",
  );
  await page.reload();
  await page.getByRole("button", { name: "Settings", exact: true }).click();
  await expect(
    page.getByLabel("Deployment access token", { exact: true }),
  ).toHaveValue("");
});

test("each specialist routes its goal and context through the agent", async ({
  page,
}) => {
  const instructions: Record<string, string> = {
    Repository: "connected repository",
    "Project builder": "project specification",
    "Code review": "correctness, complexity",
    "Viva practice": "adaptive oral defense",
    "Engineering tutor": "worked example",
    "Study notes": "document context",
    "Research desk": "research plan",
    "Career coach": "resume",
    Conversation: "engineering question",
  };
  let expected = "";
  await page.route("**/api/groq/chat", async (route) => {
    const messages = route.request().postDataJSON().messages;
    expect(messages[0].content).toContain(instructions[expected]);
    expect(
      messages.some((m: { content: string }) =>
        m.content.includes("Evidence: source material"),
      ),
    ).toBe(true);
    await route.fulfill({
      json: {
        reply: JSON.stringify({
          action: "finish",
          answer: `Completed ${expected} with supplied context.`,
        }),
      },
    });
  });
  await page.goto("/");
  for (const name of Object.keys(instructions)) {
    expected = name;
    await nav(page, name);
    if (
      !(await page
        .getByLabel("Additional context", { exact: true })
        .isVisible())
    )
      await page
        .getByRole("button", { name: "Add context", exact: true })
        .click();
    await page
      .getByLabel("Additional context", { exact: true })
      .fill("Evidence: source material");
    await page
      .getByLabel("Your goal", { exact: true })
      .fill(`Help with ${name}`);
    await page.getByRole("button", { name: "Run agent", exact: true }).click();
    await expect(
      page.getByText(`Completed ${name} with supplied context.`, {
        exact: true,
      }),
    ).toBeVisible();
  }
});

test("PDF source extraction adds readable document context", async ({
  page,
}) => {
  await page.goto("/");
  await page
    .getByLabel("Upload workspace text file", { exact: true })
    .setInputFiles("tests/fixtures/study.pdf");
  await expect(page.getByRole("status")).toContainText(
    "study.pdf added to project context.",
    { timeout: 20000 },
  );
  await nav(page, "Workspace");
  await page.getByRole("button", { name: /study.pdf.txt/ }).click();
  await expect(page.getByLabel("File content", { exact: true })).toContainText(
    "PostgreSQL prevents duplicate bookings",
  );
});
