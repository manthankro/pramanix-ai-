import { useEffect, useRef, useState, type FormEvent } from "react";
import { icons as Icons } from "./components/icons";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import {
  MODULES,
  type ModuleId,
  type Run,
  type FileArtifact,
  type Project,
} from "./agent/types";
import {
  loadProject,
  loadRuns,
  readSaved,
  save,
  download,
} from "./agent/storage";
import { runAgent, githubRead, normalizeRepo } from "./agent/engine";
import { complete, type Settings } from "./agent/provider";

const suggestions: Record<string, string[]> = {
  agent: [
    "Find the biggest risks in my project",
    "Create an implementation roadmap",
    "Help me prepare for my project defense",
  ],
  github: [
    "Explain the repository architecture",
    "Review dependencies and testing gaps",
    "Find the best place to start contributing",
  ],
  builder: [
    "Design a campus resource booking system",
    "Specify an accessible study companion",
    "Plan an IoT air-quality dashboard",
  ],
  coding: [
    "Find bugs and edge cases in my code",
    "Explain time and space complexity",
    "Propose a refactor with regression tests",
  ],
  viva: [
    "Start my project defense",
    "Ask me an architecture question",
    "Evaluate my answer in the context below",
  ],
  tutor: [
    "Explain database indexing with examples",
    "Teach me how backpressure works",
    "Quiz me on distributed consensus",
  ],
  notes: [
    "Create revision notes from my document",
    "Generate ten flashcards",
    "Build a practice quiz with explanations",
  ],
  research: [
    "Compare the approaches in my sources",
    "Create a literature review plan",
    "Identify gaps in my research proposal",
  ],
  career: [
    "Review my resume for this role",
    "Run a backend engineering interview",
    "Improve my project experience bullets",
  ],
  chat: [
    "Help me reason about an architecture decision",
    "Explain a concept from my project",
    "What should I work on next?",
  ],
};
function Icon({ name, size = 18 }: { name: string; size?: number }) {
  const Component =
    (Icons as unknown as Record<string, typeof Icons.Sparkles>)[name] ||
    Icons.Sparkles;
  return <Component size={size} aria-hidden="true" />;
}
function Markdown({ children }: { children: string }) {
  return (
    <div className="markdown">
      <ReactMarkdown remarkPlugins={[remarkGfm]}>{children}</ReactMarkdown>
    </div>
  );
}
function uid() {
  return crypto.randomUUID();
}

export default function App() {
  const [module, setModule] = useState<ModuleId>("agent");
  const [project, setProject] = useState(loadProject);
  const [runs, setRuns] = useState(loadRuns);
  const [selected, setSelected] = useState<string | null>(null);
  const [goal, setGoal] = useState("");
  const [context, setContext] = useState("");
  const [showContext, setShowContext] = useState(false);
  const [settings, setSettings] = useState<Settings>(() => {
    const storedKey = readSaved<unknown>("pramanix.key.v2", "");
    const storedModel = readSaved<unknown>("pramanix.model.v2", "");
    const key = typeof storedKey === "string" ? storedKey : "";
    return {
      key,
      model:
        storedModel === "llama-3.1-8b-instant"
          ? storedModel
          : "llama-3.3-70b-versatile",
      remember: !!key,
    };
  });
  const [draftSettings, setDraftSettings] = useState<Settings>(settings);
  const [showSettings, setShowSettings] = useState(false);
  const [mobile, setMobile] = useState(false);
  const [notice, setNotice] = useState("");
  const [storageError, setStorageError] = useState(false);
  const [health, setHealth] = useState<
    "checking" | "configured" | "unconfigured" | "unavailable"
  >("checking");
  const [testing, setTesting] = useState(false);
  const [connection, setConnection] = useState("");
  const [repoResult, setRepoResult] = useState("");
  const [repoLoading, setRepoLoading] = useState(false);
  const [editing, setEditing] = useState<string | null>(null);
  const [taskInput, setTaskInput] = useState("");
  const abort = useRef<AbortController | null>(null);
  const runningRef = useRef(false);
  const fileInput = useRef<HTMLInputElement>(null);
  const end = useRef<HTMLDivElement>(null);
  const activeRun = runs.find((r) => r.id === selected);
  const busy = runs.some((r) => r.status === "running");
  const current = MODULES.find((m) => m.id === module)!;
  const editor = project.files.find((f) => f.id === editing);
  const done = project.tasks.filter((t) => t.status === "done").length;
  useEffect(() => {
    setStorageError(!save("pramanix.workspace.v2", project));
  }, [project]);
  useEffect(() => {
    if (!save("pramanix.runs.v2", runs.slice(0, 30))) setStorageError(true);
  }, [runs]);
  useEffect(() => {
    fetch("/api/health", { signal: AbortSignal.timeout(8000) })
      .then((r) => (r.ok ? r.json() : Promise.reject()))
      .then((d) =>
        setHealth(
          d.status === "ok"
            ? d.groqEnabled
              ? "configured"
              : "unconfigured"
            : "unavailable",
        ),
      )
      .catch(() => setHealth("unavailable"));
    return () => abort.current?.abort();
  }, []);
  useEffect(() => {
    if (activeRun?.status === "running")
      end.current?.scrollIntoView({ block: "nearest", behavior: "smooth" });
  }, [activeRun?.steps.length, activeRun?.messages.length]);
  useEffect(() => {
    if (!notice) return;
    const t = setTimeout(() => setNotice(""), 4500);
    return () => clearTimeout(t);
  }, [notice]);
  useEffect(() => {
    if (!showSettings && !editing) return;
    const previous = document.activeElement as HTMLElement | null;
    const dialog = document.querySelector<HTMLElement>('[role="dialog"]');
    const focusable = () =>
      Array.from(
        dialog?.querySelectorAll<HTMLElement>(
          'button:not(:disabled), a[href], input, select, textarea, [tabindex="0"]',
        ) || [],
      );
    const elements = focusable();
    if (!dialog?.contains(document.activeElement)) elements[0]?.focus();
    const keydown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        setShowSettings(false);
        setEditing(null);
      }
      if (event.key === "Tab") {
        const fields = focusable();
        const first = fields[0];
        const last = fields.at(-1);
        if (event.shiftKey && document.activeElement === first) {
          event.preventDefault();
          last?.focus();
        } else if (!event.shiftKey && document.activeElement === last) {
          event.preventDefault();
          first?.focus();
        }
      }
    };
    document.addEventListener("keydown", keydown);
    return () => {
      document.removeEventListener("keydown", keydown);
      previous?.focus();
    };
  }, [showSettings, editing]);
  useEffect(() => {
    if (showSettings) {
      setDraftSettings(settings);
      setConnection("");
    }
  }, [showSettings]);
  const navigate = (id: ModuleId) => {
    setModule(id);
    setSelected(null);
    setGoal("");
    setMobile(false);
  };
  const updateProject = (patch: Partial<Project>) =>
    setProject((p) => ({ ...p, ...patch }));
  const updateRun = (run: Run) =>
    setRuns((rs) => rs.map((r) => (r.id === run.id ? run : r)));
  async function submit(e?: FormEvent) {
    e?.preventDefault();
    if (!goal.trim() || runningRef.current) return;
    if (goal.length + context.length > 24000) {
      setNotice("Keep the goal and context under 24,000 characters.");
      return;
    }
    runningRef.current = true;
    const content = `${goal.trim()}${context.trim() ? `\n\nUSER-SUPPLIED CONTEXT:\n${context.trim()}` : ""}`;
    const continuing =
      activeRun?.module === module && activeRun.status === "done"
        ? activeRun.messages.slice(-6)
        : [];
    const run: Run = {
      id: uid(),
      module,
      goal: goal.trim(),
      createdAt: Date.now(),
      status: "running",
      steps: [],
      messages: [...continuing, { role: "user", content }],
      artifacts: [],
    };
    setRuns((rs) => [run, ...rs].slice(0, 30));
    setSelected(run.id);
    setGoal("");
    abort.current = new AbortController();
    try {
      await runAgent(run, project, settings, abort.current.signal, updateRun);
    } finally {
      runningRef.current = false;
    }
  }
  async function connectRepo() {
    setRepoLoading(true);
    setRepoResult("");
    try {
      const repo = normalizeRepo(project.repo);
      const data = JSON.parse(await githubRead(repo, "__overview__"));
      updateProject({ repo });
      setRepoResult(
        `${data.name}\n${data.description || "No description"}\n${data.language || "Multiple languages"} · ${data.stars} stars · ${data.forks} forks · ${data.issues} open issues\nDefault branch: ${data.branch}`,
      );
    } catch (e) {
      setRepoResult(
        e instanceof Error ? e.message : "Repository lookup failed.",
      );
    } finally {
      setRepoLoading(false);
    }
  }
  async function upload(file?: File) {
    if (!file) return;
    const pdf = /\.pdf$/i.test(file.name);
    if (
      !pdf &&
      !/\.(txt|md|csv|json|py|ts|tsx|js|kt|java|html|css|xml|toml|yaml|yml)$/i.test(
        file.name,
      )
    ) {
      setNotice("Choose a PDF, text document, or source-code file.");
      return;
    }
    if (file.size > (pdf ? 10 * 1024 * 1024 : 150000)) {
      setNotice(
        pdf
          ? "Choose a PDF smaller than 10 MB."
          : "Choose a text file smaller than 150 KB.",
      );
      return;
    }
    try {
      if (pdf) setNotice("Extracting PDF text…");
      const content = pdf
        ? await (await import("./agent/documents")).extractPdf(file)
        : await file.text();
      if (content.includes("\0"))
        throw new Error(
          "This looks like a binary file. Choose a text document.",
        );
      const f = {
        id: uid(),
        name: pdf ? `${file.name}.txt` : file.name,
        content,
        createdAt: Date.now(),
      };
      setProject((p) => ({ ...p, files: [...p.files, f] }));
      setNotice(`${file.name} added to project context.`);
    } catch (e) {
      setNotice(e instanceof Error ? e.message : "Unable to read file.");
    }
    if (fileInput.current) fileInput.current.value = "";
  }
  function addArtifact(f: FileArtifact) {
    setProject((p) => ({
      ...p,
      files: [...p.files.filter((existing) => existing.id !== f.id), f],
    }));
    setNotice(`${f.name} saved to workspace.`);
  }
  const configured = Boolean(settings.key) || health === "configured";
  return (
    <div className="app-shell">
      {mobile && (
        <button
          className="nav-scrim"
          aria-label="Close navigation"
          onClick={() => setMobile(false)}
        />
      )}
      <aside
        inert={showSettings || !!editing}
        className={`sidebar ${mobile ? "is-open" : ""}`}
      >
        <a
          className="brand"
          href="#"
          onClick={(e) => {
            e.preventDefault();
            navigate("agent");
          }}
        >
          <span className="brand-mark">
            <Icons.Aperture size={25} />
          </span>
          <span>
            pramanix<span className="brand-dot">.</span>
            <small>YOUR ENGINEERING CO-PILOT</small>
          </span>
        </a>
        <button className="new-run" onClick={() => navigate("agent")}>
          <Icons.Plus size={17} /> New agent run <kbd>↗</kbd>
        </button>
        <div className="nav-label">WORKSPACE</div>
        <nav aria-label="Modules">
          {MODULES.map((m) => (
            <button
              key={m.id}
              className={`nav-item ${module === m.id ? "active" : ""}`}
              aria-current={module === m.id ? "page" : undefined}
              onClick={() => navigate(m.id)}
            >
              <Icon name={m.icon} />
              <span>{m.name}</span>
              {m.id === "agent" && <span className="nav-badge">AI</span>}
            </button>
          ))}
        </nav>
        <div className="recent">
          <div className="nav-label">
            RECENT RUNS <span>{runs.length}</span>
          </div>
          {runs.slice(0, 4).map((r) => (
            <button
              key={r.id}
              title={r.goal}
              onClick={() => {
                setSelected(r.id);
                setModule(r.module);
                setMobile(false);
              }}
            >
              <span className={`status-dot ${r.status}`} />
              <span>{r.goal}</span>
            </button>
          ))}
          {!runs.length && <p>Your work will appear here.</p>}
        </div>
        <button className="profile" onClick={() => setShowSettings(true)}>
          <span className="avatar">ME</span>
          <span>
            Personal workspace
            <small>
              {configured ? "AI key configured" : "Connect your AI provider"}
            </small>
          </span>
          <Icons.Settings2 size={17} />
        </button>
      </aside>
      <div className="main-shell" inert={showSettings || !!editing}>
        <header className="topbar">
          <div className="breadcrumbs">
            <button
              className="icon-button mobile-menu"
              aria-label="Open navigation"
              onClick={() => setMobile(true)}
            >
              <Icons.Menu />
            </button>
            <span>Workspace</span>
            <Icons.ChevronRight size={14} />
            <strong>{current.name}</strong>
          </div>
          <div className="top-actions">
            <span className={`connection ${configured ? "online" : ""}`}>
              <span />
              {configured ? "Key configured" : "AI not connected"}
            </span>
            <button
              className="button small"
              onClick={() => setShowSettings(true)}
            >
              <Icons.SlidersHorizontal size={15} /> Settings
            </button>
          </div>
        </header>
        {storageError && (
          <div className="warning" role="alert">
            Browser storage is full or unavailable. Export your workspace to
            preserve changes.
          </div>
        )}
        <main id="main-content">
          {module === "workspace" ? (
            <div className="workspace-page page-wrap">
              <div className="page-heading">
                <div>
                  <div className="eyebrow">YOUR PROJECT, IN ONE PLACE</div>
                  <h1>Make room for great work.</h1>
                  <p>
                    Keep your source material, decisions, and next steps
                    together.
                  </p>
                </div>
                <button
                  className="button"
                  onClick={() =>
                    download(
                      "pramanix-workspace.json",
                      JSON.stringify(project, null, 2),
                      "application/json",
                    )
                  }
                >
                  <Icons.Download size={16} /> Export project
                </button>
              </div>
              <div className="workspace-grid">
                <section className="panel">
                  <div className="panel-title">
                    <Icons.FolderOpen size={19} />
                    <h2>Project details</h2>
                  </div>
                  <label>
                    Project name
                    <input
                      value={project.name}
                      maxLength={150}
                      onChange={(e) => updateProject({ name: e.target.value })}
                    />
                  </label>
                  <label>
                    What are you building?
                    <textarea
                      rows={3}
                      value={project.description}
                      maxLength={6000}
                      onChange={(e) =>
                        updateProject({ description: e.target.value })
                      }
                      placeholder="The problem, users, and constraints…"
                    />
                  </label>
                  <label>
                    Engineering notes
                    <textarea
                      rows={5}
                      value={project.notes}
                      maxLength={12000}
                      onChange={(e) => updateProject({ notes: e.target.value })}
                      placeholder="Architecture decisions, requirements, useful context…"
                    />
                  </label>
                  <p className="muted tiny">
                    Saved in this browser. Export a backup before clearing site
                    data.
                  </p>
                </section>
                <section className="panel">
                  <div className="panel-title">
                    <Icons.ListTodo size={19} />
                    <h2>Next steps</h2>
                    <span className="pill">
                      {done}/{project.tasks.length}
                    </span>
                  </div>
                  <div className="progress">
                    <span
                      style={{
                        width: `${project.tasks.length ? (done / project.tasks.length) * 100 : 0}%`,
                      }}
                    />
                  </div>
                  <form
                    className="task-form"
                    onSubmit={(e) => {
                      e.preventDefault();
                      if (!taskInput.trim()) return;
                      setProject((p) => ({
                        ...p,
                        tasks: [
                          ...p.tasks,
                          {
                            id: uid(),
                            title: taskInput.trim(),
                            status: "todo",
                          },
                        ],
                      }));
                      setTaskInput("");
                    }}
                  >
                    <input
                      aria-label="New task"
                      value={taskInput}
                      maxLength={300}
                      onChange={(e) => setTaskInput(e.target.value)}
                      placeholder="Add a concrete next step…"
                    />
                    <button
                      className="icon-button"
                      aria-label="Add task"
                      disabled={!taskInput.trim()}
                    >
                      <Icons.Plus size={18} />
                    </button>
                  </form>
                  {project.tasks.map((t) => (
                    <div className="task" key={t.id}>
                      <span className={t.status === "done" ? "strike" : ""}>
                        {t.title}
                      </span>
                      <select
                        aria-label={`Status for ${t.title}`}
                        value={t.status}
                        onChange={(e) =>
                          setProject((p) => ({
                            ...p,
                            tasks: p.tasks.map((x) =>
                              x.id === t.id
                                ? {
                                    ...x,
                                    status: e.target.value as typeof t.status,
                                  }
                                : x,
                            ),
                          }))
                        }
                      >
                        <option value="todo">To do</option>
                        <option value="doing">In progress</option>
                        <option value="done">Done</option>
                      </select>
                      <button
                        className="icon-button"
                        aria-label={`Delete ${t.title}`}
                        onClick={() =>
                          setProject((p) => ({
                            ...p,
                            tasks: p.tasks.filter((x) => x.id !== t.id),
                          }))
                        }
                      >
                        <Icons.X size={14} />
                      </button>
                    </div>
                  ))}
                  {!project.tasks.length && (
                    <div className="empty-small">
                      A clear next step is a great start.
                    </div>
                  )}
                </section>
              </div>
              <section className="panel files-panel">
                <div className="panel-title">
                  <Icons.Files size={19} />
                  <h2>Files & documents</h2>
                  <button
                    className="button small"
                    onClick={() => {
                      const f = {
                        id: uid(),
                        name: "untitled.md",
                        content: "",
                        createdAt: Date.now(),
                      };
                      addArtifact(f);
                      setEditing(f.id);
                    }}
                  >
                    <Icons.Plus size={14} /> New file
                  </button>
                  <button
                    className="button small"
                    onClick={() => fileInput.current?.click()}
                  >
                    <Icons.Upload size={14} /> Upload document
                  </button>
                </div>
                <div className="file-grid">
                  {project.files.map((f) => (
                    <button
                      className="file-card"
                      key={f.id}
                      onClick={() => setEditing(f.id)}
                    >
                      <Icons.FileText size={24} />
                      <strong>{f.name}</strong>
                      <span>
                        {f.content.length.toLocaleString()} characters
                      </span>
                    </button>
                  ))}
                </div>
                {!project.files.length && (
                  <div className="empty-small">
                    Upload source files or save an agent artifact. The agent can
                    read them on your next run.
                  </div>
                )}
              </section>
            </div>
          ) : (
            <div className="studio-layout">
              <div className="studio-main">
                {!activeRun ? (
                  <div className="welcome page-wrap">
                    <div className="eyebrow">
                      <span className="mini-spark">✳</span>{" "}
                      {module === "agent"
                        ? "A LITTLE CURIOSITY. A LOT OF POSSIBILITY."
                        : current.subtitle.toUpperCase()}
                    </div>
                    <h1>
                      {module === "agent" ? (
                        <>
                          Big ideas.
                          <br />
                          <span>Thoughtful execution.</span>
                        </>
                      ) : (
                        current.name
                      )}
                      <span className="heading-dot" aria-hidden="true">
                        ✳
                      </span>
                    </h1>
                    <p className="intro">
                      {module === "agent"
                        ? "Meet your engineering partner. Turn an open question into a clear plan, grounded insights, and something you can build on."
                        : `${current.subtitle}. Bring your question and source material. Pramanix investigates, creates, and helps you move forward.`}
                    </p>
                    <div className="capability-row">
                      <span>
                        <Icons.Route size={14} /> Plans with intent
                      </span>
                      <span>
                        <Icons.ScanSearch size={14} /> Reads real context
                      </span>
                      <span>
                        <Icons.FileCheck2 size={14} /> Delivers useful artifacts
                      </span>
                    </div>
                    {module === "github" && (
                      <section className="repo-connect">
                        <label>
                          PUBLIC GITHUB REPOSITORY
                          <div className="inline-form">
                            <Icons.GitBranch size={18} />
                            <input
                              aria-label="GitHub repository"
                              value={project.repo}
                              onChange={(e) =>
                                updateProject({ repo: e.target.value })
                              }
                              placeholder="owner/repository"
                            />
                            <button
                              className="button small"
                              onClick={connectRepo}
                              disabled={repoLoading}
                            >
                              {repoLoading ? "Connecting…" : "Inspect"}
                            </button>
                          </div>
                        </label>
                        {repoResult && (
                          <pre className="repo-result" role="status">
                            {repoResult}
                          </pre>
                        )}
                      </section>
                    )}
                    <div className="suggestion-grid">
                      {(suggestions[module] || []).map((s, i) => (
                        <button key={s} onClick={() => setGoal(s)}>
                          <span className={`suggestion-icon tone-${i}`}>
                            <Icon
                              name={["Compass", "Layers3", "Lightbulb"][i]}
                              size={19}
                            />
                          </span>
                          <strong>{s}</strong>
                          <Icons.ArrowUpRight size={16} />
                        </button>
                      ))}
                    </div>
                    <div className="section-caption">
                      <span>BUILT FOR YOUR ENTIRE JOURNEY</span>
                      <span>
                        Explore the studio <Icons.ArrowDown size={12} />
                      </span>
                    </div>
                    <div className="module-grid">
                      {MODULES.filter(
                        (m) => !["agent", "workspace", "chat"].includes(m.id),
                      ).map((m) => (
                        <button key={m.id} onClick={() => navigate(m.id)}>
                          <Icon name={m.icon} size={20} />
                          <strong>{m.name}</strong>
                          <span>{m.subtitle}</span>
                          <Icons.ArrowUpRight size={14} />
                        </button>
                      ))}
                    </div>
                  </div>
                ) : (
                  <div className="run-page page-wrap">
                    <div className="run-heading">
                      <div>
                        <div className="eyebrow">
                          {current.name} /{" "}
                          {new Date(activeRun.createdAt).toLocaleDateString()}
                        </div>
                        <h1>{activeRun.goal}</h1>
                      </div>
                      <button
                        className="icon-button"
                        aria-label="Download run"
                        onClick={() =>
                          download(
                            "pramanix-run.md",
                            activeRun.messages
                              .map((m) => `## ${m.role}\n\n${m.content}`)
                              .join("\n\n"),
                          )
                        }
                      >
                        <Icons.Download size={18} />
                      </button>
                    </div>
                    <div className="run-status">
                      <span className={`status-dot ${activeRun.status}`} />
                      <span>
                        {
                          {
                            running: "Agent is working",
                            done: "Run completed",
                            error: "Run needs attention",
                            cancelled: "Run stopped",
                          }[activeRun.status]
                        }
                      </span>
                      <span>{activeRun.steps.length} actions</span>
                    </div>
                    {activeRun.messages.map((m, i) => (
                      <article key={i} className={`message ${m.role}`}>
                        <div className="message-avatar">
                          {m.role === "assistant" ? (
                            <Icons.Aperture size={18} />
                          ) : (
                            "Y"
                          )}
                        </div>
                        <div>
                          <div className="message-label">
                            {m.role === "assistant" ? "Pramanix" : "You"}
                          </div>
                          <Markdown>{m.content}</Markdown>
                        </div>
                      </article>
                    ))}
                    {activeRun.steps.length > 0 && (
                      <details className="activity" open>
                        <summary>
                          <Icons.Workflow size={16} /> Agent activity{" "}
                          <span>{activeRun.steps.length} steps</span>
                        </summary>
                        {activeRun.steps.map((s, i) => (
                          <div className="activity-step" key={s.id}>
                            <span className={`step-icon ${s.status}`}>
                              {s.status === "running" ? (
                                <Icons.LoaderCircle
                                  className="spin"
                                  size={14}
                                />
                              ) : s.status === "error" ? (
                                <Icons.X size={14} />
                              ) : (
                                <Icons.Check size={14} />
                              )}
                            </span>
                            <div>
                              <strong>{s.tool.replace(/_/g, " ")}</strong>
                              <p>{s.detail || "Working…"}</p>
                            </div>
                            <span className="step-number">
                              {String(i + 1).padStart(2, "0")}
                            </span>
                          </div>
                        ))}
                      </details>
                    )}
                    {activeRun.status === "running" && (
                      <div className="working">
                        <Icons.LoaderCircle size={16} className="spin" />{" "}
                        {activeRun.steps.length
                          ? "Reviewing evidence and deciding the next action…"
                          : "Building a plan for your goal…"}
                      </div>
                    )}
                    {activeRun.error && (
                      <div className="error-box" role="alert">
                        <Icons.CircleAlert size={19} />
                        <div>
                          <strong>
                            {activeRun.status === "cancelled"
                              ? "Run stopped"
                              : "Unable to finish this run"}
                          </strong>
                          <p>{activeRun.error}</p>
                          <button
                            className="button small"
                            disabled={busy}
                            onClick={() => setGoal(activeRun.goal)}
                          >
                            Use goal again
                          </button>
                        </div>
                      </div>
                    )}
                    {activeRun.artifacts.length > 0 && (
                      <section className="artifacts">
                        <h2>
                          Ready for your review{" "}
                          <span>{activeRun.artifacts.length} drafts</span>
                        </h2>
                        {activeRun.artifacts.map((f) => (
                          <div className="artifact" key={f.id}>
                            <div className="artifact-top">
                              <Icons.FileCode2 size={20} />
                              <strong>{f.name}</strong>
                              <button
                                className="button small"
                                onClick={() => addArtifact(f)}
                              >
                                <Icons.FolderPlus size={14} /> Save to workspace
                              </button>
                              <button
                                className="icon-button"
                                aria-label={`Download ${f.name}`}
                                onClick={() => download(f.name, f.content)}
                              >
                                <Icons.Download size={16} />
                              </button>
                            </div>
                            <details>
                              <summary>Preview artifact</summary>
                              <Markdown>{f.content}</Markdown>
                            </details>
                          </div>
                        ))}
                      </section>
                    )}
                    <div ref={end} />
                  </div>
                )}
                <div className="composer-wrap">
                  <form className="composer" onSubmit={submit}>
                    <label className="sr-only" htmlFor="goal">
                      Your goal
                    </label>
                    <textarea
                      id="goal"
                      value={goal}
                      maxLength={24000}
                      onChange={(e) => setGoal(e.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === "Enter" && (e.metaKey || e.ctrlKey)) {
                          e.preventDefault();
                          void submit();
                        }
                      }}
                      placeholder={
                        activeRun?.status === "done"
                          ? "Ask a follow-up. Your conversation stays in context…"
                          : "What would you like to explore or build today?"
                      }
                      rows={2}
                    />
                    {showContext && (
                      <label className="context-input">
                        Additional context
                        <textarea
                          aria-label="Additional context"
                          value={context}
                          maxLength={22000}
                          onChange={(e) => setContext(e.target.value)}
                          rows={4}
                          placeholder="Paste code, a resume, document text, research sources, or your viva answer…"
                        />
                      </label>
                    )}
                    <div className="composer-bottom">
                      <div>
                        <button
                          type="button"
                          className={`icon-button ${showContext ? "selected" : ""}`}
                          aria-label="Add context"
                          aria-expanded={showContext}
                          onClick={() => setShowContext(!showContext)}
                        >
                          <Icons.Paperclip size={18} />
                        </button>
                        <button
                          type="button"
                          className="model-picker"
                          onClick={() => setShowSettings(true)}
                        >
                          <Icons.Sparkles size={13} />
                          {settings.model.includes("70b")
                            ? "Llama 3.3 · 70B"
                            : "Llama 3.1 · 8B"}
                          <Icons.ChevronDown size={12} />
                        </button>
                        {project.files.length > 0 && (
                          <span className="context-count">
                            {project.files.length} files in context
                          </span>
                        )}
                      </div>
                      {busy ? (
                        <button
                          type="button"
                          className="button stop"
                          onClick={() => abort.current?.abort()}
                        >
                          <Icons.Square size={13} /> Stop run
                        </button>
                      ) : (
                        <button
                          className="send-button"
                          disabled={!goal.trim()}
                          aria-label="Run agent"
                        >
                          <span>Run agent</span>
                          <Icons.ArrowUp size={17} />
                        </button>
                      )}
                    </div>
                  </form>
                  <div className="composer-footnote">
                    <Icons.ShieldCheck size={12} /> You stay in control.
                    Artifacts are drafts; code is never executed.
                    <span>⌘ / Ctrl + Enter to run</span>
                  </div>
                </div>
              </div>
              <aside className="context-panel">
                <div className="context-title">
                  <Icons.PanelRight size={16} /> Project context
                </div>
                <div className="project-icon">
                  <Icons.Box size={25} />
                </div>
                <h3>{project.name}</h3>
                <p>
                  {project.description ||
                    "Give your agent a little context. Better inputs lead to more useful work."}
                </p>
                <button
                  className="text-button"
                  onClick={() => navigate("workspace")}
                >
                  Edit project <Icons.ArrowUpRight size={14} />
                </button>
                <div className="context-divider" />
                <div className="context-label">CONNECTED REPOSITORY</div>
                <div className="repo-pill">
                  <Icons.GitBranch size={14} />
                  <span>{project.repo || "No repository selected"}</span>
                </div>
                <div className="context-label">
                  WORKSPACE FILES <span>{project.files.length}</span>
                </div>
                {project.files.slice(0, 5).map((f) => (
                  <button
                    className="context-file"
                    key={f.id}
                    onClick={() => setEditing(f.id)}
                  >
                    <Icons.FileText size={15} />
                    {f.name}
                  </button>
                ))}
                <button
                  className="upload-context"
                  onClick={() => fileInput.current?.click()}
                >
                  <Icons.Plus size={15} /> Add source material
                </button>
                <div className="agent-note">
                  <Icons.Lightbulb size={18} />
                  <strong>Give your ideas a head start.</strong>
                  <p>
                    Add project notes or a source file. Your agent reads the
                    relevant context as it works.
                  </p>
                </div>
                <div className="local-note">
                  <Icons.LockKeyhole size={13} /> Workspace saved on this device
                </div>
              </aside>
            </div>
          )}
        </main>
      </div>
      <input
        ref={fileInput}
        type="file"
        className="sr-only"
        aria-label="Upload workspace text file"
        accept=".pdf,.txt,.md,.csv,.json,.py,.ts,.tsx,.js,.kt,.java,.html,.css,.xml,.toml,.yaml,.yml"
        onChange={(e) => void upload(e.target.files?.[0])}
      />
      {notice && (
        <div className="toast" role="status">
          <Icons.Info size={17} />
          {notice}
          <button
            className="icon-button"
            aria-label="Dismiss notification"
            onClick={() => setNotice("")}
          >
            <Icons.X size={15} />
          </button>
        </div>
      )}
      {showSettings && (
        <div
          className="modal-backdrop"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowSettings(false);
          }}
        >
          <section
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="settings-title"
            onKeyDown={(e) => {
              if (e.key === "Escape") setShowSettings(false);
            }}
          >
            <div className="modal-heading">
              <span className="modal-icon">
                <Icons.SlidersHorizontal />
              </span>
              <button
                className="icon-button"
                aria-label="Close settings"
                onClick={() => setShowSettings(false)}
              >
                <Icons.X />
              </button>
            </div>
            <h2 id="settings-title">A little setup. A lot of potential.</h2>
            <p>
              Connect Groq to power your engineering agent. A server key can
              also be configured by your deployment administrator.
            </p>
            <label>
              Groq API key
              <input
                autoFocus
                type="password"
                autoComplete="off"
                value={draftSettings.key}
                onChange={(e) => {
                  setDraftSettings((s) => ({ ...s, key: e.target.value }));
                  setConnection("");
                }}
                placeholder="gsk_…"
              />
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={draftSettings.remember}
                onChange={(e) =>
                  setDraftSettings((s) => ({
                    ...s,
                    remember: e.target.checked,
                  }))
                }
              />{" "}
              Remember key on this device
            </label>
            <p className="tiny muted">
              Keys stay in memory by default. Remembered keys are stored in this
              browser and accessible to anyone using this browser profile.
              Requests with your key go directly to Groq.
            </p>
            <label>
              Deployment access token
              <input
                type="password"
                autoComplete="off"
                maxLength={256}
                value={draftSettings.accessToken || ""}
                onChange={(e) => {
                  setDraftSettings((s) => ({
                    ...s,
                    accessToken: e.target.value,
                  }));
                  setConnection("");
                }}
                placeholder="Only when using an administrator's shared AI key"
              />
            </label>
            <p className="tiny muted">
              Kept in memory only; re-enter after reload. Sent only to this
              deployment when no personal Groq key is supplied.
            </p>
            <label>
              Model
              <select
                value={draftSettings.model}
                onChange={(e) =>
                  setDraftSettings((s) => ({ ...s, model: e.target.value }))
                }
              >
                <option value="llama-3.3-70b-versatile">
                  Llama 3.3 70B · thoughtful, detailed
                </option>
                <option value="llama-3.1-8b-instant">
                  Llama 3.1 8B · faster responses
                </option>
              </select>
            </label>
            <button
              className="button full"
              disabled={testing}
              onClick={async () => {
                setTesting(true);
                setConnection("");
                try {
                  await complete(
                    [{ role: "user", content: "Reply with OK." }],
                    draftSettings,
                  );
                  setConnection(
                    "Connection verified with a real model response.",
                  );
                } catch (e) {
                  setConnection(
                    e instanceof Error ? e.message : "Connection failed.",
                  );
                } finally {
                  setTesting(false);
                }
              }}
            >
              {testing ? (
                <Icons.LoaderCircle size={16} className="spin" />
              ) : (
                <Icons.Zap size={16} />
              )}{" "}
              Test connection
            </button>
            {connection && (
              <div className="connection-result" role="status">
                {connection}
              </div>
            )}
            <div className="modal-footer">
              <a
                href="https://console.groq.com/keys"
                target="_blank"
                rel="noreferrer"
              >
                Get a Groq key <Icons.ExternalLink size={13} />
              </a>
              <button
                className="button primary"
                onClick={() => {
                  const ok =
                    save(
                      "pramanix.key.v2",
                      draftSettings.remember ? draftSettings.key.trim() : "",
                    ) && save("pramanix.model.v2", draftSettings.model);
                  setSettings({
                    ...draftSettings,
                    key: draftSettings.key.trim(),
                  });
                  setShowSettings(false);
                  setNotice(
                    ok
                      ? "Settings saved. Use Test connection to verify provider access."
                      : "Settings active in memory; browser storage is unavailable.",
                  );
                }}
              >
                Save settings <Icons.ArrowRight size={15} />
              </button>
            </div>
          </section>
        </div>
      )}
      {editor && (
        <div className="modal-backdrop">
          <section
            className="modal editor-modal"
            role="dialog"
            aria-modal="true"
            aria-label="File editor"
          >
            <div className="modal-heading">
              <Icons.FileText />
              <input
                aria-label="File name"
                value={editor.name}
                maxLength={100}
                onChange={(e) =>
                  setProject((p) => ({
                    ...p,
                    files: p.files.map((f) =>
                      f.id === editor.id ? { ...f, name: e.target.value } : f,
                    ),
                  }))
                }
              />
              <button
                className="icon-button"
                aria-label="Close file editor"
                onClick={() => setEditing(null)}
              >
                <Icons.X />
              </button>
            </div>
            <textarea
              className="code-editor"
              aria-label="File content"
              value={editor.content}
              maxLength={150000}
              onChange={(e) =>
                setProject((p) => ({
                  ...p,
                  files: p.files.map((f) =>
                    f.id === editor.id ? { ...f, content: e.target.value } : f,
                  ),
                }))
              }
            />
            <div className="modal-footer">
              <button
                className="button danger"
                onClick={() => {
                  setProject((p) => ({
                    ...p,
                    files: p.files.filter((f) => f.id !== editor.id),
                  }));
                  setEditing(null);
                }}
              >
                Delete file
              </button>
              <span className="muted tiny">Changes saved locally</span>
              <button
                className="button primary"
                onClick={() => download(editor.name, editor.content)}
              >
                Download <Icons.Download size={15} />
              </button>
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
