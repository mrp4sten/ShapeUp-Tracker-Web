import { HttpErrorResponse } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';
import { AdrsApi } from '../api/adrs.api';
import { ExportFormat, ProjectsApi } from '../api/projects.api';
import { TasksApi } from '../api/tasks.api';
import { UseCasesApi } from '../api/use-cases.api';
import { Adr, AdrInput } from '../models/adr';
import { Pitch, Project, ProjectInput } from '../models/project';
import { Task, TaskInput } from '../models/task';
import { UseCase, UseCaseInput } from '../models/use-case';

/** Test doubles that behave like the backend, so component specs need no mocks or HTTP. */

const NOW = '2026-01-01T00:00:00Z';

export function apiError(message: string, status = 400): HttpErrorResponse {
  return new HttpErrorResponse({ status, error: { message } });
}

abstract class InMemory {
  /** When set, the next call fails with this error. */
  failNext: HttpErrorResponse | null = null;
  protected nextId = 1;

  protected respond<T>(produce: () => T): Observable<T> {
    if (this.failNext) {
      const error = this.failNext;
      this.failNext = null;
      return throwError(() => error);
    }
    return of(produce());
  }
}

export class InMemoryProjectsApi extends InMemory implements ProjectsApi {
  projects: Project[] = [];

  list() {
    return this.respond(() => [...this.projects]);
  }
  get(id: number) {
    return this.respond(() => this.projects.find((p) => p.id === id)!);
  }
  create(input: ProjectInput) {
    return this.respond(() => {
      const project = { id: this.nextId++, ...input, pitch: { problem: '', solution: '', rabbitHoles: '', noGos: '' }, createdAt: NOW, updatedAt: NOW };
      this.projects.push(project);
      return project;
    });
  }
  update(id: number, input: ProjectInput) {
    return this.respond(() => {
      const index = this.projects.findIndex((p) => p.id === id);
      this.projects[index] = { ...this.projects[index], ...input };
      return this.projects[index];
    });
  }
  updatePitch(id: number, pitch: Pitch) {
    return this.respond(() => {
      const index = this.projects.findIndex((p) => p.id === id);
      this.projects[index] = { ...this.projects[index], pitch };
      return this.projects[index];
    });
  }
  delete(id: number) {
    return this.respond(() => {
      this.projects = this.projects.filter((p) => p.id !== id);
    });
  }
  export(id: number, format: ExportFormat) {
    return this.respond(() => new Blob([`${format} of project ${id}`]));
  }
}

export class InMemoryUseCasesApi extends InMemory implements UseCasesApi {
  useCases: UseCase[] = [];

  listByProject(projectId: number) {
    return this.respond(() => this.useCases.filter((u) => u.projectId === projectId));
  }
  get(id: number) {
    return this.respond(() => this.useCases.find((u) => u.id === id)!);
  }
  create(projectId: number, input: UseCaseInput) {
    return this.respond(() => {
      const useCase = { id: this.nextId++, projectId, ...input, createdAt: NOW, updatedAt: NOW };
      this.useCases.push(useCase);
      return useCase;
    });
  }
  update(id: number, input: UseCaseInput) {
    return this.respond(() => {
      const index = this.useCases.findIndex((u) => u.id === id);
      this.useCases[index] = { ...this.useCases[index], ...input };
      return this.useCases[index];
    });
  }
  delete(id: number) {
    return this.respond(() => {
      this.useCases = this.useCases.filter((u) => u.id !== id);
    });
  }
}

export class InMemoryTasksApi extends InMemory implements TasksApi {
  tasks: Task[] = [];

  listByUseCase(useCaseId: number) {
    return this.respond(() => this.tasks.filter((t) => t.useCaseId === useCaseId));
  }
  create(useCaseId: number, input: TaskInput) {
    return this.respond(() => {
      const task: Task = {
        id: this.nextId++,
        useCaseId,
        name: input.name,
        description: input.description ?? null,
        assignedTo: input.assignedTo ?? null,
        progress: 0,
        color: '#3987e5',
        tags: input.tags ?? [],
        createdAt: NOW,
        updatedAt: NOW,
      };
      this.tasks.push(task);
      return task;
    });
  }
  update(id: number, input: TaskInput) {
    return this.respond(() => {
      const index = this.tasks.findIndex((t) => t.id === id);
      this.tasks[index] = {
        ...this.tasks[index],
        name: input.name,
        description: input.description ?? null,
        assignedTo: input.assignedTo ?? null,
        tags: input.tags ?? [],
      };
      return this.tasks[index];
    });
  }
  updateProgress(id: number, progress: number) {
    return this.respond(() => {
      const index = this.tasks.findIndex((t) => t.id === id);
      this.tasks[index] = { ...this.tasks[index], progress };
      return this.tasks[index];
    });
  }
  delete(id: number) {
    return this.respond(() => {
      this.tasks = this.tasks.filter((t) => t.id !== id);
    });
  }
}

export class InMemoryAdrsApi extends InMemory implements AdrsApi {
  adrs: Adr[] = [];

  listByProject(projectId: number) {
    return this.respond(() => this.adrs.filter((a) => a.projectId === projectId));
  }
  get(id: number) {
    return this.respond(() => this.adrs.find((a) => a.id === id)!);
  }
  create(projectId: number, input: AdrInput) {
    return this.respond(() => {
      const number = Math.max(0, ...this.adrs.filter((a) => a.projectId === projectId).map((a) => a.number)) + 1;
      const adr = { id: this.nextId++, projectId, number, ...input, createdAt: NOW, updatedAt: NOW };
      this.adrs.push(adr);
      return adr;
    });
  }
  update(id: number, input: AdrInput) {
    return this.respond(() => {
      const index = this.adrs.findIndex((a) => a.id === id);
      this.adrs[index] = { ...this.adrs[index], ...input };
      return this.adrs[index];
    });
  }
  delete(id: number) {
    return this.respond(() => {
      this.adrs = this.adrs.filter((a) => a.id !== id);
    });
  }
}

export const sampleAdrInput: AdrInput = {
  title: 'Use Keycloak',
  status: 'ACCEPTED',
  decidedOn: '2026-01-15',
  context: 'Several users',
  decision: 'Delegate authentication',
  consequences: 'One more service',
  supersededById: null,
};

export const sampleUseCaseInput: UseCaseInput = {
  name: 'Pay an invoice',
  actors: 'Customer',
  scope: 'Billing',
  level: 'User goal',
  flowPreconditions: 'An open invoice',
  flowPostconditions: 'Invoice paid',
  flowBriefCourseAction: 'Pick and pay',
  effortTimeHours: 16,
  tags: [],
};
