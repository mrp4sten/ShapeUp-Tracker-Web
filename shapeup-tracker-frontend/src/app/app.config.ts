import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { DEFAULT_API_BASE_URL } from './core/api/api-config';
import { API_BASE_URL } from './core/api/api-base-url';
import { HttpProjectsApi, ProjectsApi } from './core/api/projects.api';
import { HttpTasksApi, TasksApi } from './core/api/tasks.api';
import { HttpUseCasesApi, UseCasesApi } from './core/api/use-cases.api';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(),
    { provide: API_BASE_URL, useValue: DEFAULT_API_BASE_URL },
    // Each abstraction is bound to its HTTP adapter in exactly one place
    { provide: ProjectsApi, useClass: HttpProjectsApi },
    { provide: UseCasesApi, useClass: HttpUseCasesApi },
    { provide: TasksApi, useClass: HttpTasksApi },
  ],
};
