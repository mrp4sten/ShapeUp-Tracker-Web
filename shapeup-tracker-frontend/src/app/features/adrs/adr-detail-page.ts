import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Observable, forkJoin, of, switchMap } from 'rxjs';
import { AdrsApi } from '../../core/api/adrs.api';
import { errorMessage } from '../../core/api/error-message';
import { ProjectsApi } from '../../core/api/projects.api';
import { Adr, AdrInput, adrLabel } from '../../core/models/adr';
import { ProjectRole, canEdit } from '../../core/models/project';
import { Alert } from '../../shared/alert';
import { MarkdownText } from '../../shared/markdown-text';
import { AdrForm } from './adr-form';
import { AdrStatusBadge } from './adr-status-badge';

@Component({
  selector: 'app-adr-detail-page',
  imports: [RouterLink, Alert, AdrForm, AdrStatusBadge, MarkdownText],
  template: `
    @if (adr(); as a) {
      <a class="text-sm text-accent hover:underline" [routerLink]="['/projects', a.projectId, 'adrs']">← ADRs</a>
    } @else {
      <a class="text-sm text-accent hover:underline" routerLink="/projects">← Projects</a>
    }

    @if (error(); as message) {
      <div class="my-4"><app-alert [message]="message" /></div>
    }

    @if (adr(); as a) {
      @if (editing()) {
        <div class="card my-4">
          <app-adr-form [initial]="a" [replacements]="others()" [busy]="saving()" (saved)="save($event)" (cancelled)="editing.set(false)" />
        </div>
      } @else {
        <header class="mb-6 mt-2 flex items-start justify-between gap-4">
          <div>
            <p class="muted font-mono text-sm">{{ label(a) }}</p>
            <h1 class="text-2xl font-semibold">{{ a.title }}</h1>
            <p class="mt-1 flex flex-wrap items-center gap-2 text-sm">
              <app-adr-status-badge [status]="a.status" />
              <span class="muted">{{ a.decidedOn }}</span>
              @if (replacement(); as r) {
                <span class="muted">· Superseded by
                  <a class="text-accent hover:underline" [routerLink]="['/adrs', r.id]">{{ label(r) }}: {{ r.title }}</a>
                </span>
              }
            </p>
          </div>
          @if (editable()) {
            <div class="flex gap-2">
              <button class="btn-secondary" type="button" (click)="editing.set(true)">Edit</button>
              <button class="btn-danger" type="button" (click)="remove(a)">Delete</button>
            </div>
          }
        </header>

        <dl class="card space-y-4 text-sm">
          <div><dt class="font-medium">Context</dt><dd class="text-ink-2"><app-markdown-text [text]="a.context" /></dd></div>
          <div><dt class="font-medium">Decision</dt><dd class="text-ink-2"><app-markdown-text [text]="a.decision" /></dd></div>
          <div><dt class="font-medium">Consequences</dt><dd class="text-ink-2"><app-markdown-text [text]="a.consequences" /></dd></div>
        </dl>
      }
    } @else if (loading()) {
      <p class="muted mt-4">Loading…</p>
    }
  `,
})
export class AdrDetailPage {
  /** Bound from the route parameter. */
  readonly id = input.required<string>();

  private readonly api = inject(AdrsApi);
  private readonly projects = inject(ProjectsApi);
  private readonly router = inject(Router);

  protected readonly adr = signal<Adr | null>(null);
  protected readonly siblings = signal<Adr[]>([]);
  private readonly role = signal<ProjectRole | null>(null);
  protected readonly editable = computed(() => canEdit(this.role()));
  protected readonly others = computed(() => this.siblings().filter((a) => a.id !== this.adr()?.id));
  protected readonly replacement = computed(() => this.others().find((a) => a.id === this.adr()?.supersededById));
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly editing = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly label = adrLabel;

  constructor() {
    // The router reuses this component when following "Superseded by", so reload whenever the id changes
    effect((onCleanup) => {
      const id = Number(this.id());
      const subscription = untracked(() => this.load(id));
      onCleanup(() => subscription.unsubscribe());
    });
  }

  private load(id: number) {
    this.adr.set(null);
    this.editing.set(false);
    this.loading.set(true);
    this.error.set(null);
    return this.api
      .get(id)
      .pipe(
        switchMap((adr) =>
          forkJoin({ adr: of(adr), siblings: this.api.listByProject(adr.projectId), project: this.projects.get(adr.projectId) }),
        ),
      )
      .subscribe({
        next: ({ adr, siblings, project }) => {
          this.adr.set(adr);
          this.siblings.set(siblings);
          this.role.set(project.role);
          this.loading.set(false);
        },
        error: (e) => {
          this.error.set(errorMessage(e));
          this.loading.set(false);
        },
      });
  }

  protected save(input: AdrInput) {
    this.run(this.api.update(this.adr()!.id, input), (updated) => {
      this.adr.set(updated);
      this.editing.set(false);
    });
  }

  protected remove(adr: Adr) {
    if (!confirm(`Delete ${adrLabel(adr)} "${adr.title}"? To keep the history, mark it as deprecated instead.`)) {
      return;
    }
    this.run(this.api.delete(adr.id), () => this.router.navigate(['/projects', adr.projectId, 'adrs']));
  }

  private run<T>(request: Observable<T>, onSuccess: (value: T) => void) {
    this.saving.set(true);
    this.error.set(null);
    request.subscribe({
      next: (value) => {
        onSuccess(value);
        this.saving.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.saving.set(false);
      },
    });
  }
}
