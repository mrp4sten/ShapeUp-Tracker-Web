import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { Auth } from './core/auth/auth';
import { InMemoryAuth } from './core/testing/in-memory-auth';

describe('App', () => {
  it('renders the shell with a link home', async () => {
    const auth = new InMemoryAuth();
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: Auth, useValue: auth }] });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Shape Up Tracker');
  });

  it('shows who is signed in and signs out', async () => {
    const auth = new InMemoryAuth();
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: Auth, useValue: auth }] });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;

    expect(root.querySelector('[data-testid="user-name"]')?.textContent).toContain('Ana Pérez');

    (Array.from(root.querySelectorAll('button')).find((b) => b.textContent?.includes('Sign out')) as HTMLButtonElement).click();
    expect(auth.loggedOut).toBe(true);
  });
});
