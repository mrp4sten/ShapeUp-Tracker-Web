import { Task, averageProgress, isCompleted } from './task';

const task = (progress: number): Task => ({
  id: 1, useCaseId: 1, name: 'T', description: null, assignedTo: null,
  progress, tags: [], color: '#3987e5', createdAt: '', updatedAt: '',
});

describe('task helpers', () => {
  it('completes a task only at 100', () => {
    expect(isCompleted(task(99))).toBe(false);
    expect(isCompleted(task(100))).toBe(true);
  });

  it('averages progress and handles no tasks', () => {
    expect(averageProgress([])).toBe(0);
    expect(averageProgress([task(0), task(100), task(50)])).toBe(50);
    expect(averageProgress([task(33), task(34)])).toBe(34);
  });
});
