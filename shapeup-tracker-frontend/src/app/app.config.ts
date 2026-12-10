import { ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { Auth, KeycloakAuth } from './core/auth/auth';
import { DEFAULT_AUTH_CONFIG } from './core/auth/auth-config';
import { authInterceptor } from './core/auth/auth.interceptor';
import { DEFAULT_API_BASE_URL } from './core/api/api-config';
import { API_BASE_URL } from './core/api/api-base-url';
import { AdrsApi, HttpAdrsApi } from './core/api/adrs.api';
import { HttpMembersApi, MembersApi } from './core/api/members.api';
import { HttpProjectsApi, ProjectsApi } from './core/api/projects.api';
import { HttpTasksApi, TasksApi } from './core/api/tasks.api';
import { HttpUseCasesApi, UseCasesApi } from './core/api/use-cases.api';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(withInterceptors([authInterceptor])),
    { provide: Auth, useFactory: () => new KeycloakAuth(DEFAULT_AUTH_CONFIG) },
    // The app does not start until the user is signed in
    provideAppInitializer(() => inject(Auth).init()),
    { provide: API_BASE_URL, useValue: DEFAULT_API_BASE_URL },
    // Each abstraction is bound to its HTTP adapter in exactly one place
    { provide: ProjectsApi, useClass: HttpProjectsApi },
    { provide: UseCasesApi, useClass: HttpUseCasesApi },
    { provide: TasksApi, useClass: HttpTasksApi },
    { provide: AdrsApi, useClass: HttpAdrsApi },
    { provide: MembersApi, useClass: HttpMembersApi },
  ],
};
