import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AdrsApi } from '../../core/api/adrs.api';
import { InMemoryAdrsApi, apiError, sampleAdrInput } from '../../core/testing/in-memory-apis';
import { AdrSection } from './adr-section';

describe('AdrSection', () => {
  let adrs: InMemoryAdrsApi;
  let fixture: ComponentFixture<AdrSection>;
  const el = () => fixture.nativeElement as HTMLElement;

  async function render() {
    fixture = TestBed.createComponent(AdrSection);
    fixture.componentRef.setInput('projectId', 1);
    await fixture.whenStable();
  }

  beforeEach(() => {
    adrs = new InMemoryAdrsApi();
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: AdrsApi, useValue: adrs }] });
  });

  it('lists the decisions with their number and status', async () => {
    adrs.create(1, sampleAdrInput).subscribe();
    await render();

    expect(el().textContent).toContain('ADR-001');
    expect(el().textContent).toContain('Use Keycloak');
    expect(el().textContent).toContain('Accepted');
  });

  it('adds a decision', async () => {
    await render();
    [...el().querySelectorAll('button')].find((b) => b.textContent === 'Add ADR')!.click();
    await fixture.whenStable();

    for (const control of ['title', 'context', 'decision', 'consequences'] as const) {
      const field = el().querySelector<HTMLInputElement>(`[formControlName=${control}]`)!;
      field.value = sampleAdrInput[control];
      field.dispatchEvent(new Event('input'));
    }
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(adrs.adrs[0]).toMatchObject({ projectId: 1, title: 'Use Keycloak', status: 'PROPOSED', supersededById: null });
    expect(adrs.adrs[0].decidedOn).toMatch(/^\d{4}-\d{2}-\d{2}$/);
    expect(el().textContent).toContain('ADR-001');
  });

  it('shows why the list could not be loaded', async () => {
    adrs.failNext = apiError('Boom', 500);
    await render();

    expect(el().querySelector('[role=alert]')?.textContent).toContain('Boom');
  });
});
