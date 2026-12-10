import { Component, computed, inject, input, output, signal } from '@angular/core';
import { errorMessage } from '../core/api/error-message';
import { TasksApi } from '../core/api/tasks.api';
import { Task } from '../core/models/task';
import { HillChart, HillMove, HillPoint } from './hill-chart';
import { HillLegend } from './hill-legend';

/**
 * Hill chart of tasks. A task's progress is its place on the hill: dragging a dot previews it
 * here, and letting go saves it through the API. The page is told about the saved task.
 */
@Component({
  selector: 'app-task-hill',
  imports: [HillChart, HillLegend],
  template: `
    <app-hill-chart [points]="points()" [readonly]="readonly()" (moved)="preview($event)" (committed)="save($event)" />
    @if (points().length > 0) {
      <app-hill-legend [points]="points()" />
      @if (!readonly()) {
      <p class="muted mt-3 text-xs">Drag a dot (or focus it and use the arrow keys) to show how far along it is. A task at 100% is completed.</p>
      }
    }
  `,
})
export class TaskHill {
  readonly tasks = input.required<Task[]>();
  /** Group name per use case id, e.g. the use case name. */
  readonly groups = input.required<Record<number, string>>();
  /** Viewers see the hill but cannot move the dots. */
  readonly readonly = input(false);
  readonly taskUpdated = output<Task>();
  readonly failed = output<string>();

  private readonly api = inject(TasksApi);
  /** Positions shown while dragging, before they are saved. */
  private readonly drafts = signal<Record<number, number>>({});

  protected readonly points = computed<HillPoint[]>(() =>
    this.tasks().map((t) => ({
      id: t.id,
      label: t.name,
      group: this.groups()[t.useCaseId] ?? 'Tasks',
      position: this.drafts()[t.id] ?? t.progress,
      color: t.color,
    })),
  );

  protected preview({ id, position }: HillMove) {
    this.drafts.update((d) => ({ ...d, [id]: position }));
  }

  protected save({ id, position }: HillMove) {
    this.api.updateProgress(id, position).subscribe({
      next: (task) => {
        this.taskUpdated.emit(task);
        this.clearDraft(id);
      },
      error: (e) => {
        this.failed.emit(errorMessage(e));
        this.clearDraft(id);
      },
    });
  }

  private clearDraft(id: number) {
    this.drafts.update(({ [id]: _done, ...rest }) => rest);
  }
}
