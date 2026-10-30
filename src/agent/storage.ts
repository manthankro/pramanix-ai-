import type { Project, Run } from "./types";
export const emptyProject = (): Project => ({
  id: crypto.randomUUID(),
  name: "My engineering project",
  description: "",
  repo: "manthankro/pramanix-ai-",
  files: [],
  tasks: [],
  notes: "",
});
export function readSaved<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}
export function save(key: string, value: unknown): boolean {
  try {
    localStorage.setItem(key, JSON.stringify(value));
    return true;
  } catch {
    return false;
  }
}
export function loadProject(): Project {
  const p = readSaved<Project | null>("pramanix.workspace.v2", null);
  return p &&
    typeof p.id === "string" &&
    typeof p.name === "string" &&
    typeof p.repo === "string" &&
    typeof p.notes === "string" &&
    typeof p.description === "string" &&
    Array.isArray(p.files) &&
    p.files.every(
      (f) => typeof f?.content === "string" && typeof f?.name === "string",
    ) &&
    Array.isArray(p.tasks) &&
    p.tasks.every(
      (t) =>
        typeof t?.title === "string" &&
        ["todo", "doing", "done"].includes(t.status),
    )
    ? p
    : emptyProject();
}
export function loadRuns(): Run[] {
  const runs = readSaved<Run[]>("pramanix.runs.v2", []);
  return Array.isArray(runs)
    ? runs
        .filter(
          (r) =>
            r &&
            typeof r.id === "string" &&
            Array.isArray(r.messages) &&
            r.messages.every((m) => typeof m?.content === "string") &&
            Array.isArray(r.steps) &&
            Array.isArray(r.artifacts),
        )
        .map((r) =>
          r.status === "running"
            ? {
                ...r,
                status: "cancelled" as const,
                error: "This run was interrupted. Start a new run to continue.",
              }
            : r,
        )
        .slice(0, 30)
    : [];
}
export function download(
  name: string,
  content: string,
  type = "text/markdown",
) {
  const url = URL.createObjectURL(new Blob([content], { type }));
  const a = document.createElement("a");
  a.href = url;
  a.download = name;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
