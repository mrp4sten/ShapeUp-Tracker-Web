import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Member } from '../models/member';
import { ProjectRole } from '../models/project';
import { API_BASE_URL } from './api-base-url';

/** Who belongs to a project and with which role. */
export abstract class MembersApi {
  abstract list(projectId: number): Observable<Member[]>;
  /** The person must have signed in at least once. */
  abstract add(projectId: number, email: string, role: ProjectRole): Observable<Member>;
  abstract changeRole(projectId: number, userId: string, role: ProjectRole): Observable<Member>;
  /** Removing yourself means leaving the project. */
  abstract remove(projectId: number, userId: string): Observable<void>;
}

@Injectable()
export class HttpMembersApi extends MembersApi {
  private readonly http = inject(HttpClient);
  private readonly base = inject(API_BASE_URL);

  private url(projectId: number) {
    return `${this.base}/projects/${projectId}/members`;
  }

  list(projectId: number) {
    return this.http.get<Member[]>(this.url(projectId));
  }
  add(projectId: number, email: string, role: ProjectRole) {
    return this.http.post<Member>(this.url(projectId), { email, role });
  }
  changeRole(projectId: number, userId: string, role: ProjectRole) {
    return this.http.put<Member>(`${this.url(projectId)}/${encodeURIComponent(userId)}`, { role });
  }
  remove(projectId: number, userId: string) {
    return this.http.delete<void>(`${this.url(projectId)}/${encodeURIComponent(userId)}`);
  }
}
