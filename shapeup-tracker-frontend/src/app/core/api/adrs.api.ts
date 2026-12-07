import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Adr, AdrInput } from '../models/adr';
import { API_BASE_URL } from './api-base-url';

export abstract class AdrsApi {
  abstract listByProject(projectId: number): Observable<Adr[]>;
  abstract get(id: number): Observable<Adr>;
  abstract create(projectId: number, input: AdrInput): Observable<Adr>;
  abstract update(id: number, input: AdrInput): Observable<Adr>;
  abstract delete(id: number): Observable<void>;
}

@Injectable()
export class HttpAdrsApi extends AdrsApi {
  private readonly http = inject(HttpClient);
  private readonly base = inject(API_BASE_URL);

  listByProject(projectId: number) {
    return this.http.get<Adr[]>(`${this.base}/projects/${projectId}/adrs`);
  }
  get(id: number) {
    return this.http.get<Adr>(`${this.base}/adrs/${id}`);
  }
  create(projectId: number, input: AdrInput) {
    return this.http.post<Adr>(`${this.base}/projects/${projectId}/adrs`, input);
  }
  update(id: number, input: AdrInput) {
    return this.http.put<Adr>(`${this.base}/adrs/${id}`, input);
  }
  delete(id: number) {
    return this.http.delete<void>(`${this.base}/adrs/${id}`);
  }
}
