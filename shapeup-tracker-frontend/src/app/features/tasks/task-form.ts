import { Component, OnInit, inject, input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TASK_LIMITS, Task, TaskInput } from '../../core/models/task';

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
        <span class="label">Assigned to (optional)</span>
        <input class="input" formControlName="assignedTo" maxlength="100" />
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
  readonly saved = output<TaskInput>();
  readonly cancelled = output<void>();

  protected readonly limits = TASK_LIMITS;
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(TASK_LIMITS.nameMax)]],
    description: [''],
    assignedTo: ['', Validators.maxLength(TASK_LIMITS.assignedToMax)],
  });

  ngOnInit() {
    const initial = this.initial();
    if (initial) {
      this.form.setValue({
        name: initial.name,
        description: initial.description ?? '',
        assignedTo: initial.assignedTo ?? '',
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
    const { name, description, assignedTo } = this.form.getRawValue();
    // The backend stores blank optional text as null, so send null instead of empty strings
    this.saved.emit({
      name: name.trim(),
      description: description.trim() || null,
      assignedTo: assignedTo.trim() || null,
    });
  }
}
