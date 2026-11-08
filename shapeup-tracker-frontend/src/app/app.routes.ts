import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'projects' },
  { path: 'projects', loadComponent: () => import('./features/projects/projects-page').then((m) => m.ProjectsPage) },
  {
    path: 'projects/:id',
    loadComponent: () => import('./features/projects/project-detail-page').then((m) => m.ProjectDetailPage),
  },
  {
    path: 'use-cases/:id',
    loadComponent: () => import('./features/use-cases/use-case-detail-page').then((m) => m.UseCaseDetailPage),
  },
  { path: '**', redirectTo: 'projects' },
];
