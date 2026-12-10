import { Component, input, model } from '@angular/core';

export const TAG_LIMITS = { max: 10, length: 30 } as const;

/** "API, tech debt" → ['api', 'tech debt']. The backend applies the same cleanup. */
export function parseTags(text: string): string[] {
  const tags = text.split(',').map((tag) => tag.trim().replace(/\s+/g, ' ').toLowerCase());
  return [...new Set(tags.filter(Boolean))];
}

/** Form validator for the comma separated text. */
export function tagsValidator({ value }: { value: string }) {
  const tags = parseTags(value ?? '');
  return tags.length > TAG_LIMITS.max || tags.some((tag) => tag.length > TAG_LIMITS.length) ? { tags: true } : null;
}

/** Every tag in use, sorted, to offer as filters. */
export function allTags(items: { tags: string[] }[]): string[] {
  return [...new Set(items.flatMap((item) => item.tags))].sort();
}

/** Items carrying the tag; all of them when there is no tag, or when none carries it any more. */
export function withTag<T extends { tags: string[] }>(items: T[], tag: string | null): T[] {
  const matches = tag ? items.filter((item) => item.tags.includes(tag)) : items;
  return matches.length ? matches : items;
}

@Component({
  selector: 'app-tag-list',
  host: { class: 'flex flex-wrap gap-1' },
  template: `
    @for (tag of tags(); track tag) {
      <span class="rounded-full bg-surface-2 px-2 py-0.5 text-xs font-normal text-ink-2">{{ tag }}</span>
    }
  `,
})
export class TagList {
  readonly tags = input.required<string[]>();
}

/** One tag at a time; clicking the chosen one again clears the filter. */
@Component({
  selector: 'app-tag-filter',
  template: `
    @if (tags().length) {
      <div class="mb-3 flex flex-wrap items-center gap-1" role="group" aria-label="Filter by tag">
        <span class="muted text-xs">Filter:</span>
        @for (tag of tags(); track tag) {
          <button
            type="button"
            class="rounded-full border border-line px-2 py-0.5 text-xs text-ink-2 hover:text-ink"
            [class]="selected() === tag ? '!border-accent !text-ink' : ''"
            [attr.aria-pressed]="selected() === tag"
            (click)="selected.set(selected() === tag ? null : tag)"
          >{{ tag }}</button>
        }
      </div>
    }
  `,
})
export class TagFilter {
  readonly tags = input.required<string[]>();
  readonly selected = model<string | null>(null);
}
