/** Keycloak used by `ng serve`. The realm is imported from keycloak/shapeup-realm.json. */
export const DEFAULT_AUTH_CONFIG = {
  url: 'http://localhost:8180',
  realm: 'shapeup',
  clientId: 'shapeup-frontend',
};

export type AuthConfig = typeof DEFAULT_AUTH_CONFIG;
