import { Component, input } from '@angular/core';
import { HillPoint, readableInk } from './hill-chart';

/** Numbered key for the hill chart: identity is never colour alone. */
@Component({
  selector: 'app-hill-legend',
  template: `
    <ul class="mt-3 grid gap-x-6 gap-y-1 text-sm sm:grid-cols-2">
      @for (point of points(); track point.id; let i = $index) {
        <li class="flex items-center gap-2 text-ink-2">
          <span class="inline-flex size-5 shrink-0 items-center justify-center rounded-full text-[11px] font-semibold"
            [style.background]="point.color" [style.color]="ink(point.color)">{{ i + 1 }}</span>
          <span class="truncate" [class.line-through]="point.position === 100">{{ point.label }}</span>
          <span class="muted ml-auto shrink-0 text-xs">{{ point.position === 100 ? '✓ done' : point.position + '%' }}</span>
        </li>
      }
    </ul>
  `,
})
export class HillLegend {
  readonly points = input.required<HillPoint[]>();
  protected readonly ink = readableInk;
}
