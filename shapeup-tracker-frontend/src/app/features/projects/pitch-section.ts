import { Component, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { PITCH_PARTS, PITCH_TEXT_MAX, Pitch, Project } from '../../core/models/project';
import { MarkdownText } from '../../shared/markdown-text';

/** The Shape Up pitch of a project: read it, or write it part by part. Saving is left to the parent. */
@Component({
  selector: 'app-pitch-section',
  imports: [ReactiveFormsModule, MarkdownText],
  template: `
    <div class="mb-3 flex items-center justify-between gap-3">
      <div>
        <h2 class="text-lg font-semibold">Pitch</h2>
        <p class="muted text-sm">Appetite: {{ project().appetiteWeeks }} {{ project().appetiteWeeks === 1 ? 'week' : 'weeks' }}</p>
      </div>
      @if (!editing() && editable()) {
        <button class="btn-primary" type="button" (click)="edit()">Edit pitch</button>
      }
    </div>

    @if (editing()) {
      <form class="card space-y-3" [formGroup]="form" (ngSubmit)="submit()">
        @for (part of parts; track part.key) {
          <label class="block">
            <span class="label">{{ part.label }}</span>
            <span class="muted block text-xs">{{ part.hint }}</span>
            <textarea class="input" rows="5" [formControlName]="part.key" [maxlength]="max"></textarea>
          </label>
        }
        <p class="muted text-xs">Every part is optional. Use # for headings, - or 1. for lists.</p>
        <div class="flex gap-2">
          <button class="btn-primary" type="submit" [disabled]="busy()">Save pitch</button>
          <button class="btn-secondary" type="button" (click)="editing.set(false)">Cancel</button>
        </div>
      </form>
    } @else {
      <div class="space-y-3">
        @for (group of groups; track group.title) {
          <section class="card space-y-3">
            <h3 class="font-semibold">{{ group.title }}</h3>
            @for (part of group.parts; track part.key) {
              <div>
                @if (group.parts.length > 1) {
                  <h4 class="label">{{ part.label }}</h4>
                }
                @if (project().pitch[part.key]; as text) {
                  <app-markdown-text [text]="text" />
                } @else {
                  <p class="muted text-sm">Not defined yet. {{ part.hint }}</p>
                }
              </div>
            }
          </section>
        }
      </div>
    }
  `,
})
export class PitchSection {
  readonly project = input.required<Project>();
  readonly busy = input(false);
  /** False for viewers: the pitch is read-only. */
  readonly editable = input(true);
  readonly saved = output<Pitch>();

  /** Public so the parent can close the form once the pitch is stored. */
  readonly editing = signal(false);

  protected readonly max = PITCH_TEXT_MAX;
  protected readonly parts = PITCH_PARTS;
  protected readonly groups = [
    { title: 'Problem', parts: PITCH_PARTS.filter((p) => p.key === 'problem') },
    { title: 'Solution', parts: PITCH_PARTS.filter((p) => p.key === 'solution') },
    { title: 'Risks and boundaries', parts: PITCH_PARTS.filter((p) => p.key === 'rabbitHoles' || p.key === 'noGos') },
  ];
  protected readonly form = inject(FormBuilder).nonNullable.group({ problem: '', solution: '', rabbitHoles: '', noGos: '' });

  protected edit() {
    this.form.setValue({ ...this.project().pitch });
    this.editing.set(true);
  }

  protected submit() {
    this.saved.emit(this.form.getRawValue());
  }
}
