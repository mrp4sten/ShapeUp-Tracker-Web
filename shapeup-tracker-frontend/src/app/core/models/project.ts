export interface Project {
  id: number;
  name: string;
  appetiteWeeks: number;
  createdAt: string;
  updatedAt: string;
}

/** What the API accepts when creating or replacing a project. */
export interface ProjectInput {
  name: string;
  appetiteWeeks: number;
}

/** Limits stated in the backend contract (openapi.yaml). */
export const PROJECT_LIMITS = { nameMax: 100, appetiteMin: 1, appetiteMax: 52, appetiteDefault: 6 } as const;
