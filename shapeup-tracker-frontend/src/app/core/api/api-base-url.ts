import { InjectionToken } from '@angular/core';

/** Root URL of the backend, without a trailing slash. Provided in app.config.ts. */
export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL');
