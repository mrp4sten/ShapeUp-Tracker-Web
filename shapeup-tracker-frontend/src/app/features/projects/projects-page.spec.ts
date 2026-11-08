import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { ProjectsApi } from '../../core/api/projects.api';
import { InMemoryProjectsApi, apiError } from '../../core/testing/in-memory-apis';
import { ProjectsPage } from './projects-page';

describe('ProjectsPage', () => {
  let api: InMemoryProjectsApi;
  let fixture: ComponentFixture<ProjectsPage>;
  const el = () => fixture.nativeElement as HTMLElement;

  async function render() {
    fixture = TestBed.createComponent(ProjectsPage);
    await fixture.whenStable();
  }

  beforeEach(() => {
    api = new InMemoryProjectsApi();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: ProjectsApi, useValue: api }],
    });
  });

  it('shows an empty state', async () => {
    await render();
    expect(el().textContent).toContain('No projects yet');
  });

  it('lists the projects it loads', async () => {
    api.create({ name: 'Billing', appetiteWeeks: 4 }).subscribe();
    await render();

    expect(el().textContent).toContain('Billing');
    expect(el().textContent).toContain('4 weeks');
  });

  it('creates a project from the form and clears it', async () => {
    await render();
    const name = el().querySelector<HTMLInputElement>('[formControlName=name]')!;
    name.value = 'Search';
    name.dispatchEvent(new Event('input'));
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(api.projects.map((p) => p.name)).toEqual(['Search']);
    expect(el().textContent).toContain('Search');
    expect(name.value).toBe('');
  });

  it('shows the backend error when loading fails', async () => {
    api.failNext = apiError('Database is down', 500);
    await render();

    expect(el().querySelector('[role=alert]')?.textContent).toContain('Database is down');
  });

  it('deletes after confirmation only', async () => {
    api.create({ name: 'Billing', appetiteWeeks: 4 }).subscribe();
    await render();
    const confirmSpy = vi.spyOn(window, 'confirm');
    const deleteButton = () => el().querySelector<HTMLButtonElement>('button.btn-danger')!;

    confirmSpy.mockReturnValue(false);
    deleteButton().click();
    await fixture.whenStable();
    expect(api.projects).toHaveLength(1);

    confirmSpy.mockReturnValue(true);
    deleteButton().click();
    await fixture.whenStable();
    expect(api.projects).toHaveLength(0);
    expect(el().textContent).toContain('No projects yet');
  });
});
