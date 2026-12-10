import { allTags, parseTags, withTag } from './tags';

describe('tags', () => {
  it('reads a comma separated text without blanks or repeats', () => {
    expect(parseTags(' API, api ,, Tech   debt ')).toEqual(['api', 'tech debt']);
    expect(parseTags('')).toEqual([]);
  });

  it('filters by tag and falls back to everything when nothing has it', () => {
    const items = [{ tags: ['ui', 'api'] }, { tags: ['api'] }];

    expect(allTags(items)).toEqual(['api', 'ui']);
    expect(withTag(items, 'ui')).toEqual([items[0]]);
    expect(withTag(items, 'gone')).toEqual(items);
  });
});
