import { Component, input } from '@angular/core';
import { AdrStatus, statusLabel } from '../../core/models/adr';

const STYLES: Record<AdrStatus, string> = {
  PROPOSED: 'border-accent/50 text-accent',
  ACCEPTED: 'border-emerald-500/50 text-emerald-400',
  REJECTED: 'border-danger/50 text-danger',
  DEPRECATED: 'border-line text-ink-3',
  SUPERSEDED: 'border-line text-ink-3',
};

@Component({
  selector: 'app-adr-status-badge',
  template: `<span class="rounded-full border px-2 py-0.5 text-xs" [class]="styles[status()]">{{ label(status()) }}</span>`,
})
export class AdrStatusBadge {
  readonly status = input.required<AdrStatus>();

  protected readonly styles = STYLES;
  protected readonly label = statusLabel;
}
