import { Component, input } from '@angular/core';

@Component({
  selector: 'app-alert',
  template: `<p role="alert" class="rounded-md border border-danger/40 bg-danger/10 px-3 py-2 text-sm text-danger">
    {{ message() }}
  </p>`,
})
export class Alert {
  readonly message = input.required<string>();
}
