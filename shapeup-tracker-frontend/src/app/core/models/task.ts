import { UserSummary } from './member';

export interface TaskInput {
  name: string;
  description?: string | null;
  /** A member of the project, or null for nobody. */
  assigneeId?: string | null;
  tags?: string[];
}

export interface Task {
  id: number;
  useCaseId: number;
  name: string;
  description: string | null;
  assignee: UserSummary | null;
  /** 0–100. At 100 the task is completed. */
  progress: number;
  /** Random colour picked by the backend when the task was created (#rrggbb). */
  color: string;
  tags: string[];
  createdAt: string;
  updatedAt: string;
}

/** Shown next to the name so a task can be referred to, e.g. T-7. */
export const taskLabel = (id: number) => `T-${id}`;

export const TASK_LIMITS = { nameMax: 100, progressMin: 0, progressMax: 100 } as const;

export const isCompleted = (task: Task) => task.progress >= TASK_LIMITS.progressMax;

/** Mean progress of the given tasks, rounded; 0 when there are none. */
export function averageProgress(tasks: Task[]): number {
  return tasks.length === 0 ? 0 : Math.round(tasks.reduce((sum, t) => sum + t.progress, 0) / tasks.length);
}
