import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_BASE_URL } from '../api/api-base-url';
import { InMemoryAuth } from '../testing/in-memory-auth';
import { Auth } from './auth';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: API_BASE_URL, useValue: 'http://api.test' },
        { provide: Auth, useValue: new InMemoryAuth() },
      ],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  it('sends the bearer token to the backend', async () => {
    http.get('http://api.test/projects').subscribe();
    await Promise.resolve();
    await Promise.resolve();

    const request = controller.expectOne('http://api.test/projects');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush([]);
  });

  it('never sends the token to other hosts', () => {
    http.get('http://other.test/data').subscribe();

    const request = controller.expectOne('http://other.test/data');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});
  });
});
