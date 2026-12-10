import { ComponentFixture, TestBed } from '@angular/core/testing';
import { vi } from 'vitest';
import { MembersApi } from '../../core/api/members.api';
import { Auth } from '../../core/auth/auth';
import { ProjectRole } from '../../core/models/project';
import { InMemoryMembersApi, apiError } from '../../core/testing/in-memory-apis';
import { InMemoryAuth } from '../../core/testing/in-memory-auth';
import { MemberSection } from './member-section';

describe('MemberSection', () => {
  let api: InMemoryMembersApi;
  let fixture: ComponentFixture<MemberSection>;
  const el = () => fixture.nativeElement as HTMLElement;
  const button = (label: string) => [...el().querySelectorAll('button')].find((b) => b.textContent?.trim() === label);

  async function render(role: ProjectRole) {
    fixture = TestBed.createComponent(MemberSection);
    fixture.componentRef.setInput('projectId', 1);
    fixture.componentRef.setInput('role', role);
    await fixture.whenStable();
  }

  function type(selector: string, value: string) {
    const field = el().querySelector<HTMLInputElement | HTMLSelectElement>(selector)!;
    field.value = value;
    field.dispatchEvent(new Event(field instanceof HTMLSelectElement ? 'change' : 'input'));
  }

  beforeEach(() => {
    api = new InMemoryMembersApi();
    // The signed-in user (InMemoryAuth) is user-1
    api.members[1] = [
      { user: { id: 'user-1', email: 'ana@example.com', name: 'Ana Pérez' }, role: 'OWNER' },
      { user: { id: 'user-2', email: 'bob@example.com', name: 'Bob' }, role: 'VIEWER' },
    ];
    api.knownUsers['carla@example.com'] = { id: 'user-3', name: 'Carla' };
    TestBed.configureTestingModule({
      providers: [
        { provide: MembersApi, useValue: api },
        { provide: Auth, useValue: new InMemoryAuth() },
      ],
    });
  });

  it('lets owners add someone who has signed in', async () => {
    await render('OWNER');
    type('[formControlName=email]', 'Carla@example.com');
    type('[formControlName=role]', 'VIEWER');
    fixture.detectChanges();
    button('Add member')!.click();
    await fixture.whenStable();

    expect(el().textContent).toContain('Carla');
    expect(api.members[1].map((m) => m.role)).toEqual(['OWNER', 'VIEWER', 'VIEWER']);
  });

  it('explains why someone cannot be added', async () => {
    await render('OWNER');
    type('[formControlName=email]', 'ghost@example.com');
    fixture.detectChanges();
    button('Add member')!.click();
    await fixture.whenStable();

    expect(el().textContent).toContain('has signed in yet');
  });

  it('changes a role and puts the select back when the backend refuses', async () => {
    await render('OWNER');
    const bobRole = el().querySelector<HTMLSelectElement>('select[aria-label="Role of Bob"]')!;
    expect(bobRole.value).toBe('VIEWER');

    bobRole.value = 'EDITOR';
    bobRole.dispatchEvent(new Event('change'));
    await fixture.whenStable();
    expect(api.members[1][1].role).toBe('EDITOR');

    api.failNext = apiError('A project needs at least one owner.', 409);
    const anaRole = el().querySelector<HTMLSelectElement>('select[aria-label="Role of Ana Pérez"]')!;
    anaRole.value = 'VIEWER';
    anaRole.dispatchEvent(new Event('change'));
    await fixture.whenStable();

    expect(anaRole.value).toBe('OWNER');
    expect(el().textContent).toContain('at least one owner');
  });

  it('shows non-owners the list and only a way to leave', async () => {
    await render('VIEWER');

    expect(el().querySelector('form')).toBeNull();
    expect(el().querySelector('select')).toBeNull();
    expect(button('Remove')).toBeUndefined();
    expect(button('Leave')).toBeDefined();
    expect(el().textContent).toContain('(you)');
  });

  it('tells the page when the user left', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await render('VIEWER');
    const left = vi.fn();
    fixture.componentInstance.left.subscribe(left);

    button('Leave')!.click();
    await fixture.whenStable();

    expect(left).toHaveBeenCalled();
    expect(api.members[1].map((m) => m.user.id)).toEqual(['user-2']);
  });
});
