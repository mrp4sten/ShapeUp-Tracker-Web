import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { parseMarkdown } from './markdown';

/** Shows text written with {@link parseMarkdown}'s subset. It is only interpolated, never treated as HTML. */
@Component({
  selector: 'app-markdown-text',
  imports: [NgTemplateOutlet],
  host: { class: 'block space-y-2' },
  template: `
    <ng-container *ngTemplateOutlet="list; context: { $implicit: blocks() }" />

    <ng-template #list let-items>
      @for (block of items; track $index) {
        @switch (block.kind) {
          @case ('heading') {
            @switch (block.level) {
              @case (1) { <h3 class="pt-1 text-lg font-semibold text-ink">{{ block.text }}</h3> }
              @case (2) { <h4 class="pt-1 text-base font-semibold text-ink">{{ block.text }}</h4> }
              @default { <h5 class="font-semibold text-ink">{{ block.text }}</h5> }
            }
          }
          @case ('list') {
            @if (block.ordered) {
              <ol class="list-decimal space-y-1 pl-5" [attr.start]="block.start">
                @for (item of block.items; track $index) {
                  <li>{{ item.text }}<ng-container *ngTemplateOutlet="list; context: { $implicit: item.children }" /></li>
                }
              </ol>
            } @else {
              <ul class="list-disc space-y-1 pl-5">
                @for (item of block.items; track $index) {
                  <li>{{ item.text }}<ng-container *ngTemplateOutlet="list; context: { $implicit: item.children }" /></li>
                }
              </ul>
            }
          }
          @default {
            <p>{{ block.text }}</p>
          }
        }
      }
    </ng-template>
  `,
})
export class MarkdownText {
  readonly text = input.required<string>();

  protected readonly blocks = computed(() => parseMarkdown(this.text()));
}
