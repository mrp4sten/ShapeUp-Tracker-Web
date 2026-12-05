import { Auth, CurrentUser } from '../auth/auth';

/** Test double: always signed in as a fixed user. */
export class InMemoryAuth extends Auth {
  loggedOut = false;

  constructor(
    private readonly current: CurrentUser = { id: 'user-1', username: 'ana', name: 'Ana Pérez' },
    private readonly accessToken = 'test-token',
  ) {
    super();
  }

  async init(): Promise<void> {}

  get user(): CurrentUser {
    return this.current;
  }

  async token(): Promise<string> {
    return this.accessToken;
  }

  async logout(): Promise<void> {
    this.loggedOut = true;
  }
}
