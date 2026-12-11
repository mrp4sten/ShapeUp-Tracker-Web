import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Member, displayName } from '../../core/models/member';
import { TASK_LIMITS, Task, TaskInput } from '../../core/models/task';
import { parseTags, tagsValidator } from '../../shared/tags';

@Component({
  selector: 'app-task-form',
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-3" novalidate>
      <label class="block">
        <span class="label">Task</span>
        <input class="input" formControlName="name" maxlength="100" />
        @if (nameInvalid()) { <p class="field-error">Name is required (up to {{ limits.nameMax }} characters).</p> }
      </label>
      <label class="block">
        <span class="label">Description (optional)</span>
        <textarea class="input" rows="2" formControlName="description"></textarea>
      </label>
      <label class="block">
        <span class="label">Assigned to</span>
        <select class="input" formControlName="assigneeId">
          <option value="">Unassigned</option>
          @for (member of members(); track member.user.id) {
            <option [value]="member.user.id">{{ displayName(member.user) }}</option>
          }
        </select>
      </label>
      <label class="block">
        <span class="label">Tags (optional)</span>
        <input class="input" formControlName="tags" placeholder="Comma separated, e.g. backend, payments" />
        @if (form.controls.tags.errors) { <p class="field-error">Up to 10 tags of 30 characters each.</p> }
      </label>
      <div class="flex gap-2">
        <button class="btn-primary" type="submit" [disabled]="busy()">{{ initial() ? 'Save' : 'Add task' }}</button>
        @if (initial()) {
          <button class="btn-secondary" type="button" (click)="cancelled.emit()">Cancel</button>
        }
      </div>
    </form>
  `,
})
export class TaskForm implements OnInit {
  readonly initial = input<Task | null>(null);
  readonly busy = input(false);
  /** The project's members: the only people a task can go to. */
  readonly members = input<Member[]>([]);
  readonly saved = output<TaskInput>();
  readonly cancelled = output<void>();

  protected readonly limits = TASK_LIMITS;
  protected readonly displayName = displayName;
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(TASK_LIMITS.nameMax)]],
    description: [''],
    assigneeId: [''],
    tags: ['', tagsValidator],
  });

  ngOnInit() {
    const initial = this.initial();
    if (initial) {
      this.form.setValue({
        name: initial.name,
        description: initial.description ?? '',
        assigneeId: initial.assignee?.id ?? '',
        tags: initial.tags.join(', '),
      });
    }
  }

  reset() {
    this.form.reset();
  }

  protected nameInvalid() {
    const name = this.form.controls.name;
    return name.invalid && name.touched;
  }

  protected submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { name, description, assigneeId, tags } = this.form.getRawValue();
    // The backend stores blank optional text as null, so send null instead of empty strings
    this.saved.emit({
      name: name.trim(),
      description: description.trim() || null,
      assigneeId: assigneeId || null,
      // reset() leaves the text empty, never null, because the form is non-nullable
      tags: parseTags(tags),
    });
  }
}
