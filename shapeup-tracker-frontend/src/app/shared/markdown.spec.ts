import { TestBed } from '@angular/core/testing';
import { MarkdownText } from './markdown-text';
import { parseMarkdown } from './markdown';

describe('Markdown subset', () => {
  async function render(text: string) {
    const fixture = TestBed.createComponent(MarkdownText);
    fixture.componentRef.setInput('text', text);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows headings, bullets and numbered lists', async () => {
    const el = await render('# Main flow\n1. Open\n2. Pay\n\n## Notes\n- One\n* Two');

    expect(el.querySelector('h3')?.textContent).toBe('Main flow');
    expect(el.querySelector('h4')?.textContent).toBe('Notes');
    expect([...el.querySelectorAll('ol li')].map((li) => li.textContent)).toEqual(['Open', 'Pay']);
    expect(el.querySelectorAll('ul li')).toHaveLength(2);
  });

  it('nests indented items without restarting the outer numbering', async () => {
    const el = await render('1. Pay\n   - by card\n   - by transfer\n2. Confirm');

    expect(el.querySelectorAll('ol')).toHaveLength(1);
    expect(el.querySelectorAll('ol > li')).toHaveLength(2);
    expect(el.querySelectorAll('ol > li ul li')).toHaveLength(2);
  });

  it('keeps plain lines apart and never interprets HTML', async () => {
    const el = await render('first\n<img src=x>\n#hashtag');

    expect(el.querySelectorAll('p')).toHaveLength(3);
    expect(el.querySelector('img')).toBeNull();
  });

  it('continues a numbered list from the number typed', () => {
    expect(parseMarkdown('3. Three')[0]).toMatchObject({ kind: 'list', ordered: true, start: 3 });
  });
});
