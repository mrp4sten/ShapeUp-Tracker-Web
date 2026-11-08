import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProjectInput } from '../../core/models/project';
import { ProjectForm } from './project-form';

describe('ProjectForm', () => {
  let fixture: ComponentFixture<ProjectForm>;
  let el: HTMLElement;
  let emitted: ProjectInput[];

  const type = (selector: string, value: string) => {
    const input = el.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };
  const submit = async () => {
    el.querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  };

  beforeEach(async () => {
    fixture = TestBed.createComponent(ProjectForm);
    emitted = [];
    fixture.componentInstance.saved.subscribe((v) => emitted.push(v));
    el = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('emits trimmed values when valid', async () => {
    type('[formControlName=name]', '  Billing ');
    type('[formControlName=appetiteWeeks]', '4');
    await submit();

    expect(emitted).toEqual([{ name: 'Billing', appetiteWeeks: 4 }]);
  });

  it('defaults the appetite to 6 weeks', async () => {
    type('[formControlName=name]', 'Billing');
    await submit();

    expect(emitted).toEqual([{ name: 'Billing', appetiteWeeks: 6 }]);
  });

  it('rejects a blank name and shows why', async () => {
    type('[formControlName=name]', '   ');
    await submit();

    expect(emitted).toEqual([]);
    expect(el.textContent).toContain('Name is required');
  });

  it('rejects an appetite outside 1-52', async () => {
    type('[formControlName=name]', 'Billing');
    type('[formControlName=appetiteWeeks]', '53');
    await submit();

    expect(emitted).toEqual([]);
    expect(el.textContent).toContain('Between 1 and 52 weeks');
  });

  it('starts from the project being edited', async () => {
    const edit = TestBed.createComponent(ProjectForm);
    edit.componentRef.setInput('initial', { id: 1, name: 'Old', appetiteWeeks: 3, createdAt: '', updatedAt: '' });
    await edit.whenStable();

    const name = edit.nativeElement.querySelector('[formControlName=name]') as HTMLInputElement;
    expect(name.value).toBe('Old');
  });
});
