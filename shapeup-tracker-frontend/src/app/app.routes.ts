import { Routes, UrlMatchResult, UrlSegment } from '@angular/router';

/** projects/:id, projects/:id/pitch, projects/:id/use-cases and projects/:id/adrs. */
export function projectMatcher(url: UrlSegment[]): UrlMatchResult | null {
  const [root, id, tab, ...rest] = url;
  if (root?.path !== 'projects' || !id || rest.length || (tab && !['pitch', 'use-cases', 'adrs'].includes(tab.path))) {
    return null;
  }
  return { consumed: url, posParams: tab ? { id, tab } : { id } };
}

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'projects' },
  { path: 'projects', loadComponent: () => import('./features/projects/projects-page').then((m) => m.ProjectsPage) },
  {
    // One route for the project and its tabs: the router then keeps the page, so switching tabs reloads nothing
    matcher: projectMatcher,
    loadComponent: () => import('./features/projects/project-detail-page').then((m) => m.ProjectDetailPage),
  },
  {
    path: 'use-cases/:id',
    loadComponent: () => import('./features/use-cases/use-case-detail-page').then((m) => m.UseCaseDetailPage),
  },
  {
    path: 'adrs/:id',
    loadComponent: () => import('./features/adrs/adr-detail-page').then((m) => m.AdrDetailPage),
  },
  { path: '**', redirectTo: 'projects' },
];
