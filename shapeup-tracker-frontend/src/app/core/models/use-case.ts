export interface UseCaseInput {
  name: string;
  actors: string;
  scope: string;
  level: string;
  flowPreconditions: string;
  flowPostconditions: string;
  flowBriefCourseAction: string;
  effortTimeHours: number;
}

export interface UseCase extends UseCaseInput {
  id: number;
  projectId: number;
  createdAt: string;
  updatedAt: string;
}

export const USE_CASE_LIMITS = { nameMax: 100, levelMax: 50, effortMin: 1 } as const;
