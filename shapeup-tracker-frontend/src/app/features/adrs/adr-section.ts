import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdrsApi } from '../../core/api/adrs.api';
import { errorMessage } from '../../core/api/error-message';
import { Adr, AdrInput, adrLabel } from '../../core/models/adr';
import { Alert } from '../../shared/alert';
import { AdrForm } from './adr-form';
import { AdrStatusBadge } from './adr-status-badge';

/** The architecture decisions of a project. Loads on its own, so a failure here leaves the page usable. */
@Component({
  selector: 'app-adr-section',
  imports: [RouterLink, Alert, AdrForm, AdrStatusBadge],
  template: `
    <div class="mb-3 flex items-center justify-between">
      <h2 class="text-lg font-semibold">Architecture decisions</h2>
      @if (!adding() && editable()) {
        <button class="btn-primary" type="button" (click)="adding.set(true)">Add ADR</button>
      }
    </div>

    @if (error(); as message) {
      <div class="mb-3"><app-alert [message]="message" /></div>
    }

    @if (adding()) {
      <div class="card mb-4">
        <app-adr-form [replacements]="adrs()" [busy]="saving()" (saved)="add($event)" (cancelled)="adding.set(false)" />
      </div>
    }

    @if (adrs().length === 0) {
      <p class="card muted">No decisions recorded yet.</p>
    } @else {
      <ul class="card divide-y divide-line py-0">
        @for (adr of adrs(); track adr.id) {
          <li class="flex flex-wrap items-center gap-3 py-3">
            <span class="muted font-mono text-xs">{{ label(adr) }}</span>
            <a class="min-w-0 flex-1 font-medium text-accent hover:underline" [routerLink]="['/adrs', adr.id]">{{ adr.title }}</a>
            <span class="muted text-xs">{{ adr.decidedOn }}</span>
            <app-adr-status-badge [status]="adr.status" />
          </li>
        }
      </ul>
    }
  `,
})
export class AdrSection implements OnInit {
  readonly projectId = input.required<number>();
  /** False for viewers. */
  readonly editable = input(true);

  private readonly api = inject(AdrsApi);

  protected readonly adrs = signal<Adr[]>([]);
  protected readonly adding = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly label = adrLabel;

  ngOnInit() {
    this.api.listByProject(this.projectId()).subscribe({
      next: (adrs) => this.adrs.set(adrs),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected add(input: AdrInput) {
    this.saving.set(true);
    this.error.set(null);
    this.api.create(this.projectId(), input).subscribe({
      next: (created) => {
        this.adrs.update((all) => [...all, created]);
        this.adding.set(false);
        this.saving.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.saving.set(false);
      },
    });
  }
}
