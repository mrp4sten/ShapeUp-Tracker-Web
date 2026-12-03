import Keycloak from 'keycloak-js';
import type { AuthConfig } from './auth-config';

export interface CurrentUser {
  /** Stable Keycloak id (the token's `sub`). */
  id: string;
  username: string;
  name: string;
}

/**
 * What the UI needs to know about who is signed in. Components and the interceptor depend on this
 * abstraction, so tests do not need a Keycloak server.
 */
export abstract class Auth {
  /** Signs in (redirecting to the login page if needed). Resolves once there is a user. */
  abstract init(): Promise<void>;
  abstract get user(): CurrentUser;
  /** A valid access token, refreshed first when it is about to expire. */
  abstract token(): Promise<string>;
  abstract logout(): Promise<void>;
}

/** Built by a factory in app.config.ts, since it needs the config rather than injected services. */
export class KeycloakAuth extends Auth {
  private readonly keycloak: Keycloak;

  constructor(config: AuthConfig) {
    super();
    this.keycloak = new Keycloak(config);
  }

  async init(): Promise<void> {
    // Everything in this app needs a user, so the visitor goes straight to the login page
    await this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  get user(): CurrentUser {
    const claims = this.keycloak.tokenParsed ?? {};
    const username = (claims['preferred_username'] as string | undefined) ?? '';
    return {
      id: this.keycloak.subject ?? '',
      username,
      name: (claims['name'] as string | undefined) || username,
    };
  }

  async token(): Promise<string> {
    // Renews the token only when it expires within 30 seconds
    await this.keycloak.updateToken(30);
    return this.keycloak.token ?? '';
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
