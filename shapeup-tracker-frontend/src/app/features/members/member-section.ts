import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { Auth } from '../../core/auth/auth';
import { errorMessage } from '../../core/api/error-message';
import { MembersApi } from '../../core/api/members.api';
import { Member, displayName } from '../../core/models/member';
import { ProjectRole, ROLES, canManage, roleLabel } from '../../core/models/project';
import { Alert } from '../../shared/alert';

/**
 * Who belongs to a project. Everyone sees the list and can leave; only owners add people, change roles and
 * remove others. The backend checks all of this again: hiding a button is convenience, not security.
 */
@Component({
  selector: 'app-member-section',
  imports: [ReactiveFormsModule, Alert],
  template: `
    <div class="mb-3">
      <h2 class="text-lg font-semibold">Members</h2>
      <ul class="muted mt-1 text-sm">
        @for (role of roles; track role.value) {
          <li><span class="font-medium text-ink-2">{{ role.label }}:</span> {{ role.description }}</li>
        }
      </ul>
    </div>

    @if (error(); as message) {
      <div class="mb-3"><app-alert [message]="message" /></div>
    }

    @if (manager()) {
      <form class="card mb-4 flex flex-wrap items-end gap-3" [formGroup]="form" (ngSubmit)="add()">
        <label class="min-w-56 flex-1">
          <span class="label">Email</span>
          <input class="input" type="email" formControlName="email" maxlength="254" placeholder="ana@example.com" />
        </label>
        <label>
          <span class="label">Role</span>
          <select class="input" formControlName="role">
            @for (role of roles; track role.value) {
              <option [value]="role.value">{{ role.label }}</option>
            }
          </select>
        </label>
        <button class="btn-primary" type="submit" [disabled]="busy() || form.invalid">Add member</button>
        <p class="muted w-full text-xs">The person must have signed in to Shape Up Tracker at least once.</p>
      </form>
    }

    <ul class="card divide-y divide-line py-0">
      @for (member of members(); track member.user.id) {
        <li class="flex flex-wrap items-center gap-3 py-3">
          <div class="min-w-0 flex-1">
            <p class="font-medium">
              {{ name(member) }}
              @if (isMe(member)) { <span class="muted text-xs font-normal">(you)</span> }
            </p>
            @if (member.user.email) { <p class="muted text-xs">{{ member.user.email }}</p> }
          </div>
          @if (manager()) {
            <!-- [selected] per option, not [value] on the select: the options do not exist yet when [value] is set -->
            <select
              class="input w-auto"
              [attr.aria-label]="'Role of ' + name(member)"
              [disabled]="busy()"
              (change)="changeRole(member, $event)"
            >
              @for (role of roles; track role.value) {
                <option [value]="role.value" [selected]="role.value === member.role">{{ role.label }}</option>
              }
            </select>
          } @else {
            <span class="rounded-full bg-surface-2 px-2 py-0.5 text-xs text-ink-2">{{ label(member.role) }}</span>
          }
          @if (isMe(member)) {
            <button class="btn-secondary" type="button" [disabled]="busy()" (click)="remove(member)">Leave</button>
          } @else if (manager()) {
            <button class="btn-danger" type="button" [disabled]="busy()" (click)="remove(member)">Remove</button>
          }
        </li>
      }
    </ul>
  `,
})
export class MemberSection implements OnInit {
  readonly projectId = input.required<number>();
  /** The signed-in user's role in the project. */
  readonly role = input.required<ProjectRole>();
  /** Fires after the signed-in user left the project, which they can no longer see. */
  readonly left = output<void>();

  private readonly api = inject(MembersApi);
  private readonly me = inject(Auth).user.id;

  protected readonly roles = ROLES;
  protected readonly label = roleLabel;
  protected readonly name = (member: Member) => displayName(member.user);
  protected readonly manager = computed(() => canManage(this.role()));
  protected readonly members = signal<Member[]>([]);
  protected readonly busy = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    role: ['EDITOR' as ProjectRole, Validators.required],
  });

  ngOnInit() {
    this.api.list(this.projectId()).subscribe({
      next: (members) => this.members.set(members),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected isMe(member: Member) {
    return member.user.id === this.me;
  }

  protected add() {
    const { email, role } = this.form.getRawValue();
    this.run(this.api.add(this.projectId(), email.trim(), role), (added) => {
      this.members.update((all) => [...all, added]);
      this.form.reset({ email: '', role });
    });
  }

  protected changeRole(member: Member, event: Event) {
    const select = event.target as HTMLSelectElement;
    this.run(
      this.api.changeRole(this.projectId(), member.user.id, select.value as ProjectRole),
      (changed) => this.members.update((all) => all.map((m) => (m.user.id === changed.user.id ? changed : m))),
      // A refused change (e.g. the last owner stepping down) puts the select back
      () => (select.value = member.role),
    );
  }

  protected remove(member: Member) {
    const leaving = this.isMe(member);
    const question = leaving
      ? 'Leave this project? You will no longer see it.'
      : `Remove ${this.name(member)} from this project?`;
    if (!confirm(question)) {
      return;
    }
    this.run(this.api.remove(this.projectId(), member.user.id), () => {
      if (leaving) {
        this.left.emit();
      } else {
        this.members.update((all) => all.filter((m) => m.user.id !== member.user.id));
      }
    });
  }

  private run<T>(request: Observable<T>, onSuccess: (value: T) => void, onError?: () => void) {
    this.busy.set(true);
    this.error.set(null);
    request.subscribe({
      next: (value) => {
        onSuccess(value);
        this.busy.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        onError?.();
        this.busy.set(false);
      },
    });
  }
}
