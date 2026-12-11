import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { HttpAdrsApi } from './adrs.api';
import { API_BASE_URL } from './api-base-url';
import { HttpProjectsApi } from './projects.api';
import { HttpTasksApi } from './tasks.api';
import { HttpUseCasesApi } from './use-cases.api';

const BASE = 'http://api.test';

describe('HTTP API adapters', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_BASE_URL, useValue: BASE },
        HttpProjectsApi,
        HttpUseCasesApi,
        HttpTasksApi,
        HttpAdrsApi,
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function expectCall(method: string, path: string, body?: unknown) {
    const req = http.expectOne(`${BASE}${path}`);
    expect(req.request.method).toBe(method);
    if (body !== undefined) {
      expect(req.request.body).toEqual(body);
    }
    req.flush(null);
  }

  it('ADRs', () => {
    const api = TestBed.inject(HttpAdrsApi);

    api.listByProject(1).subscribe();
    expectCall('GET', '/projects/1/adrs');
    api.get(2).subscribe();
    expectCall('GET', '/adrs/2');
    api.delete(2).subscribe();
    expectCall('DELETE', '/adrs/2');
  });

  it('projects', () => {
    const api = TestBed.inject(HttpProjectsApi);
    const input = { name: 'Billing', appetiteWeeks: 4 };

    api.list().subscribe();
    expectCall('GET', '/projects');
    api.get(1).subscribe();
    expectCall('GET', '/projects/1');
    api.create(input).subscribe();
    expectCall('POST', '/projects', input);
    api.update(1, input).subscribe();
    expectCall('PUT', '/projects/1', input);
    api.delete(1).subscribe();
    expectCall('DELETE', '/projects/1');
    api.export(1, 'pdf').subscribe();
    expectCall('GET', '/projects/1/export/pdf');
    api.export(1, 'latex').subscribe();
    expectCall('GET', '/projects/1/export/latex');
  });

  it('use cases', () => {
    const api = TestBed.inject(HttpUseCasesApi);
    const input = {
      name: 'Pay',
      actors: 'Customer',
      scope: 'Billing',
      level: 'User goal',
      flowPreconditions: 'pre',
      flowPostconditions: 'post',
      flowBriefCourseAction: 'flow',
      effortTimeHours: 8, tags: [],
    };

    api.listByProject(2).subscribe();
    expectCall('GET', '/projects/2/use-cases');
    api.get(3).subscribe();
    expectCall('GET', '/use-cases/3');
    api.create(2, input).subscribe();
    expectCall('POST', '/projects/2/use-cases', input);
    api.update(3, input).subscribe();
    expectCall('PUT', '/use-cases/3', input);
    api.delete(3).subscribe();
    expectCall('DELETE', '/use-cases/3');
  });

  it('tasks', () => {
    const api = TestBed.inject(HttpTasksApi);
    const input = { name: 'Build form', description: null, assigneeId: 'ana-id' };

    api.listByUseCase(3).subscribe();
    expectCall('GET', '/use-cases/3/tasks');
    api.create(3, input).subscribe();
    expectCall('POST', '/use-cases/3/tasks', input);
    api.update(4, input).subscribe();
    expectCall('PUT', '/tasks/4', input);
    api.updateProgress(4, 60).subscribe();
    expectCall('PUT', '/tasks/4/progress', { progress: 60 });
    api.delete(4).subscribe();
    expectCall('DELETE', '/tasks/4');
  });
});
