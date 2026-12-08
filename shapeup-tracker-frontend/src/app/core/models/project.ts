export interface Project {
  id: number;
  name: string;
  appetiteWeeks: number;
  pitch: Pitch;
  createdAt: string;
  updatedAt: string;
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
