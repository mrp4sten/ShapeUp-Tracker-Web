import { Component, computed, input } from '@angular/core';

/** Horizontal progress bar (0–100) with an optional percentage label. */
@Component({
  selector: 'app-progress-bar',
  template: `
    <div class="flex items-center gap-3">
      <div
        class="h-2 flex-1 overflow-hidden rounded-full bg-surface-2"
        role="progressbar"
        [attr.aria-label]="label()"
        aria-valuemin="0"
        aria-valuemax="100"
        [attr.aria-valuenow]="clamped()"
      >
        <div class="h-full rounded-full transition-[width] duration-300" [style.width.%]="clamped()" [style.background]="color()"></div>
      </div>
      @if (showValue()) {
        <span class="w-10 shrink-0 text-right text-xs tabular-nums text-ink-2">{{ clamped() }}%</span>
      }
    </div>
  `,
})
export class ProgressBar {
  readonly value = input.required<number>();
  readonly label = input('Progress');
  readonly color = input('var(--color-accent)');
  readonly showValue = input(true);

  protected readonly clamped = computed(() => Math.min(100, Math.max(0, Math.round(this.value()))));
}
