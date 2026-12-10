import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { AdrsApi } from '../../core/api/adrs.api';
import { ProjectsApi } from '../../core/api/projects.api';
import { InMemoryAdrsApi, InMemoryProjectsApi, sampleAdrInput } from '../../core/testing/in-memory-apis';
import { AdrDetailPage } from './adr-detail-page';

describe('AdrDetailPage', () => {
  let adrs: InMemoryAdrsApi;
  let projects: InMemoryProjectsApi;
  let fixture: ComponentFixture<AdrDetailPage>;
  const el = () => fixture.nativeElement as HTMLElement;
  const button = (label: string) => [...el().querySelectorAll('button')].find((b) => b.textContent === label)!;

  async function render(id: string) {
    fixture = TestBed.createComponent(AdrDetailPage);
    fixture.componentRef.setInput('id', id);
    await fixture.whenStable();
  }

  beforeEach(() => {
    adrs = new InMemoryAdrsApi();
    adrs.create(1, { ...sampleAdrInput, title: 'Sessions', status: 'SUPERSEDED', supersededById: 2 }).subscribe();
    adrs.create(1, { ...sampleAdrInput, title: 'Tokens' }).subscribe();
    projects = new InMemoryProjectsApi();
    projects.seed(1, 'OWNER');
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AdrsApi, useValue: adrs }, { provide: ProjectsApi, useValue: projects }],
    });
  });

  it('hides editing from viewers', async () => {
    projects.projects = [];
    projects.seed(1, 'VIEWER');
    await render('2');

    expect(el().querySelector('h1')?.textContent).toContain('Tokens');
    expect(button('Edit')).toBeUndefined();
    expect(button('Delete')).toBeUndefined();
  });

  it('links to the replacement and reloads when the id changes', async () => {
    await render('1');
    expect(el().textContent).toContain('Superseded by');
    expect(el().textContent).toContain('ADR-002: Tokens');

    fixture.componentRef.setInput('id', '2');
    await fixture.whenStable();

    expect(el().querySelector('h1')?.textContent).toContain('Tokens');
  });

  it('keeps the replacement selected when editing, and drops it with another status', async () => {
    await render('1');
    button('Edit').click();
    await fixture.whenStable();

    const selects = el().querySelectorAll('select');
    expect(selects[1].selectedOptions[0].textContent).toContain('ADR-002');

    selects[0].value = 'DEPRECATED';
    selects[0].dispatchEvent(new Event('change'));
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(adrs.adrs[0]).toMatchObject({ status: 'DEPRECATED', supersededById: null });
  });

  it('deletes the decision and goes back to the project', async () => {
    await render('2');
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    button('Delete').click();
    await fixture.whenStable();

    expect(adrs.adrs).toHaveLength(1);
    expect(navigate).toHaveBeenCalledWith(['/projects', 1, 'adrs']);
  });
});
