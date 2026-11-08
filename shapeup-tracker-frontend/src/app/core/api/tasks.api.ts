import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Task, TaskInput } from '../models/task';
import { API_BASE_URL } from './api-base-url';

export abstract class TasksApi {
  abstract listByUseCase(useCaseId: number): Observable<Task[]>;
  abstract create(useCaseId: number, input: TaskInput): Observable<Task>;
  abstract update(id: number, input: TaskInput): Observable<Task>;
  /** Sets how far along the task is (0–100). 100 means completed. */
  abstract updateProgress(id: number, progress: number): Observable<Task>;
  abstract delete(id: number): Observable<void>;
}

@Injectable()
export class HttpTasksApi extends TasksApi {
  private readonly http = inject(HttpClient);
  private readonly base = inject(API_BASE_URL);

  listByUseCase(useCaseId: number) {
    return this.http.get<Task[]>(`${this.base}/use-cases/${useCaseId}/tasks`);
  }
  create(useCaseId: number, input: TaskInput) {
    return this.http.post<Task>(`${this.base}/use-cases/${useCaseId}/tasks`, input);
  }
  update(id: number, input: TaskInput) {
    return this.http.put<Task>(`${this.base}/tasks/${id}`, input);
  }
  updateProgress(id: number, progress: number) {
    return this.http.put<Task>(`${this.base}/tasks/${id}/progress`, { progress });
  }
  delete(id: number) {
    return this.http.delete<void>(`${this.base}/tasks/${id}`);
  }
}
