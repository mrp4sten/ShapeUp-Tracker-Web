export interface UseCaseInput {
  name: string;
  actors: string;
  scope: string;
  level: string;
  flowPreconditions: string;
  flowPostconditions: string;
  flowBriefCourseAction: string;
  effortTimeHours: number;
  tags: string[];
}

export interface UseCase extends UseCaseInput {
  id: number;
  projectId: number;
  createdAt: string;
  updatedAt: string;
}

/** Shown next to the name so a use case can be referred to, e.g. UC-11. */
export const useCaseLabel = (id: number) => `UC-${id}`;

export const USE_CASE_LIMITS = { nameMax: 100, levelMax: 50, effortMin: 1 } as const;
