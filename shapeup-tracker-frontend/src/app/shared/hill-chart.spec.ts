import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HillChart, HillMove, HillPoint, phaseOf, readableInk } from './hill-chart';

describe('HillChart', () => {
  let fixture: ComponentFixture<HillChart>;
  let moves: HillMove[];
  let commits: HillMove[];
  const el = () => fixture.nativeElement as HTMLElement;
  const sliders = () => [...el().querySelectorAll<SVGGElement>('[role=slider]')];

  async function render(points: HillPoint[]) {
    fixture = TestBed.createComponent(HillChart);
    fixture.componentRef.setInput('points', points);
    moves = [];
    fixture.componentInstance.moved.subscribe((m) => moves.push(m));
    commits = [];
    fixture.componentInstance.committed.subscribe((m) => commits.push(m));
    await fixture.whenStable();
  }

  const point = (id: number, position: number): HillPoint => ({ id, label: `Task ${id}`, group: 'A', position, color: '#3987e5' });

  it('draws one accessible dot per task with its position', async () => {
    await render([point(1, 20), point(2, 80)]);

    expect(sliders().map((s) => s.getAttribute('aria-valuenow'))).toEqual(['20', '80']);
    expect(sliders()[0].getAttribute('aria-valuetext')).toContain('Uphill');
    expect(sliders()[1].getAttribute('aria-valuetext')).toContain('Downhill');
  });

  it('moves a dot with the arrow keys, clamped to the hill', async () => {
    await render([point(1, 99)]);
    const key = (k: string, shiftKey = false) =>
      sliders()[0].dispatchEvent(new KeyboardEvent('keydown', { key: k, shiftKey, bubbles: true }));

    key('ArrowRight');
    key('ArrowRight', true);
    key('ArrowLeft', true);
    key('Home');

    expect(moves.map((m) => m.position)).toEqual([100, 100, 89, 0]);
    expect(commits.map((m) => m.position)).toEqual([100, 100, 89, 0]);
  });

  it('does not move when read-only', async () => {
    await render([point(1, 10)]);
    fixture.componentRef.setInput('readonly', true);
    await fixture.whenStable();
    sliders()[0].dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight', bubbles: true }));

    expect(moves).toEqual([]);
    expect(commits).toEqual([]);
  });

  it('paints each dot with the colour of its task', async () => {
    await render([{ ...point(1, 20), color: '#e8743b' }]);

    expect(sliders()[0].querySelectorAll('circle')[1].getAttribute('fill')).toBe('#e8743b');
  });

  it('picks readable ink for light and dark colours', () => {
    expect(readableInk('#8cc152')).toBe('#121211');
    expect(readableInk('#3987e5')).toBe('#ffffff');
  });

  it('stacks dots that share a position instead of hiding one', async () => {
    await render([point(1, 30), point(2, 30)]);
    const cy = sliders().map((s) => s.querySelectorAll('circle')[1].getAttribute('cy'));

    expect(cy[0]).not.toEqual(cy[1]);
  });

  it('names the phase of the work', () => {
    expect(phaseOf(50)).toContain('Uphill');
    expect(phaseOf(51)).toContain('Downhill');
    expect(phaseOf(100)).toBe('Done');
  });
});
