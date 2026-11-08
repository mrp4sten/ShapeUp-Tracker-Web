import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { UseCase, UseCaseInput } from '../models/use-case';
import { API_BASE_URL } from './api-base-url';

export abstract class UseCasesApi {
  abstract listByProject(projectId: number): Observable<UseCase[]>;
  abstract get(id: number): Observable<UseCase>;
  abstract create(projectId: number, input: UseCaseInput): Observable<UseCase>;
  abstract update(id: number, input: UseCaseInput): Observable<UseCase>;
  abstract delete(id: number): Observable<void>;
}

@Injectable()
export class HttpUseCasesApi extends UseCasesApi {
  private readonly http = inject(HttpClient);
  private readonly base = inject(API_BASE_URL);

  listByProject(projectId: number) {
    return this.http.get<UseCase[]>(`${this.base}/projects/${projectId}/use-cases`);
  }
  get(id: number) {
    return this.http.get<UseCase>(`${this.base}/use-cases/${id}`);
  }
  create(projectId: number, input: UseCaseInput) {
    return this.http.post<UseCase>(`${this.base}/projects/${projectId}/use-cases`, input);
  }
  update(id: number, input: UseCaseInput) {
    return this.http.put<UseCase>(`${this.base}/use-cases/${id}`, input);
  }
  delete(id: number) {
    return this.http.delete<void>(`${this.base}/use-cases/${id}`);
  }
}
