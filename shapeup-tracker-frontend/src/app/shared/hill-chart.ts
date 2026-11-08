import { Component, computed, input, output } from '@angular/core';

export interface HillPoint {
  id: number;
  label: string;
  /** What the point belongs to (e.g. its use case). */
  group: string;
  /** 0 = start of the uphill, 50 = the top, 100 = done. */
  position: number;
  /** Fill colour of the dot (#rrggbb). */
  color: string;
}

export interface HillMove {
  id: number;
  position: number;
}

const clamp = (value: number) => Math.min(100, Math.max(0, Math.round(value)));

/** Dark ink on light colours, white ink on dark ones, so the number stays readable. */
export function readableInk(hex: string): string {
  const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255);
  const lin = (c: number) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
  const luminance = 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
  return luminance > 0.35 ? '#121211' : '#ffffff';
}

const W = 800;
const H = 280;
const PAD_X = 30;
const BASE_Y = 230;
const HILL_H = 170;
const LANE_STEP = 22;

const xOf = (p: number) => PAD_X + (p / 100) * (W - 2 * PAD_X);
const yOf = (p: number) => BASE_Y - HILL_H * Math.sin((Math.PI * p) / 100);

/** Where a point is in the work: uphill is figuring it out, downhill is making it happen. */
export function phaseOf(position: number) {
  if (position >= 100) return 'Done';
  return position <= 50 ? 'Uphill · figuring it out' : 'Downhill · making it happen';
}

@Component({
  selector: 'app-hill-chart',
  template: `
    <svg #svg [attr.viewBox]="'0 0 ' + w + ' ' + h" class="block w-full touch-none select-none" role="group" aria-label="Hill chart">
      <path [attr.d]="areaPath" class="fill-surface-2" />
      <path [attr.d]="curvePath" fill="none" class="stroke-ink-3" stroke-width="2" />
      <line [attr.x1]="topX" [attr.x2]="topX" y1="40" [attr.y2]="baseY" class="stroke-line" stroke-dasharray="4 4" />
      <line [attr.x1]="padX" [attr.x2]="w - padX" [attr.y1]="baseY" [attr.y2]="baseY" class="stroke-line" />
      <text [attr.x]="padX" y="262" class="fill-ink-3 text-[13px]">Figuring things out</text>
      <text [attr.x]="w - padX" y="262" text-anchor="end" class="fill-ink-3 text-[13px]">Making it happen</text>

      @for (dot of dots(); track dot.id) {
        <g
          tabindex="0"
          role="slider"
          [attr.aria-label]="dot.label + ', ' + dot.group"
          aria-valuemin="0"
          aria-valuemax="100"
          [attr.aria-valuenow]="dot.position"
          [attr.aria-valuetext]="dot.position + '%, ' + dot.phase"
          [class.cursor-grab]="!readonly()"
          class="outline-none [&:focus-visible>circle]:stroke-ink"
          (pointerdown)="start($event, dot.id)"
          (pointermove)="drag($event, svg)"
          (pointerup)="end($event)"
          (pointercancel)="end($event)"
          (keydown)="key($event, dot.id, dot.position)"
        >
          <title>{{ dot.label }} — {{ dot.group }} · {{ dot.position }}% · {{ dot.phase }}</title>
          <circle [attr.cx]="dot.x" [attr.cy]="dot.y" r="15" fill="transparent" />
          <circle [attr.cx]="dot.x" [attr.cy]="dot.y" r="11" [attr.fill]="dot.color" class="stroke-surface" stroke-width="2" />
          <text [attr.x]="dot.x" [attr.y]="dot.y + 4" text-anchor="middle" [attr.fill]="dot.ink" class="pointer-events-none text-[11px] font-semibold">{{ dot.n }}</text>
        </g>
      }
    </svg>
    @if (points().length === 0) {
      <p class="muted -mt-24 mb-16 text-center text-sm">No tasks to place on the hill yet.</p>
    }
  `,
})
export class HillChart {
  readonly points = input.required<HillPoint[]>();
  readonly readonly = input(false);
  /** Fires continuously while a dot is dragged, so the page can preview the position. */
  readonly moved = output<HillMove>();
  /** Fires once when the user lets go (or presses a key): this is the value to save. */
  readonly committed = output<HillMove>();

  protected readonly w = W;
  protected readonly h = H;
  protected readonly padX = PAD_X;
  protected readonly baseY = BASE_Y;
  protected readonly topX = xOf(50);

  protected readonly curvePath = this.path(false);
  protected readonly areaPath = this.path(true);

  /** Points sit on the curve; points that would overlap stack upward in lanes. */
  protected readonly dots = computed(() => {
    const sorted = this.points().map((p, i) => ({ p, n: i + 1 })).sort((a, b) => a.p.position - b.p.position);
    const placed: { position: number; lane: number }[] = [];
    return sorted.map(({ p, n }) => {
      let lane = 0;
      while (placed.some((q) => q.lane === lane && Math.abs(q.position - p.position) < 3.5)) lane++;
      placed.push({ position: p.position, lane });
      return {
        id: p.id,
        n,
        label: p.label,
        group: p.group,
        position: p.position,
        phase: phaseOf(p.position),
        color: p.color,
        ink: readableInk(p.color),
        x: xOf(p.position),
        y: yOf(p.position) - 14 - lane * LANE_STEP,
      };
    });
  });

  private dragging: number | null = null;
  private dragPosition: number | null = null;

  protected start(event: PointerEvent, id: number) {
    if (this.readonly()) return;
    this.dragging = id;
    this.dragPosition = null;
    (event.currentTarget as Element).setPointerCapture(event.pointerId);
  }

  protected drag(event: PointerEvent, svg: Element) {
    if (this.dragging === null) return;
    const rect = svg.getBoundingClientRect();
    const x = ((event.clientX - rect.left) / rect.width) * W;
    this.dragPosition = clamp(((x - PAD_X) / (W - 2 * PAD_X)) * 100);
    this.moved.emit({ id: this.dragging, position: this.dragPosition });
  }

  protected end(event: PointerEvent) {
    if (this.dragging !== null && this.dragPosition !== null) {
      this.committed.emit({ id: this.dragging, position: this.dragPosition });
    }
    this.dragging = null;
    this.dragPosition = null;
    (event.currentTarget as Element).releasePointerCapture?.(event.pointerId);
  }

  protected key(event: KeyboardEvent, id: number, position: number) {
    if (this.readonly()) return;
    const step = event.shiftKey ? 10 : 1;
    const next =
      event.key === 'ArrowRight' || event.key === 'ArrowUp' ? position + step
      : event.key === 'ArrowLeft' || event.key === 'ArrowDown' ? position - step
      : event.key === 'Home' ? 0
      : event.key === 'End' ? 100
      : null;
    if (next === null) return;
    event.preventDefault();
    const move = { id, position: clamp(next) };
    this.moved.emit(move);
    this.committed.emit(move);
  }

  private path(closed: boolean) {
    const pts = Array.from({ length: 101 }, (_, p) => `${xOf(p).toFixed(1)},${yOf(p).toFixed(1)}`);
    return `M${pts.join(' L')}${closed ? ` L${xOf(100)},${BASE_Y} L${xOf(0)},${BASE_Y} Z` : ''}`;
  }
}
