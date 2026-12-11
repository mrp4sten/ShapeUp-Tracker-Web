import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { MembersApi } from '../../core/api/members.api';
import { ProjectsApi } from '../../core/api/projects.api';
import { TasksApi } from '../../core/api/tasks.api';
import { UseCasesApi } from '../../core/api/use-cases.api';
import {
  InMemoryMembersApi,
  InMemoryProjectsApi,
  InMemoryTasksApi,
  InMemoryUseCasesApi,
  apiError,
  sampleUseCaseInput,
} from '../../core/testing/in-memory-apis';
import { UseCaseDetailPage } from './use-case-detail-page';

describe('UseCaseDetailPage', () => {
  let useCases: InMemoryUseCasesApi;
  let tasks: InMemoryTasksApi;
  let projects: InMemoryProjectsApi;
  let members: InMemoryMembersApi;
  let fixture: ComponentFixture<UseCaseDetailPage>;
  const el = () => fixture.nativeElement as HTMLElement;
  const button = (text: string) => [...el().querySelectorAll('button')].find((b) => b.textContent === text)!;

  async function render() {
    fixture = TestBed.createComponent(UseCaseDetailPage);
    fixture.componentRef.setInput('id', '1');
    await fixture.whenStable();
  }

  function fill(control: string, value: string) {
    const field = el().querySelector<HTMLInputElement>(`[formControlName=${control}]`)!;
    field.value = value;
    field.dispatchEvent(new Event('input'));
  }

  beforeEach(() => {
    useCases = new InMemoryUseCasesApi();
    tasks = new InMemoryTasksApi();
    projects = new InMemoryProjectsApi();
    members = new InMemoryMembersApi();
    const ana = { id: 'ana-id', email: 'ana@example.com', name: 'Ana' };
    const bo = { id: 'bo-id', email: 'bo@example.com', name: 'Bo' };
    members.members[7] = [{ user: ana, role: 'OWNER' }, { user: bo, role: 'EDITOR' }];
    tasks.users = { 'ana-id': ana, 'bo-id': bo };
    useCases.create(7, sampleUseCaseInput).subscribe(); // gets id 1
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: UseCasesApi, useValue: useCases },
        { provide: TasksApi, useValue: tasks },
        { provide: ProjectsApi, useValue: projects },
        { provide: MembersApi, useValue: members },
      ],
    });
  });

  /** The use case's project, with the signed-in user's role in it. */
  function projectRole(role: 'OWNER' | 'EDITOR' | 'VIEWER') {
    projects.projects = [];
    projects.seed(7, role);
  }

  beforeEach(() => projectRole('EDITOR'));

  it('lets a viewer read but offers nothing to change', async () => {
    projectRole('VIEWER');
    tasks.create(1, { name: 'Build form' }).subscribe();
    await render();

    expect(el().textContent).toContain('Build form');
    expect(button('Edit')).toBeUndefined();
    expect(button('Delete')).toBeUndefined();
    expect(el().textContent).not.toContain('New task');
    expect(el().querySelector('input[type=range]')).toBeNull();
  });

  it('shows the use case and its tasks', async () => {
    tasks.create(1, { name: 'Build form', assigneeId: 'ana-id' }).subscribe();
    await render();

    expect(el().querySelector('h1')?.textContent).toContain('Pay an invoice');
    expect(el().textContent).toContain('Build form');
    expect(el().textContent).toContain('Assigned to Ana');
  });

  it('adds a task and clears the form', async () => {
    await render();
    fill('name', 'Write tests');
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(tasks.tasks).toMatchObject([{ useCaseId: 1, name: 'Write tests', description: null, assignee: null }]);
    expect(el().textContent).toContain('Write tests');
    expect(el().querySelector<HTMLInputElement>('[formControlName=name]')!.value).toBe('');
  });

  it('clears the new-task form, not an open edit form', async () => {
    tasks.create(1, { name: 'Existing' }).subscribe();
    await render();
    el().querySelector<HTMLButtonElement>('li button.btn-secondary')!.click();
    await fixture.whenStable();

    const forms = el().querySelectorAll('form');
    const newForm = forms[forms.length - 1];
    const field = newForm.querySelector<HTMLInputElement>('[formControlName=name]')!;
    field.value = 'Another';
    field.dispatchEvent(new Event('input'));
    newForm.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(el().querySelector<HTMLInputElement>('li [formControlName=name]')!.value).toBe('Existing');
    expect(el().querySelector<HTMLInputElement>('[formControlName=name]:not(li *)')?.value ?? '').toBe('');
  });

  it('does not send a blank task name', async () => {
    await render();
    fill('name', '   ');
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(tasks.tasks).toHaveLength(0);
    expect(el().textContent).toContain('Name is required');
  });

  it('edits a task', async () => {
    tasks.create(1, { name: 'Old' }).subscribe();
    await render();
    el().querySelector<HTMLButtonElement>('li button.btn-secondary')!.click();
    await fixture.whenStable();

    const form = el().querySelector('li form')!;
    const name = form.querySelector<HTMLInputElement>('[formControlName=name]')!;
    expect(name.value).toBe('Old');
    name.value = 'New';
    name.dispatchEvent(new Event('input'));
    form.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(tasks.tasks[0].name).toBe('New');
    expect(el().querySelector('li')?.textContent).toContain('New');
  });

  it('deletes a task after confirmation', async () => {
    tasks.create(1, { name: 'Doomed' }).subscribe();
    await render();
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    el().querySelector<HTMLButtonElement>('li button.btn-danger')!.click();
    await fixture.whenStable();

    expect(tasks.tasks).toHaveLength(0);
  });

  it('shows an error returned by the backend', async () => {
    await render();
    tasks.failNext = apiError('Use case 1 not found', 404);
    fill('name', 'Orphan');
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(el().querySelector('[role=alert]')?.textContent).toContain('Use case 1 not found');
  });

  describe('progress', () => {
    const section = (heading: string) =>
      [...el().querySelectorAll('h3')].find((h) => h.textContent!.includes(heading))?.parentElement;

    it('keeps completed tasks apart from the ones still in progress', async () => {
      tasks.create(1, { name: 'Open task' }).subscribe();
      tasks.create(1, { name: 'Finished task' }).subscribe();
      tasks.updateProgress(2, 100).subscribe();
      await render();

      expect(section('In progress')!.textContent).toContain('Open task');
      expect(section('In progress')!.textContent).not.toContain('Finished task');
      expect(section('Completed')!.textContent).toContain('Finished task');
      expect(section('Completed')!.textContent).toContain('Completed');
      expect(el().textContent).toContain('1 of 2 tasks completed');
    });

    it('has no completed section until a task is done', async () => {
      tasks.create(1, { name: 'Open task' }).subscribe();
      await render();

      expect(section('Completed')).toBeUndefined();
    });

    it('shows a progress bar per task and for the use case', async () => {
      tasks.create(1, { name: 'A' }).subscribe();
      tasks.create(1, { name: 'B' }).subscribe();
      tasks.updateProgress(1, 40).subscribe();
      await render();

      const values = [...el().querySelectorAll('[role=progressbar]')].map((b) => b.getAttribute('aria-valuenow'));
      expect(values).toContain('40');
      expect(values).toContain('20'); // use case average of 40 and 0
    });

    it('saves the progress through the API and moves a finished task to completed', async () => {
      tasks.create(1, { name: 'A' }).subscribe();
      await render();
      const slider = el().querySelector<HTMLInputElement>('input[type=range]')!;
      slider.value = '100';
      slider.dispatchEvent(new Event('change'));
      await fixture.whenStable();

      expect(tasks.tasks[0].progress).toBe(100);
      expect(section('Completed')!.textContent).toContain('A');
    });

    it('moves a task back to in progress when its progress drops below 100', async () => {
      tasks.create(1, { name: 'A' }).subscribe();
      tasks.updateProgress(1, 100).subscribe();
      await render();
      const slider = el().querySelector<HTMLInputElement>('input[type=range]')!;
      slider.value = '80';
      slider.dispatchEvent(new Event('change'));
      await fixture.whenStable();

      expect(section('In progress')!.textContent).toContain('A');
      expect(section('Completed')).toBeUndefined();
    });

    it('shows the error and restores the slider when saving fails', async () => {
      tasks.create(1, { name: 'A' }).subscribe();
      tasks.updateProgress(1, 30).subscribe();
      await render();
      const slider = el().querySelector<HTMLInputElement>('input[type=range]')!;
      slider.value = '90';
      tasks.failNext = apiError('Could not save', 500);
      slider.dispatchEvent(new Event('change'));
      await fixture.whenStable();

      expect(el().querySelector('[role=alert]')?.textContent).toContain('Could not save');
      expect(slider.value).toBe('30');
      expect(tasks.tasks[0].progress).toBe(30);
    });
  });

  it('assigns a new task to a member of the project', async () => {
    await render();
    fill('name', 'Write tests');
    const select = el().querySelector<HTMLSelectElement>('form [formControlName=assigneeId]')!;
    expect([...select.options].map((o) => o.textContent)).toEqual(['Unassigned', 'Ana', 'Bo']);
    select.value = 'bo-id';
    select.dispatchEvent(new Event('change'));
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(tasks.tasks[0].assignee?.id).toBe('bo-id');
    expect(el().textContent).toContain('Assigned to Bo');
  });

  it('narrows the tasks to one assignee or to the unassigned ones', async () => {
    tasks.create(1, { name: 'Ana task', assigneeId: 'ana-id' }).subscribe();
    tasks.create(1, { name: 'Bo task', assigneeId: 'bo-id' }).subscribe();
    tasks.create(1, { name: 'Free task' }).subscribe();
    await render();
    const filter = [...el().querySelectorAll('select')].find((s) => !s.closest('form'))!;
    const pick = async (value: string) => {
      filter.value = value;
      filter.dispatchEvent(new Event('change'));
      await fixture.whenStable();
      return [...el().querySelectorAll('li p.font-medium')].map((p) => p.textContent);
    };

    const onlyBo = await pick('bo-id');
    expect(onlyBo.join()).toContain('Bo task');
    expect(onlyBo.join()).not.toContain('Ana task');
    expect((await pick('-')).join()).not.toMatch(/Ana task|Bo task/);
    expect((await pick('')).length).toBe(3);
  });
});
