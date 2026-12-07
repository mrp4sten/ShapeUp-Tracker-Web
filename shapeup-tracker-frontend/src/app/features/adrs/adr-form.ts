import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ADR_LIMITS, ADR_STATUSES, Adr, AdrInput, AdrStatus, adrLabel, statusLabel } from '../../core/models/adr';

const required = [Validators.required, Validators.pattern(/\S/)];

/** Today in the user's time zone, as yyyy-mm-dd. */
function today(): string {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

@Component({
  selector: 'app-adr-form',
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="grid gap-3 sm:grid-cols-2" novalidate>
      <label class="block sm:col-span-2">
        <span class="label">Title</span>
        <input class="input" formControlName="title" maxlength="150" placeholder="Use PostgreSQL for persistence" />
        @if (showError('title')) { <p class="field-error">Title is required.</p> }
      </label>
      <label class="block">
        <span class="label">Status</span>
        <select class="input" formControlName="status">
          @for (status of statuses; track status) { <option [value]="status">{{ statusLabel(status) }}</option> }
        </select>
      </label>
      <label class="block">
        <span class="label">Date</span>
        <input class="input" type="date" formControlName="decidedOn" />
        @if (showError('decidedOn')) { <p class="field-error">The date is required.</p> }
      </label>
      @if (form.controls.status.value === 'SUPERSEDED') {
        <label class="block sm:col-span-2">
          <span class="label">Superseded by</span>
          <select class="input" formControlName="supersededById">
            <option [ngValue]="null">Not specified</option>
            @for (other of replacements(); track other.id) {
              <option [ngValue]="other.id">{{ adrLabel(other) }}: {{ other.title }}</option>
            }
          </select>
        </label>
      }
      <label class="block sm:col-span-2">
        <span class="label">Context</span>
        <textarea class="input" rows="4" formControlName="context" placeholder="What forces us to decide?"></textarea>
        @if (showError('context')) { <p class="field-error">Context is required.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Decision</span>
        <textarea class="input" rows="4" formControlName="decision" placeholder="What we will do"></textarea>
        @if (showError('decision')) { <p class="field-error">The decision is required.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Consequences</span>
        <textarea class="input" rows="4" formControlName="consequences" placeholder="What gets easier or harder"></textarea>
        @if (showError('consequences')) { <p class="field-error">Consequences are required.</p> }
      </label>
      <div class="flex gap-2 sm:col-span-2">
        <button class="btn-primary" type="submit" [disabled]="busy()">{{ initial() ? 'Save' : 'Add ADR' }}</button>
        <button class="btn-secondary" type="button" (click)="cancelled.emit()">Cancel</button>
      </div>
    </form>
  `,
})
export class AdrForm implements OnInit {
  readonly initial = input<Adr | null>(null);
  /** ADRs that can be named as the replacement of this one. */
  readonly replacements = input<Adr[]>([]);
  readonly busy = input(false);
  readonly saved = output<AdrInput>();
  readonly cancelled = output<void>();

  protected readonly statuses = ADR_STATUSES;
  protected readonly statusLabel = statusLabel;
  protected readonly adrLabel = adrLabel;
  protected readonly form = inject(FormBuilder).nonNullable.group({
    title: ['', [...required, Validators.maxLength(ADR_LIMITS.titleMax)]],
    status: ['PROPOSED' as AdrStatus],
    decidedOn: [today(), Validators.required],
    context: ['', required],
    decision: ['', required],
    consequences: ['', required],
    supersededById: inject(FormBuilder).control<number | null>(null),
  });

  ngOnInit() {
    const initial = this.initial();
    if (initial) {
      this.form.setValue({
        title: initial.title,
        status: initial.status,
        decidedOn: initial.decidedOn,
        context: initial.context,
        decision: initial.decision,
        consequences: initial.consequences,
        supersededById: initial.supersededById ?? null,
      });
    }
  }

  protected submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.saved.emit({
      title: v.title.trim(),
      status: v.status,
      decidedOn: v.decidedOn,
      context: v.context.trim(),
      decision: v.decision.trim(),
      consequences: v.consequences.trim(),
      supersededById: v.status === 'SUPERSEDED' ? v.supersededById : null,
    });
  }

  protected showError(control: keyof typeof this.form.controls) {
    const c = this.form.controls[control];
    return c.invalid && c.touched;
  }
}
