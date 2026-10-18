import React, { useState, useEffect } from "react";
import { ModuleId, WorkspaceProject, ChatMessage, VivaQuestion } from "./types";
import {
  sendGroqChat,
  getStoredGroqApiKey,
  setStoredGroqApiKey,
  getStoredGroqModel,
  setStoredGroqModel,
  getDownloadZipUrl
} from "./services/api";

const INITIAL_PROJECTS: WorkspaceProject[] = [
  {
    id: "proj-pramanix-core",
    name: "Pramanix System Architecture",
    domain: "Distributed Python & AI Systems",
    description: "Core microservice and repository architecture for Pramanix platform.",
    connectedRepo: "manthankro/pramanix-ai-",
    tasks: [
      {
        id: "t-1",
        title: "Analyze manthankro/pramanix-ai- dependencies & pyproject.toml",
        status: "done",
        priority: "high",
        milestone: "M1: Architecture & SRS",
        progress: 100,
        startDate: "2026-09-01",
        dueDate: "2026-09-14",
      },
      {
        id: "t-2",
        title: "Dockerize service with multi-stage build container",
        status: "in_progress",
        priority: "high",
        milestone: "M2: Core Subsystems",
        progress: 65,
        startDate: "2026-09-15",
        dueDate: "2026-10-05",
      },
      {
        id: "t-3",
        title: "Write integration tests and Big-O benchmark validation",
        status: "todo",
        priority: "medium",
        milestone: "M3: Integration & Tests",
        progress: 25,
        startDate: "2026-10-06",
        dueDate: "2026-10-20",
      },
      {
        id: "t-4",
        title: "Prepare oral viva defense & external examiner rubrics",
        status: "todo",
        priority: "high",
        milestone: "M4: Viva & Final Defense",
        progress: 0,
        startDate: "2026-10-21",
        dueDate: "2026-11-05",
      },
    ],
    files: [
      {
        name: "main.py",
        content: `"""
Pramanix Core Entry Point
Connected to https://github.com/manthankro/pramanix-ai-
Powered by Groq LPUs (~180ms latency)
"""
import sys
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("pramanix.core")

def main():
    logger.info("[Pramanix Engine] Initializing engineering workspace...")
    print("Pramanix AI Engine Running successfully.")

if __name__ == "__main__":
    main()
`,
        language: "python",
      },
      {
        name: "Dockerfile",
        content: `FROM python:3.11-slim as builder
WORKDIR /app
COPY pyproject.toml .
RUN pip install --no-cache-dir .

FROM python:3.11-slim
WORKDIR /app
COPY . .
CMD ["python", "main.py"]
`,
        language: "dockerfile",
      },
      {
        name: "docs/SRS.md",
        content: `# Software Requirements Specification (SRS)
## 1. System Scope
Autonomous AI Engineering Mentor and viva defense preparation suite.
## 2. Low-Latency Inference
Powered by Groq LPUs with sub-200ms token streaming.
`,
        language: "markdown",
      },
    ],
    notes: `## Pramanix Architecture Notes\n- Connected repo: manthankro/pramanix-ai-\n- Inference: Groq LPUs\n- Dual-Platform: Web Studio & Native Android App`,
    createdAt: Date.now() - 86400000,
    updatedAt: Date.now(),
  },
];

export default function App() {
  const [currentModule, setCurrentModule] = useState<ModuleId>("github");
  const [projects, setProjects] = useState<WorkspaceProject[]>(() => {
    try {
      const saved = localStorage.getItem("pramanix_projects");
      return saved ? JSON.parse(saved) : INITIAL_PROJECTS;
    } catch {
      return INITIAL_PROJECTS;
    }
  });
  const [activeProjectId, setActiveProjectId] = useState<string>(() => projects[0]?.id || "proj-pramanix-core");
  const activeProject = projects.find((p) => p.id === activeProjectId) || projects[0];

  // Groq State
  const [groqKey, setGroqKey] = useState(getStoredGroqApiKey());
  const [groqModel, setGroqModel] = useState(getStoredGroqModel());
  const [showGroqModal, setShowGroqModal] = useState(false);
  const [tempKey, setTempKey] = useState(groqKey);
  const [testResult, setTestResult] = useState<string | null>(null);
  const [isTesting, setIsTesting] = useState(false);

  // Chat State
  const [chatMessages, setChatMessages] = useState<ChatMessage[]>([
    {
      id: "init-1",
      role: "assistant",
      content: "👋 Welcome to **Pramanix AI Agent**! Powered by high-speed Groq LPUs (~180ms inference). How can I assist your engineering project today?",
      timestamp: Date.now(),
      tags: ["Groq LPU", "System Ready"]
    }
  ]);
  const [chatInput, setChatInput] = useState("");
  const [isAnalyzing, setIsAnalyzing] = useState(false);

  // Viva Questions
  const [vivaQuestions, setVivaQuestions] = useState<VivaQuestion[]>([
    {
      question: "Why did you choose this architecture over a monolithic design, and what are its trade-offs?",
      idealAnswer: "A modular microservice architecture isolates failures and allows decoupled horizontal scaling at the cost of distributed latency.",
      score: undefined,
      feedback: undefined
    },
    {
      question: "What is the exact Big-O Time and Space complexity of your core processing queue?",
      idealAnswer: "Enqueue and dequeue operations are O(1) amortized using a ring buffer, with O(N) auxiliary space proportional to max inflight items.",
      score: undefined,
      feedback: undefined
    }
  ]);
  const [studentVivaAnswers, setStudentVivaAnswers] = useState<Record<number, string>>({});

  // Code Assistant
  const [codeSnippet, setCodeSnippet] = useState(`def process_items(items):\n    res = []\n    for i in range(len(items)):\n        for j in range(len(items)):\n            if items[i] == items[j] and i != j:\n                res.append(items[i])\n    return res`);
  const [codeAuditResult, setCodeAuditResult] = useState<string | null>(null);

  // Builder Wizard State
  const [builderTitle, setBuilderTitle] = useState("");
  const [builderDomain, setBuilderDomain] = useState("Distributed Systems & AI");
  const [builderDesc, setBuilderDesc] = useState("");

  // Save projects to localStorage
  useEffect(() => {
    try {
      localStorage.setItem("pramanix_projects", JSON.stringify(projects));
    } catch (e) {
      console.warn("Storage failed", e);
    }
  }, [projects]);

  const handleSaveGroqSettings = () => {
    setStoredGroqApiKey(tempKey);
    setStoredGroqModel(groqModel);
    setGroqKey(tempKey);
    setShowGroqModal(false);
  };

  const handleTestGroqKey = async () => {
    if (!tempKey.trim()) {
      setTestResult("⚠️ Please enter an API key first.");
      return;
    }
    setIsTesting(true);
    setTestResult(null);
    const start = Date.now();
    try {
      const res = await fetch("https://api.groq.com/openai/v1/chat/completions", {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${tempKey.trim()}`,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: "llama-3.1-8b-instant",
          messages: [{ role: "user", content: "ping" }],
          max_tokens: 5
        })
      });
      const latency = Date.now() - start;
      if (res.ok) {
        setTestResult(`✅ Connected to Groq LPUs! Latency: ${latency}ms`);
      } else {
        const err = await res.json().catch(() => ({}));
        setTestResult(`❌ Connection error: ${err.error?.message || res.statusText}`);
      }
    } catch (e: any) {
      setTestResult(`❌ Network error: ${e.message}`);
    } finally {
      setIsTesting(false);
    }
  };

  const handleSendChat = async () => {
    if (!chatInput.trim() || isAnalyzing) return;
    const userText = chatInput.trim();
    setChatInput("");
    const userMsg: ChatMessage = {
      id: "u-" + Date.now(),
      role: "user",
      content: userText,
      timestamp: Date.now()
    };
    setChatMessages(prev => [...prev, userMsg]);
    setIsAnalyzing(true);

    try {
      const sys = "You are Pramanix AI, a rigorous university engineering professor and capstone architect. Give mathematically sound, Big-O conscious, viva-ready guidance.";
      const reply = await sendGroqChat(sys, userText, groqModel);
      const assistantMsg: ChatMessage = {
        id: "a-" + Date.now(),
        role: "assistant",
        content: reply,
        timestamp: Date.now(),
        tags: groqKey ? ["Groq LPU", groqModel] : ["Pramanix Offline"]
      };
      setChatMessages(prev => [...prev, assistantMsg]);
    } catch (err: any) {
      setChatMessages(prev => [
        ...prev,
        {
          id: "err-" + Date.now(),
          role: "assistant",
          content: `⚠️ Error: ${err.message}. Please verify your Groq API key in the top bar.`,
          timestamp: Date.now()
        }
      ]);
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleAuditCode = async (task: "complexity" | "bugs" | "refactor") => {
    setIsAnalyzing(true);
    try {
      const sys = "You are a senior algorithmic auditor and Big-O specialist.";
      const prompt = `Code snippet:\n\`\`\`python\n${codeSnippet}\n\`\`\`\nAudit task: ${task}. Derive exact worst-case and average-case bounds or suggest clean refactoring.`;
      const reply = await sendGroqChat(sys, prompt, groqModel);
      setCodeAuditResult(reply);
    } catch (e: any) {
      setCodeAuditResult(`⚠️ Error: ${e.message}`);
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleSubmitVivaAnswer = async (index: number) => {
    const ans = studentVivaAnswers[index];
    if (!ans) return;
    setIsAnalyzing(true);
    const q = vivaQuestions[index];
    try {
      const sys = "You are a strict External University Examiner evaluating an engineering capstone oral defense.";
      const prompt = `Oral Question: "${q.question}"\nStudent Answer: "${ans}"\n\nScore the answer 1 to 10 (Format: SCORE: X/10). Provide 2-3 sentences of rubric critique highlighting technical depth, Big-O, and edge cases.`;
      const feedback = await sendGroqChat(sys, prompt, groqModel);
      const scoreMatch = feedback.match(/SCORE:\s*(\d+)/i);
      const score = scoreMatch ? parseInt(scoreMatch[1], 10) : 7;
      setVivaQuestions(prev => {
        const next = [...prev];
        next[index] = { ...q, studentAnswer: ans, score, feedback };
        return next;
      });
    } catch (e: any) {
      alert(`Viva scoring error: ${e.message}`);
    } finally {
      setIsAnalyzing(false);
    }
  };

  const modules: { id: ModuleId; label: string; icon: string; category: string }[] = [
    { id: "github", label: "GitHub Mentor", icon: "🐙", category: "Repo Intelligence" },
    { id: "builder", label: "Project Builder", icon: "🛠️", category: "Architecture & SRS" },
    { id: "workspace", label: "Project Workspace", icon: "📊", category: "Milestones & Code" },
    { id: "viva", label: "Oral Viva Simulator", icon: "🎓", category: "Examiner Rubric" },
    { id: "coding", label: "Coding Assistant", icon: "⚡", category: "Big-O & Bugs" },
    { id: "chat", label: "AI General Chat", icon: "💬", category: "Mentor Companion" },
  ];

  return (
    <div className="flex h-screen w-screen overflow-hidden bg-[#09090B] text-slate-100 font-sans">
      {/* Sidebar */}
      <aside className="w-64 border-r border-slate-800 bg-[#0E0E12] flex flex-col p-4 shrink-0">
        <div className="flex items-center gap-3 pb-4 border-b border-slate-800">
          <div className="w-9 h-9 rounded-lg bg-indigo-600 flex items-center justify-center font-black text-white text-base shadow-lg shadow-indigo-600/30">
            PX
          </div>
          <div>
            <h1 className="font-bold text-white text-base leading-tight">Pramanix</h1>
            <p className="text-xs text-cyan-400 font-medium">AI Engineering Mentor</p>
          </div>
        </div>

        {/* Connected Repo Pill */}
        <div className="mt-3 p-2.5 rounded-lg bg-slate-900/80 border border-slate-800 text-xs">
          <span className="text-slate-400 block text-[10px] uppercase font-bold tracking-wider">Connected Repo</span>
          <span className="text-cyan-300 font-mono text-[11px] font-semibold truncate block">
            {activeProject.connectedRepo || "manthankro/pramanix-ai-"}
          </span>
        </div>

        {/* Modules Navigation */}
        <nav className="mt-4 flex-1 space-y-1 overflow-y-auto pr-1">
          <div className="text-[10px] font-bold text-slate-500 uppercase tracking-wider px-2 py-1">Modules & Studio</div>
          {modules.map((m) => {
            const isSelected = currentModule === m.id;
            return (
              <button
                key={m.id}
                onClick={() => setCurrentModule(m.id)}
                className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-left text-xs transition-all ${
                  isSelected
                    ? "bg-indigo-600/20 text-white border border-indigo-500 font-bold shadow-sm"
                    : "text-slate-400 hover:bg-slate-900 hover:text-slate-200"
                }`}
              >
                <span className="text-sm">{m.icon}</span>
                <div className="flex-1 truncate">
                  <div className="truncate">{m.label}</div>
                  <div className="text-[10px] text-slate-500 font-normal">{m.category}</div>
                </div>
              </button>
            );
          })}
        </nav>

        {/* Platform tag */}
        <div className="pt-3 border-t border-slate-800 text-[11px] text-slate-500 flex items-center justify-between">
          <span>Dual Web & Android</span>
          <span className="px-1.5 py-0.5 rounded bg-emerald-950 text-emerald-400 font-mono text-[10px] font-bold">Groq LPU</span>
        </div>
      </aside>

      {/* Main Area */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Top Header */}
        <header className="h-14 border-b border-slate-800 bg-[#0E0E12] px-6 flex items-center justify-between shrink-0">
          <div className="flex items-center gap-3">
            <span className="font-bold text-slate-100 text-sm">
              {modules.find((m) => m.id === currentModule)?.label}
            </span>
            <span className="text-xs text-slate-500">•</span>
            <span className="text-xs text-cyan-400 font-medium">Project: {activeProject.name}</span>
          </div>

          <div className="flex items-center gap-3">
            {/* Groq LPU Status Pill */}
            <button
              onClick={() => {
                setTempKey(groqKey);
                setShowGroqModal(true);
              }}
              className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold transition-all ${
                groqKey
                  ? "bg-emerald-950/80 text-emerald-400 border border-emerald-600/50 hover:bg-emerald-900/60"
                  : "bg-amber-950/80 text-amber-400 border border-amber-600/50 hover:bg-amber-900/60"
              }`}
            >
              <span>⚡</span>
              <span>{groqKey ? "Groq Active" : "Set Groq Key"}</span>
            </button>

            {/* 1-Click ZIP Download */}
            <a
              href={getDownloadZipUrl(activeProject.connectedRepo)}
              target="_blank"
              rel="noreferrer"
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold border border-slate-700"
            >
              <span>📦</span>
              <span>Download ZIP</span>
            </a>
          </div>
        </header>

        {/* Content View */}
        <main className="flex-1 overflow-y-auto p-6 bg-[#09090B]">
          {/* Module 1: GitHub Mentor */}
          {currentModule === "github" && (
            <div className="max-w-4xl mx-auto space-y-6">
              <div className="p-5 rounded-xl bg-slate-900 border border-slate-800">
                <h2 className="text-base font-bold text-white mb-1">GitHub Repository Intelligence</h2>
                <p className="text-xs text-slate-400 mb-4">
                  Audit AST complexity, inspect Dockerfiles, and generate viva questions for any connected repository.
                </p>
                <div className="flex gap-2">
                  <input
                    type="text"
                    defaultValue="manthankro/pramanix-ai-"
                    className="flex-1 px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500 font-mono"
                  />
                  <button className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-xs font-bold text-white transition-all">
                    Connect Repo
                  </button>
                </div>
              </div>

              {/* Stats Grid */}
              <div className="grid grid-cols-4 gap-4">
                {[
                  { label: "Stars", val: "42", color: "text-amber-400" },
                  { label: "Forks", val: "11", color: "text-cyan-400" },
                  { label: "Open Issues", val: "2", color: "text-rose-400" },
                  { label: "Tech Stack", val: "Python + Kotlin", color: "text-emerald-400" },
                ].map((s, idx) => (
                  <div key={idx} className="p-4 rounded-xl bg-slate-900 border border-slate-800 text-center">
                    <div className={`text-xl font-bold ${s.color}`}>{s.val}</div>
                    <div className="text-[11px] text-slate-500 font-medium uppercase mt-0.5">{s.label}</div>
                  </div>
                ))}
              </div>

              {/* Architecture Blueprint Card */}
              <div className="p-5 rounded-xl bg-slate-900 border border-slate-800">
                <h3 className="text-sm font-bold text-cyan-400 mb-2">System Architecture Blueprint</h3>
                <ul className="text-xs text-slate-300 space-y-2 leading-relaxed">
                  <li>• <b>Low-Latency Inference:</b> Groq LPUs running <code>llama-3.3-70b-versatile</code> for sub-200ms token streaming.</li>
                  <li>• <b>Dual-Platform Target:</b> Web Platform (React 19 / TypeScript / Vite) and Native Android (Kotlin / Compose).</li>
                  <li>• <b>Oral Defense Engine:</b> Automated external examiner rubric scoring and exemplar answers.</li>
                </ul>
              </div>
            </div>
          )}

          {/* Module 2: Project Builder */}
          {currentModule === "builder" && (
            <div className="max-w-3xl mx-auto space-y-6">
              <div className="p-6 rounded-xl bg-slate-900 border border-slate-800 space-y-4">
                <h2 className="text-base font-bold text-white">Capstone Project Builder & SRS Generator</h2>
                <p className="text-xs text-slate-400">
                  Select your engineering domain and draft formal Software Requirements Specifications (SRS).
                </p>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Project Name</label>
                  <input
                    type="text"
                    value={builderTitle}
                    onChange={(e) => setBuilderTitle(e.target.value)}
                    placeholder="e.g. Distributed Consensus Engine"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Engineering Domain</label>
                  <select
                    value={builderDomain}
                    onChange={(e) => setBuilderDomain(e.target.value)}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                  >
                    <option>Distributed Systems & AI</option>
                    <option>IoT & Embedded Firmware</option>
                    <option>Cybersecurity & Cryptography</option>
                    <option>Computer Vision & Robotics</option>
                    <option>Cloud Infrastructure & DevOps</option>
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Problem Statement</label>
                  <textarea
                    rows={3}
                    value={builderDesc}
                    onChange={(e) => setBuilderDesc(e.target.value)}
                    placeholder="Describe the architectural challenge your capstone addresses..."
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                  />
                </div>

                <button
                  onClick={() => {
                    if (!builderTitle.trim()) return;
                    const newP: WorkspaceProject = {
                      id: "proj-" + Date.now(),
                      name: builderTitle,
                      domain: builderDomain,
                      description: builderDesc,
                      connectedRepo: "manthankro/pramanix-ai-",
                      tasks: [
                        { id: "t-b1", title: "Review SRS & Non-Functional Requirements", status: "done", priority: "high" },
                        { id: "t-b2", title: "Initialize Docker boilerplate & dependencies", status: "in_progress", priority: "high" },
                        { id: "t-b3", title: "Benchmark Big-O queue throughput", status: "todo", priority: "high" },
                      ],
                      files: [
                        { name: "main.py", content: `# ${builderTitle}\nprint("Running ${builderTitle}...")\n`, language: "python" },
                        { name: "docs/SRS.md", content: `# ${builderTitle} SRS\n${builderDesc}`, language: "markdown" }
                      ],
                      notes: builderDesc,
                      createdAt: Date.now(),
                      updatedAt: Date.now()
                    };
                    setProjects(prev => [newP, ...prev]);
                    setActiveProjectId(newP.id);
                    setCurrentModule("workspace");
                  }}
                  className="w-full py-2.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 font-bold text-xs text-white transition-all shadow-md shadow-indigo-600/30"
                >
                  🚀 Generate & Deploy to Workspace
                </button>
              </div>
            </div>
          )}

          {/* Module 3: Project Workspace */}
          {currentModule === "workspace" && (
            <div className="max-w-5xl mx-auto space-y-6">
              {/* Workspace Header */}
              <div className="p-5 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-between">
                <div>
                  <h2 className="text-base font-bold text-white">{activeProject.name}</h2>
                  <p className="text-xs text-cyan-400">{activeProject.domain} • Repo: {activeProject.connectedRepo}</p>
                </div>
                <div className="text-right">
                  <div className="text-2xl font-black text-emerald-400">
                    {Math.round((activeProject.tasks.filter(t => t.status === "done").length / (activeProject.tasks.length || 1)) * 100)}%
                  </div>
                  <div className="text-[10px] text-slate-500 uppercase font-semibold">Progress</div>
                </div>
              </div>

              {/* Tasks Kanban */}
              <div className="space-y-3">
                <h3 className="text-xs font-bold text-slate-400 uppercase tracking-wider">Milestone Tasks</h3>
                <div className="space-y-2">
                  {activeProject.tasks.map((task) => (
                    <div
                      key={task.id}
                      className="p-3.5 rounded-lg bg-slate-900 border border-slate-800 flex items-center justify-between"
                    >
                      <div className="flex items-center gap-3">
                        <input
                          type="checkbox"
                          checked={task.status === "done"}
                          onChange={() => {
                            setProjects(prev => prev.map(p => {
                              if (p.id !== activeProject.id) return p;
                              const updatedTasks = p.tasks.map(t =>
                                t.id === task.id ? { ...t, status: t.status === "done" ? ("todo" as const) : ("done" as const) } : t
                              );
                              return { ...p, tasks: updatedTasks };
                            }));
                          }}
                          className="w-4 h-4 rounded text-indigo-600 accent-indigo-600 cursor-pointer"
                        />
                        <div>
                          <div className={`text-xs font-semibold ${task.status === "done" ? "line-through text-slate-500" : "text-slate-200"}`}>
                            {task.title}
                          </div>
                          {task.milestone && <div className="text-[10px] text-indigo-400">{task.milestone}</div>}
                        </div>
                      </div>
                      <span className={`text-[10px] font-bold px-2 py-0.5 rounded ${
                        task.priority === "high" ? "bg-rose-950 text-rose-400" : "bg-amber-950 text-amber-400"
                      }`}>
                        {task.priority.toUpperCase()}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* Module 4: Oral Viva Simulator */}
          {currentModule === "viva" && (
            <div className="max-w-3xl mx-auto space-y-6">
              <div className="p-5 rounded-xl bg-slate-900 border border-slate-800">
                <h2 className="text-base font-bold text-amber-400 mb-1">🎓 Oral Viva Defense Simulator</h2>
                <p className="text-xs text-slate-400">
                  Simulate rigorous questions from external university examiners. Powered by Groq LPUs for real-time rubric scoring.
                </p>
              </div>

              {vivaQuestions.map((q, idx) => (
                <div key={idx} className="p-5 rounded-xl bg-slate-900 border border-slate-800 space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded bg-amber-950 text-amber-400">
                      EXAMINER QUESTION #{idx + 1}
                    </span>
                    {q.score !== undefined && (
                      <span className="text-xs font-bold text-emerald-400 px-2 py-0.5 rounded bg-emerald-950">
                        Score: {q.score}/10
                      </span>
                    )}
                  </div>

                  <p className="text-xs font-bold text-slate-200 leading-relaxed">{q.question}</p>

                  <textarea
                    rows={2}
                    value={studentVivaAnswers[idx] || ""}
                    onChange={(e) => setStudentVivaAnswers({ ...studentVivaAnswers, [idx]: e.target.value })}
                    placeholder="Type or dictate your defense answer here..."
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                  />

                  <div className="flex gap-2">
                    <button
                      onClick={() => handleSubmitVivaAnswer(idx)}
                      disabled={isAnalyzing}
                      className="px-4 py-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-xs font-bold text-white transition-all disabled:opacity-50"
                    >
                      {isAnalyzing ? "Examiner Evaluating..." : "Submit Defense Answer"}
                    </button>
                  </div>

                  {q.feedback && (
                    <div className="p-3 rounded-lg bg-slate-950 border border-slate-800 text-xs text-slate-300 leading-relaxed">
                      <div className="text-[10px] font-bold text-cyan-400 uppercase mb-1">Examiner Rubric Critique:</div>
                      {q.feedback}
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}

          {/* Module 5: Coding Assistant */}
          {currentModule === "coding" && (
            <div className="max-w-4xl mx-auto space-y-6">
              <div className="p-5 rounded-xl bg-slate-900 border border-slate-800">
                <h2 className="text-base font-bold text-white mb-1">Algorithmic Debugger & Big-O Auditor</h2>
                <p className="text-xs text-slate-400 mb-4">
                  Derive exact worst-case and average-case bounds or scan for concurrency race conditions using Groq.
                </p>

                <textarea
                  rows={6}
                  value={codeSnippet}
                  onChange={(e) => setCodeSnippet(e.target.value)}
                  className="w-full p-3 rounded-lg bg-slate-950 border border-slate-700 font-mono text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                />

                <div className="flex gap-2 mt-3">
                  <button
                    onClick={() => handleAuditCode("complexity")}
                    disabled={isAnalyzing}
                    className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-xs font-bold text-white transition-all disabled:opacity-50"
                  >
                    ⏱️ Big-O Complexity
                  </button>
                  <button
                    onClick={() => handleAuditCode("bugs")}
                    disabled={isAnalyzing}
                    className="px-4 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs font-bold text-slate-200 transition-all disabled:opacity-50"
                  >
                    🐞 Vulnerability Scan
                  </button>
                  <button
                    onClick={() => handleAuditCode("refactor")}
                    disabled={isAnalyzing}
                    className="px-4 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs font-bold text-slate-200 transition-all disabled:opacity-50"
                  >
                    🛠️ Refactor Code
                  </button>
                </div>

                {codeAuditResult && (
                  <div className="mt-4 p-4 rounded-lg bg-slate-950 border border-slate-800 text-xs text-slate-200 whitespace-pre-wrap font-mono leading-relaxed">
                    {codeAuditResult}
                  </div>
                )}
              </div>
            </div>
          )}

          {/* Module 6: AI General Chat */}
          {currentModule === "chat" && (
            <div className="max-w-3xl mx-auto h-full flex flex-col space-y-4">
              <div className="flex-1 overflow-y-auto space-y-3 pr-2">
                {chatMessages.map((msg) => (
                  <div
                    key={msg.id}
                    className={`flex flex-col ${msg.role === "user" ? "items-end" : "items-start"}`}
                  >
                    <div
                      className={`max-w-[85%] p-3.5 rounded-xl text-xs leading-relaxed whitespace-pre-wrap ${
                        msg.role === "user"
                          ? "bg-indigo-600 text-white rounded-br-none"
                          : "bg-slate-900 border border-slate-800 text-slate-200 rounded-bl-none shadow-sm"
                      }`}
                    >
                      {msg.content}
                    </div>
                    {msg.tags && (
                      <div className="flex gap-1 mt-1">
                        {msg.tags.map((t, idx) => (
                          <span key={idx} className="text-[9px] text-cyan-400 bg-slate-950 px-1.5 py-0.5 rounded border border-slate-800">
                            {t}
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>

              {/* Chat Input */}
              <div className="flex gap-2 pt-2 border-t border-slate-800">
                <input
                  type="text"
                  value={chatInput}
                  onChange={(e) => setChatInput(e.target.value)}
                  onKeyDown={(e) => e.key === "Enter" && handleSendChat()}
                  placeholder="Ask Pramanix mentor (e.g., 'How to explain Raft consensus in oral defense?')..."
                  className="flex-1 px-4 py-2.5 rounded-lg bg-slate-900 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                />
                <button
                  onClick={handleSendChat}
                  disabled={isAnalyzing || !chatInput.trim()}
                  className="px-5 py-2.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-xs font-bold text-white transition-all disabled:opacity-50"
                >
                  {isAnalyzing ? "..." : "Send"}
                </button>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* Groq Settings Modal */}
      {showGroqModal && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4 z-50">
          <div className="w-full max-w-md bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-2xl space-y-4">
            <div className="flex items-center gap-3">
              <div className="w-9 h-9 rounded-lg bg-emerald-950 text-emerald-400 border border-emerald-800 flex items-center justify-center text-lg">
                ⚡
              </div>
              <div>
                <h3 className="text-sm font-bold text-white">Groq AI LPU Configuration</h3>
                <p className="text-xs text-cyan-400">Ultra-low latency inference (~180ms)</p>
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Groq API Key (gsk_...)</label>
              <input
                type="password"
                value={tempKey}
                onChange={(e) => {
                  setTempKey(e.target.value);
                  setTestResult(null);
                }}
                placeholder="gsk_..."
                className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-emerald-500 font-mono"
              />
              <span className="text-[10px] text-slate-500 mt-1 block">
                Get your free API key at <a href="https://console.groq.com" target="_blank" rel="noreferrer" className="text-cyan-400 hover:underline">console.groq.com</a>
              </span>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Target Model</label>
              <select
                value={groqModel}
                onChange={(e) => setGroqModel(e.target.value)}
                className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-xs text-slate-200 focus:outline-none focus:border-emerald-500"
              >
                <option value="llama-3.3-70b-versatile">Llama 3.3 70B Versatile (Recommended)</option>
                <option value="llama-3.1-8b-instant">Llama 3.1 8B Instant (Ultra-Fast ~120ms)</option>
                <option value="mixtral-8x7b-32768">Mixtral 8x7B (32k Context)</option>
              </select>
            </div>

            {/* Test Connection Button */}
            <button
              onClick={handleTestGroqKey}
              disabled={isTesting}
              className="w-full py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-200 border border-slate-700 transition-all"
            >
              {isTesting ? "Testing Latency..." : "Test Groq Connection"}
            </button>

            {testResult && (
              <div className={`p-2.5 rounded-lg text-xs ${
                testResult.startsWith("✅") ? "bg-emerald-950 text-emerald-300 border border-emerald-800" : "bg-rose-950 text-rose-300 border border-rose-800"
              }`}>
                {testResult}
              </div>
            )}

            <div className="flex gap-2 pt-2 border-t border-slate-800">
              <button
                onClick={() => setShowGroqModal(false)}
                className="flex-1 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-300"
              >
                Cancel
              </button>
              <button
                onClick={handleSaveGroqSettings}
                className="flex-1 py-2 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-xs font-bold text-white transition-all shadow-md shadow-emerald-600/30"
              >
                Save & Activate
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
