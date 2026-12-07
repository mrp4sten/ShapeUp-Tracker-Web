import { HttpErrorResponse } from '@angular/common/http';
import { blobErrorMessage, errorMessage } from './error-message';

describe('errorMessage', () => {
  it('uses the message sent by the backend', () => {
    const error = new HttpErrorResponse({ status: 404, error: { message: 'Project 42 not found' } });
    expect(errorMessage(error)).toBe('Project 42 not found');
  });

  it('explains when the server cannot be reached', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('Cannot reach the server');
  });

  it('falls back to a generic message', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 500, error: 'boom' }))).toContain('Something went wrong');
    expect(errorMessage(new Error('x'))).toContain('Something went wrong');
  });

  it('reads the message of a failed download', async () => {
    const error = new HttpErrorResponse({ status: 503, error: new Blob(['{"message":"No PDF today"}']) });

    expect(await blobErrorMessage(error)).toBe('No PDF today');
  });
});
