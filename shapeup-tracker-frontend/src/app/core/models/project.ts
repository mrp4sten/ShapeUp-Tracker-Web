export interface Project {
  id: number;
  name: string;
  appetiteWeeks: number;
  pitch: Pitch;
  createdAt: string;
  updatedAt: string;
  /** The signed-in user's role in this project. */
  role: ProjectRole;
}

/**
 * A person's role in one project. The backend enforces it (403 otherwise); the UI only uses it to hide what the
 * user cannot do. Keep in sync with ProjectRole.java.
 */
export type ProjectRole = 'OWNER' | 'EDITOR' | 'VIEWER';

export const ROLES: readonly { value: ProjectRole; label: string; description: string }[] = [
  { value: 'OWNER', label: 'Owner', description: 'Everything, including members and deleting the project' },
  { value: 'EDITOR', label: 'Editor', description: 'Changes the pitch, use cases, tasks and ADRs' },
  { value: 'VIEWER', label: 'Viewer', description: 'Reads and exports' },
];

export function roleLabel(role: ProjectRole): string {
  return ROLES.find((r) => r.value === role)?.label ?? role;
}

/** Unknown (still loading) counts as "no", so controls never flash for a viewer. */
export function canEdit(role: ProjectRole | null | undefined): boolean {
  return role === 'OWNER' || role === 'EDITOR';
}

export function canManage(role: ProjectRole | null | undefined): boolean {
  return role === 'OWNER';
}

/** The Shape Up pitch, apart from the appetite. An empty text means "not written yet". */
export interface Pitch {
  problem: string;
  solution: string;
  rabbitHoles: string;
  noGos: string;
}

export const PITCH_PARTS: readonly { key: keyof Pitch; label: string; hint: string }[] = [
  { key: 'problem', label: 'Problem', hint: 'What happens today, and who is affected?' },
  { key: 'solution', label: 'Solution', hint: 'What are the main elements, without detailed design?' },
  { key: 'rabbitHoles', label: 'Rabbit holes', hint: 'What could eat the appetite, and how do we avoid it?' },
  { key: 'noGos', label: 'No-gos', hint: 'What is deliberately left out?' },
];

export const PITCH_TEXT_MAX = 10_000;

export function writtenParts(pitch: Pitch): number {
  return PITCH_PARTS.filter((part) => pitch[part.key].trim()).length;
}

/** What the API accepts when creating or replacing a project. */
export interface ProjectInput {
  name: string;
  appetiteWeeks: number;
}

/** Limits stated in the backend contract (openapi.yaml). */
export const PROJECT_LIMITS = { nameMax: 100, appetiteMin: 1, appetiteMax: 52, appetiteDefault: 6 } as const;
