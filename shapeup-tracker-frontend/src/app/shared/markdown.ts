/**
 * The small part of Markdown the long text fields support: # headings, - or * bullets, 1. numbered lists
 * (nested by indentation) and paragraphs. Everything else stays as typed.
 */
export type Block =
  | { kind: 'heading'; level: number; text: string }
  | { kind: 'paragraph'; text: string }
  | { kind: 'list'; ordered: boolean; start: number; items: ListItem[] };

export interface ListItem {
  text: string;
  children: Block[];
}

const HEADING = /^\s*(#{1,6})\s+(.*)$/;
const ITEM = /^(\s*)(?:[-*]|(\d+)[.)])\s+(.*)$/;

const indentOf = (line: string) => line.length - line.trimStart().length;

export function parseMarkdown(source: string): Block[] {
  return parseLines(source.split(/\r?\n/));
}

function parseLines(lines: string[]): Block[] {
  const blocks: Block[] = [];
  let i = 0;
  while (i < lines.length) {
    const line = lines[i];
    const heading = HEADING.exec(line);
    const item = ITEM.exec(line);
    if (heading) {
      blocks.push({ kind: 'heading', level: heading[1].length, text: heading[2].trim() });
      i++;
    } else if (item) {
      const indent = item[1].length;
      const ordered = item[2] !== undefined;
      const list: Block = { kind: 'list', ordered, start: Number(item[2] ?? 1), items: [] };
      while (i < lines.length) {
        const next = ITEM.exec(lines[i]);
        if (!next || next[1].length !== indent || (next[2] !== undefined) !== ordered) {
          break;
        }
        const nested: string[] = [];
        for (i++; i < lines.length && (!lines[i].trim() || indentOf(lines[i]) > indent); i++) {
          nested.push(lines[i]);
        }
        list.items.push({ text: next[3].trim(), children: parseLines(nested) });
      }
      blocks.push(list);
    } else {
      // Every line is its own paragraph, so text written without Markdown keeps its line breaks
      if (line.trim()) {
        blocks.push({ kind: 'paragraph', text: line.trim() });
      }
      i++;
    }
  }
  return blocks;
}
