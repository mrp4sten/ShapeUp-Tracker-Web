import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { USE_CASE_LIMITS, UseCase, UseCaseInput } from '../../core/models/use-case';
import { parseTags, tagsValidator } from '../../shared/tags';

const required = [Validators.required, Validators.pattern(/\S/)];

@Component({
  selector: 'app-use-case-form',
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="grid gap-3 sm:grid-cols-2" novalidate>
      <label class="block sm:col-span-2">
        <span class="label">Name</span>
        <input class="input" formControlName="name" maxlength="100" />
        @if (showError('name')) { <p class="field-error">Name is required.</p> }
      </label>
      <label class="block">
        <span class="label">Actors</span>
        <input class="input" formControlName="actors" />
        @if (showError('actors')) { <p class="field-error">Actors are required.</p> }
      </label>
      <label class="block">
        <span class="label">Scope</span>
        <input class="input" formControlName="scope" />
        @if (showError('scope')) { <p class="field-error">Scope is required.</p> }
      </label>
      <label class="block">
        <span class="label">Level</span>
        <input class="input" formControlName="level" maxlength="50" />
        @if (showError('level')) { <p class="field-error">Level is required.</p> }
      </label>
      <label class="block">
        <span class="label">Effort (hours)</span>
        <input class="input" type="number" formControlName="effortTimeHours" />
        @if (showError('effortTimeHours')) { <p class="field-error">At least {{ limits.effortMin }} hour.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Tags (optional)</span>
        <input class="input" formControlName="tags" placeholder="Comma separated, e.g. backend, payments" />
        @if (form.controls.tags.errors) { <p class="field-error">Up to 10 tags of 30 characters each.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Preconditions</span>
        <textarea class="input" rows="2" formControlName="flowPreconditions" placeholder="Supports # headings, - bullets and 1. numbered lists"></textarea>
        @if (showError('flowPreconditions')) { <p class="field-error">Preconditions are required.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Postconditions</span>
        <textarea class="input" rows="2" formControlName="flowPostconditions" placeholder="Supports # headings, - bullets and 1. numbered lists"></textarea>
        @if (showError('flowPostconditions')) { <p class="field-error">Postconditions are required.</p> }
      </label>
      <label class="block sm:col-span-2">
        <span class="label">Brief course of action</span>
        <textarea class="input" rows="6" formControlName="flowBriefCourseAction" placeholder="Supports # headings, - bullets and 1. numbered lists"></textarea>
        @if (showError('flowBriefCourseAction')) { <p class="field-error">The course of action is required.</p> }
      </label>
      <div class="flex gap-2 sm:col-span-2">
        <button class="btn-primary" type="submit" [disabled]="busy()">{{ initial() ? 'Save' : 'Add use case' }}</button>
        <button class="btn-secondary" type="button" (click)="cancelled.emit()">Cancel</button>
      </div>
    </form>
  `,
})
export class UseCaseForm implements OnInit {
  readonly initial = input<UseCase | null>(null);
  readonly busy = input(false);
  readonly saved = output<UseCaseInput>();
  readonly cancelled = output<void>();

  protected readonly limits = USE_CASE_LIMITS;
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [...required, Validators.maxLength(USE_CASE_LIMITS.nameMax)]],
    actors: ['', required],
    scope: ['', required],
    level: ['', [...required, Validators.maxLength(USE_CASE_LIMITS.levelMax)]],
    flowPreconditions: ['', required],
    flowPostconditions: ['', required],
    flowBriefCourseAction: ['', required],
    tags: ['', tagsValidator],
    effortTimeHours: [1, [Validators.required, Validators.min(USE_CASE_LIMITS.effortMin)]],
  });

  ngOnInit() {
    const initial = this.initial();
    if (initial) {
      this.form.setValue({
        name: initial.name,
        actors: initial.actors,
        scope: initial.scope,
        level: initial.level,
        flowPreconditions: initial.flowPreconditions,
        flowPostconditions: initial.flowPostconditions,
        flowBriefCourseAction: initial.flowBriefCourseAction,
        effortTimeHours: initial.effortTimeHours,
        tags: initial.tags.join(', '),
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
      name: v.name.trim(),
      actors: v.actors.trim(),
      scope: v.scope.trim(),
      level: v.level.trim(),
      flowPreconditions: v.flowPreconditions.trim(),
      flowPostconditions: v.flowPostconditions.trim(),
      flowBriefCourseAction: v.flowBriefCourseAction.trim(),
      effortTimeHours: Number(v.effortTimeHours),
      tags: parseTags(v.tags),
    });
  }

  protected showError(control: keyof typeof this.form.controls) {
    const c = this.form.controls[control];
    return c.invalid && c.touched;
  }
}
