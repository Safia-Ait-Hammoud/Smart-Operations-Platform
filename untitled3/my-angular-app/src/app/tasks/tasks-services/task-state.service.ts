import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { TaskDto } from '../tasks-services/task.service';

/**
 * TaskStateService – single source of truth for tasks.
 * Both KanbanBoardComponent and ManagerTasksComponent subscribe here,
 * so any status change in one view is instantly reflected in the other.
 */
@Injectable({ providedIn: 'root' })
export class TaskStateService {

  private _tasks$ = new BehaviorSubject<TaskDto[]>([]);

  /** Observable stream consumed by all subscribers */
  readonly tasks$: Observable<TaskDto[]> = this._tasks$.asObservable();

  /** Current snapshot (read-only) */
  get snapshot(): TaskDto[] { return this._tasks$.getValue(); }

  /* ─── Write operations ─── */

  /** Replace the whole task list (called after loadAll) */
  setTasks(tasks: TaskDto[]): void {
    this._tasks$.next([...tasks]);
  }

  /** Add a newly created task at the top */
  addTask(task: TaskDto): void {
    this._tasks$.next([task, ...this.snapshot]);
  }

  /** Merge an updated task into the list */
  updateTask(updated: TaskDto): void {
    const list = this.snapshot.map(t => t.id === updated.id ? { ...t, ...updated } : t);
    this._tasks$.next(list);
  }

  /** Update only the status field of a task */
  updateStatus(taskId: number, status: TaskDto['status']): void {
    const list = this.snapshot.map(t =>
      t.id === taskId ? { ...t, status } : t
    );
    this._tasks$.next(list);
  }

  /** Remove a deleted task */
  removeTask(taskId: number): void {
    this._tasks$.next(this.snapshot.filter(t => t.id !== taskId));
  }
}