import { NgTemplateOutlet } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal, viewChild } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Observable, forkJoin } from 'rxjs';
import { errorMessage } from '../../core/api/error-message';
import { MembersApi } from '../../core/api/members.api';
import { ProjectsApi } from '../../core/api/projects.api';
import { TasksApi } from '../../core/api/tasks.api';
import { UseCasesApi } from '../../core/api/use-cases.api';
import { Member, displayName } from '../../core/models/member';
import { ProjectRole, canEdit } from '../../core/models/project';
import { Task, TaskInput, averageProgress, isCompleted, taskLabel } from '../../core/models/task';
import { UseCase, UseCaseInput, useCaseLabel } from '../../core/models/use-case';
import { Alert } from '../../shared/alert';
import { MarkdownText } from '../../shared/markdown-text';
import { ProgressBar } from '../../shared/progress-bar';
import { TagFilter, TagList, allTags, withTag } from '../../shared/tags';
import { TaskHill } from '../../shared/task-hill';
import { TaskForm } from '../tasks/task-form';
import { UseCaseForm } from './use-case-form';

@Component({
  selector: 'app-use-case-detail-page',
  imports: [RouterLink, NgTemplateOutlet, Alert, UseCaseForm, TaskForm, TaskHill, ProgressBar, MarkdownText, TagList, TagFilter],
  template: `
    @if (useCase(); as u) {
      <a class="text-sm text-accent hover:underline" [routerLink]="['/projects', u.projectId, 'use-cases']">← Use cases</a>
    } @else {
      <a class="text-sm text-accent hover:underline" routerLink="/projects">← Projects</a>
    }

    @if (error(); as message) {
      <div class="my-4"><app-alert [message]="message" /></div>
    }

    @if (useCase(); as u) {
      @if (editing()) {
        <div class="card my-4">
          <app-use-case-form [initial]="u" [busy]="saving()" (saved)="saveUseCase($event)" (cancelled)="editing.set(false)" />
        </div>
      } @else {
        <header class="mb-6 mt-2 flex items-start justify-between gap-4">
          <div>
            <h1 class="text-2xl font-semibold"><span class="muted mr-1 font-mono text-base font-normal">{{ useCaseLabel(u.id) }}</span>{{ u.name }}</h1>
            <p class="text-sm muted">{{ u.level }} · {{ u.scope }} · {{ u.effortTimeHours }} h</p>
            <app-tag-list class="mt-1" [tags]="u.tags" />
          </div>
          @if (editable()) {
            <div class="flex gap-2">
              <button class="btn-secondary" type="button" (click)="editing.set(true)">Edit</button>
              <button class="btn-danger" type="button" (click)="removeUseCase(u)">Delete</button>
            </div>
          }
        </header>

        <dl class="card mb-8 space-y-4 text-sm">
          <div><dt class="font-medium">Actors</dt><dd class="text-ink-2">{{ u.actors }}</dd></div>
          <div><dt class="font-medium">Preconditions</dt><dd class="text-ink-2"><app-markdown-text [text]="u.flowPreconditions" /></dd></div>
          <div><dt class="font-medium">Postconditions</dt><dd class="text-ink-2"><app-markdown-text [text]="u.flowPostconditions" /></dd></div>
          <div><dt class="font-medium">Course of action</dt><dd class="text-ink-2"><app-markdown-text [text]="u.flowBriefCourseAction" /></dd></div>
        </dl>
      }

      <section class="card mb-6">
        <div class="mb-4 grid gap-3 sm:grid-cols-[1fr_auto] sm:items-center">
          <div>
            <p class="mb-1 text-sm font-medium">Use case progress</p>
            <app-progress-bar [value]="overall()" label="Use case progress" />
          </div>
          <p class="muted text-sm">{{ doneCount() }} of {{ tasks().length }} tasks completed</p>
        </div>
        <h2 class="mb-2 text-lg font-semibold">Hill chart</h2>
        <app-task-hill [tasks]="tasks()" [groups]="groups()" [readonly]="!editable()" (taskUpdated)="replaceTask($event)" (failed)="error.set($event)" />
      </section>

      <section>
        <h2 class="mb-3 text-lg font-semibold">Tasks</h2>
        <div class="flex flex-wrap items-start gap-x-4">
          <app-tag-filter [tags]="taskTags()" [(selected)]="tagFilter" />
          @if (members().length > 0) {
            <label class="mb-4 flex items-center gap-2 text-sm">
              <span class="muted">Assignee</span>
              <select class="input w-auto py-1" (change)="assigneeFilter.set($any($event.target).value)">
                <option value="" [selected]="assigneeFilter() === ''">Everyone</option>
                <option [value]="UNASSIGNED" [selected]="assigneeFilter() === UNASSIGNED">Unassigned</option>
                @for (member of members(); track member.user.id) {
                  <option [value]="member.user.id" [selected]="assigneeFilter() === member.user.id">{{ displayName(member.user) }}</option>
                }
              </select>
            </label>
          }
        </div>
        <div class="grid gap-6 md:grid-cols-3">
          <div class="space-y-6 md:col-span-2">
            <div>
              <h3 class="mb-2 text-sm font-medium uppercase tracking-wide text-ink-2">In progress ({{ pending().length }})</h3>
              @if (pending().length === 0) {
                <p class="card muted">{{ tasks().length === 0 ? 'No tasks yet.' : 'Nothing left to do. 🎉' }}</p>
              } @else {
                <ul class="space-y-2">
                  @for (task of pending(); track task.id) {
                    <li class="card"><ng-container *ngTemplateOutlet="taskCard; context: { $implicit: task }" /></li>
                  }
                </ul>
              }
            </div>

            @if (completed().length > 0) {
              <div>
                <h3 class="mb-2 text-sm font-medium uppercase tracking-wide text-ink-2">Completed ({{ completed().length }})</h3>
                <ul class="space-y-2">
                  @for (task of completed(); track task.id) {
                    <li class="card opacity-75"><ng-container *ngTemplateOutlet="taskCard; context: { $implicit: task }" /></li>
                  }
                </ul>
              </div>
            }
          </div>
          @if (editable()) {
            <div class="card h-fit">
              <h3 class="mb-3 font-semibold">New task</h3>
              <app-task-form #newTask [busy]="saving()" [members]="members()" (saved)="addTask($event)" />
            </div>
          }
        </div>
      </section>

      <ng-template #taskCard let-task>
        @if (editingTaskId() === task.id) {
          <app-task-form [initial]="task" [busy]="saving()" [members]="members()" (saved)="saveTask(task, $event)" (cancelled)="editingTaskId.set(null)" />
        } @else {
          <div class="flex items-start justify-between gap-3">
            <div class="min-w-0">
              <p class="flex items-center gap-2 font-medium">
                <span class="size-3 shrink-0 rounded-full" [style.background]="task.color" aria-hidden="true"></span>
                <span [class.line-through]="isDone(task)"><span class="muted mr-1 font-mono text-xs font-normal">{{ taskLabel(task.id) }}</span>{{ task.name }}</span>
                @if (isDone(task)) { <span class="rounded-full bg-surface-2 px-2 py-0.5 text-xs font-normal text-ink-2">✓ Completed</span> }
              </p>
              @if (task.description) { <p class="text-sm text-ink-2">{{ task.description }}</p> }
              <app-tag-list [tags]="task.tags" />
              @if (task.assignee; as assignee) { <p class="muted text-xs">Assigned to {{ displayName(assignee) }}</p> }
            </div>
            @if (editable()) {
              <div class="flex shrink-0 gap-1">
                <button class="btn-secondary" type="button" (click)="editingTaskId.set(task.id)">Edit</button>
                <button class="btn-danger" type="button" (click)="removeTask(task)">Delete</button>
              </div>
            }
          </div>
          <div class="mt-3 space-y-2">
            <app-progress-bar [value]="task.progress" [color]="task.color" [label]="'Progress of ' + task.name" />
            @if (editable()) {
              <input
                type="range" min="0" max="100" step="5"
                class="w-full accent-accent"
                [value]="task.progress"
                [attr.aria-label]="'Set progress of ' + task.name"
                (change)="setProgress(task, $event)"
              />
            }
          </div>
        }
      </ng-template>
    } @else if (loading()) {
      <p class="mt-4 muted">Loading…</p>
    }
  `,
})
export class UseCaseDetailPage implements OnInit {
  /** Bound from the route parameter. */
  readonly id = input.required<string>();

  private readonly useCases = inject(UseCasesApi);
  private readonly taskApi = inject(TasksApi);
  private readonly projects = inject(ProjectsApi);
  private readonly membersApi = inject(MembersApi);
  private readonly router = inject(Router);
  private readonly newTaskForm = viewChild('newTask', { read: TaskForm });

  protected readonly useCase = signal<UseCase | null>(null);
  /** The user's role in the use case's project. Until it is known, nothing can be changed. */
  private readonly role = signal<ProjectRole | null>(null);
  protected readonly editable = computed(() => canEdit(this.role()));
  protected readonly tasks = signal<Task[]>([]);
  protected readonly tagFilter = signal<string | null>(null);
  /** The project's members: who tasks can be assigned to, and who the list can be narrowed to. */
  protected readonly members = signal<Member[]>([]);
  /** '' shows everyone's tasks, UNASSIGNED the tasks of nobody, otherwise a user id. */
  protected readonly assigneeFilter = signal('');
  protected readonly UNASSIGNED = '-';
  protected readonly displayName = displayName;
  protected readonly taskTags = computed(() => allTags(this.tasks()));
  /** The tag filter only narrows the lists: progress and the hill chart keep counting every task. */
  private readonly shown = computed(() => {
    const who = this.assigneeFilter();
    return withTag(this.tasks(), this.tagFilter()).filter(
      (t) => who === '' || (who === this.UNASSIGNED ? t.assignee === null : t.assignee?.id === who),
    );
  });
  protected readonly pending = computed(() => this.shown().filter((t) => !isCompleted(t)));
  protected readonly completed = computed(() => this.shown().filter(isCompleted));
  protected readonly doneCount = computed(() => this.tasks().filter(isCompleted).length);
  protected readonly overall = computed(() => averageProgress(this.tasks()));
  protected readonly useCaseLabel = useCaseLabel;
  protected readonly taskLabel = taskLabel;
  protected readonly isDone = isCompleted;
  protected readonly groups = computed(() => {
    const u = this.useCase();
    return u ? { [u.id]: u.name } : {};
  });
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly editing = signal(false);
  protected readonly editingTaskId = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);

  ngOnInit() {
    const id = Number(this.id());
    forkJoin({ useCase: this.useCases.get(id), tasks: this.taskApi.listByUseCase(id) }).subscribe({
      next: ({ useCase, tasks }) => {
        this.useCase.set(useCase);
        this.tasks.set(tasks);
        this.loading.set(false);
        this.loadRole(useCase.projectId);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  private loadRole(projectId: number) {
    this.projects.get(projectId).subscribe({
      next: (project) => this.role.set(project.role),
      error: (e) => this.error.set(errorMessage(e)),
    });
    this.membersApi.list(projectId).subscribe({
      next: (members) => this.members.set(members),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected saveUseCase(input: UseCaseInput) {
    this.run(this.useCases.update(this.useCase()!.id, input), (updated) => {
      this.useCase.set(updated);
      this.editing.set(false);
    });
  }

  protected removeUseCase(useCase: UseCase) {
    if (!confirm(`Delete "${useCase.name}" and its tasks?`)) {
      return;
    }
    this.run(this.useCases.delete(useCase.id), () => this.router.navigate(['/projects', useCase.projectId, 'use-cases']));
  }

  protected addTask(input: TaskInput) {
    this.run(this.taskApi.create(this.useCase()!.id, input), (created) => {
      this.tasks.update((all) => [...all, created]);
      this.newTaskForm()?.reset();
    });
  }

  protected saveTask(task: Task, input: TaskInput) {
    this.run(this.taskApi.update(task.id, input), (updated) => {
      this.tasks.update((all) => all.map((t) => (t.id === updated.id ? updated : t)));
      this.editingTaskId.set(null);
    });
  }

  protected replaceTask(updated: Task) {
    this.tasks.update((all) => all.map((t) => (t.id === updated.id ? updated : t)));
  }

  protected setProgress(task: Task, event: Event) {
    const input = event.target as HTMLInputElement;
    this.error.set(null);
    this.taskApi.updateProgress(task.id, Number(input.value)).subscribe({
      next: (updated) => this.replaceTask(updated),
      error: (e) => {
        input.value = String(task.progress);
        this.error.set(errorMessage(e));
      },
    });
  }

  protected removeTask(task: Task) {
    if (!confirm(`Delete task "${task.name}"?`)) {
      return;
    }
    this.run(this.taskApi.delete(task.id), () => this.tasks.update((all) => all.filter((t) => t.id !== task.id)));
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
