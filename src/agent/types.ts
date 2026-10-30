export const MODULES = [
  {
    id: "agent",
    name: "Agent studio",
    subtitle: "Plan, investigate, deliver",
    icon: "Sparkles",
    prompt:
      "Investigate my project and recommend the next three engineering priorities.",
  },
  {
    id: "github",
    name: "Repository",
    subtitle: "Understand your codebase",
    icon: "GitBranch",
    prompt:
      "Inspect the connected repository. Explain its architecture, identify concrete risks, and suggest tests. Cite file paths.",
  },
  {
    id: "builder",
    name: "Project builder",
    subtitle: "From idea to specification",
    icon: "Blocks",
    prompt:
      "Create an actionable project specification with scope, architecture, requirements, acceptance criteria, milestones, and risks. Save it as an artifact.",
  },
  {
    id: "workspace",
    name: "Workspace",
    subtitle: "Files, tasks, and context",
    icon: "FolderOpen",
    prompt: "",
  },
  {
    id: "coding",
    name: "Code review",
    subtitle: "Debug with evidence",
    icon: "Code2",
    prompt:
      "Review the supplied code for correctness, complexity, and security. Explain evidence, propose a patch, and provide tests. Never claim code was executed.",
  },
  {
    id: "viva",
    name: "Viva practice",
    subtitle: "Build a stronger defense",
    icon: "GraduationCap",
    prompt:
      "Conduct an adaptive oral defense. Ask one question at a time about this project. If I submit an answer, assess accuracy, reasoning, and tradeoffs with an explained score out of 10 and one follow-up question. Do not invent a score without an answer.",
  },
  {
    id: "tutor",
    name: "Engineering tutor",
    subtitle: "Understand, then apply",
    icon: "BookOpen",
    prompt:
      "Teach the requested concept at my stated level with a worked example, misconceptions, and one check-for-understanding question. Adapt to my previous answers.",
  },
  {
    id: "notes",
    name: "Study notes",
    subtitle: "Turn documents into insight",
    icon: "FileText",
    prompt:
      "Use the attached document context to create study notes, source references, flashcards, and practice questions with answers. Distinguish source facts from inference. If context is missing, ask for it.",
  },
  {
    id: "research",
    name: "Research desk",
    subtitle: "Evidence before conclusions",
    icon: "Microscope",
    prompt:
      "Develop a research plan and compare approaches using the supplied source material. Clearly distinguish verified sources from suggested reading. Never invent publications, DOIs, URLs, or results. List evidence gaps.",
  },
  {
    id: "career",
    name: "Career coach",
    subtitle: "Practice with purpose",
    icon: "BriefcaseBusiness",
    prompt:
      "Use the supplied resume, job description, or interview answer. Provide specific improvements without inventing experience or metrics. Offer revised content and a focused practice exercise.",
  },
  {
    id: "chat",
    name: "Conversation",
    subtitle: "Think it through together",
    icon: "MessagesSquare",
    prompt:
      "Help with this engineering question. Use project context and conversation history. Be precise and state uncertainty.",
  },
] as const;
export type ModuleId = (typeof MODULES)[number]["id"];
export interface FileArtifact {
  id: string;
  name: string;
  content: string;
  createdAt: number;
}
export interface Task {
  id: string;
  title: string;
  status: "todo" | "doing" | "done";
}
export interface Project {
  id: string;
  name: string;
  description: string;
  repo: string;
  files: FileArtifact[];
  tasks: Task[];
  notes: string;
}
export interface Step {
  id: string;
  tool: string;
  detail: string;
  status: "running" | "done" | "error";
}
export interface Message {
  role: "system" | "user" | "assistant";
  content: string;
}
export interface Run {
  id: string;
  module: ModuleId;
  goal: string;
  createdAt: number;
  status: "running" | "done" | "error" | "cancelled";
  steps: Step[];
  messages: Message[];
  artifacts: FileArtifact[];
  error?: string;
}
