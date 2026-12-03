import { Component, inject } from '@angular/core';
import { Auth } from './core/auth/auth';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="min-h-screen lg:grid lg:grid-cols-[14rem_1fr]">
      <aside class="border-b border-line bg-surface lg:sticky lg:top-0 lg:h-screen lg:border-r lg:border-b-0">
        <nav class="flex items-center gap-6 px-4 py-3 lg:flex-col lg:items-stretch lg:gap-1 lg:py-5">
          <a routerLink="/projects" class="flex items-center gap-2 text-lg font-semibold lg:mb-4">
            <svg viewBox="0 0 24 24" class="size-6 text-accent" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <path d="M2 19c4-1 6-14 10-14s6 13 10 14" stroke-linecap="round" />
            </svg>
            Shape Up Tracker
          </a>
          <a
            routerLink="/projects"
            routerLinkActive="bg-surface-2 text-ink"
            class="rounded-md px-3 py-2 text-sm font-medium text-ink-2 hover:text-ink"
            >Dashboard</a
          >
          <div class="flex items-center gap-3 border-l border-line pl-4 text-sm lg:mt-auto lg:border-t lg:border-l-0 lg:pt-4 lg:pl-3">
            <span class="min-w-0 flex-1 truncate text-ink-2" data-testid="user-name">{{ auth.user.name }}</span>
            <button type="button" class="text-ink-2 hover:text-ink" (click)="auth.logout()">Sign out</button>
          </div>
        </nav>
      </aside>
      <main class="mx-auto w-full max-w-6xl px-4 py-6 lg:px-8">
        <router-outlet />
      </main>
    </div>
  `,
})
export class App {
  protected readonly auth = inject(Auth);
}
