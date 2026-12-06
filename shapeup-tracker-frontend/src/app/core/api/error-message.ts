import { HttpErrorResponse } from '@angular/common/http';

/** Turns any failed request into text for the user. The backend sends `{ "message": "..." }`. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Cannot reach the server. Is the backend running?';
    }
    const message = (error.error as { message?: unknown } | null)?.message;
    if (typeof message === 'string' && message.length > 0) {
      return message;
    }
  }
  return 'Something went wrong. Please try again.';
}

/** Like errorMessage, for downloads: there the error body arrives as a Blob that holds the JSON. */
export async function blobErrorMessage(error: unknown): Promise<string> {
  if (error instanceof HttpErrorResponse && error.error instanceof Blob) {
    try {
      const body: unknown = JSON.parse(await error.error.text());
      return errorMessage(new HttpErrorResponse({ status: error.status, error: body }));
    } catch {
      return errorMessage(null);
    }
  }
  return errorMessage(error);
}
