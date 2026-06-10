import {
  Component, OnInit, OnDestroy, AfterViewInit,
  ViewChild, ElementRef
} from '@angular/core';
import { CommonModule }               from '@angular/common';
import { FormsModule }                from '@angular/forms';
import { RouterModule, Router }       from '@angular/router';
import { Subject, takeUntil }         from 'rxjs';

import { TaskService, TaskDto }       from '../../tasks/tasks-services/task.service';
import { ProjectService, ProjectDto } from '../../projects/project-services/Project.Service';
import { AuthService }                from '../../login/auth-services/auth.service';
import { TaskStateService }           from '../../tasks/tasks-services/task-state.service';

declare const bootstrap: any;

export interface KanbanColumn {
  status: TaskDto['status'];
  label : string;
  tasks : TaskDto[];
}

@Component({
  selector   : 'app-kanban-board',
  standalone : true,
  imports    : [CommonModule, FormsModule, RouterModule],
  templateUrl: './manager-kanban.component.html',
  styleUrls  : ['./manager-kanban.component.scss']
})
export class ManagerKanbanComponent implements OnInit, AfterViewInit, OnDestroy {

  /* ── Detail modal ── */
  @ViewChild('detailModalRef') detailModalRef!: ElementRef;
  private bsDetailModal!: any;
  selectedTask: TaskDto | null = null;

  /* ── Data ── */
  projects      : ProjectDto[] = [];
  selectedProjId: number | ''  = '';

  loading = true;
  error   = false;

  /* ── Columns ── */
  readonly COLUMN_DEFS: { status: TaskDto['status']; label: string }[] = [
    { status: 'TODO',        label: 'To Do'       },
    { status: 'IN_PROGRESS', label: 'In Progress' },
    { status: 'ON_HOLD',     label: 'On Hold'     },
    { status: 'DONE',        label: 'Done'        },
    { status: 'CANCELLED',   label: 'Cancelled'   }
  ];

  columns: KanbanColumn[] = [];
  private destroy$ = new Subject<void>();

  constructor(
    private taskService   : TaskService,
    private projectService: ProjectService,
    private authService   : AuthService,
    private taskState     : TaskStateService,
    private router        : Router
  ) {}

  /* ═════════════ Lifecycle ═════════════ */

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user || user.role !== 'MANAGER') {
      this.router.navigate(['/unauthorized']);
      return;
    }

    /* Rebuild columns on every change pushed by the Tasks page */
    this.taskState.tasks$
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => this.buildColumns());

    this.loadData();
  }

  ngAfterViewInit(): void {
    this.bsDetailModal = new bootstrap.Modal(this.detailModalRef.nativeElement);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /* ═════════════ Load ═════════════ */

  loadData(): void {
    this.loading = true;
    this.error   = false;

    this.projectService.getAll().subscribe({
      next : p => this.projects = p ?? [],
      error: () => {}
    });

    /* Use cached state if available; avoid redundant HTTP call */
    if (this.taskState.snapshot.length > 0) {
      this.loading = false;
      return;
    }

    this.taskService.getAllTasks().subscribe({
      next : tasks => { this.taskState.setTasks(tasks ?? []); this.loading = false; },
      error: ()    => { this.error = true; this.loading = false; }
    });
  }

  forceRefresh(): void {
    this.loading = true;
    this.taskService.getAllTasks().subscribe({
      next : tasks => { this.taskState.setTasks(tasks ?? []); this.loading = false; },
      error: ()    => { this.error = true; this.loading = false; }
    });
  }

  /* ═════════════ Columns ═════════════ */

  buildColumns(): void {
    const source = this.selectedProjId
      ? this.taskState.snapshot.filter(t => Number(t.projectId) === Number(this.selectedProjId))
      : this.taskState.snapshot;

    this.columns = this.COLUMN_DEFS.map(def => ({
      ...def,
      tasks: source.filter(t => t.status === def.status)
    }));
  }

  onProjectChange(): void { this.buildColumns(); }

  /* ═════════════ Detail modal ═════════════ */

  openDetail(task: TaskDto): void {
    this.selectedTask = task;
    this.bsDetailModal.show();
  }

  /* ═════════════ Helpers ═════════════ */

  projectName(id: number): string {
    return this.projects.find(p => p.id === Number(id))?.name ?? '—';
  }

  assigneeName(task: TaskDto): string {
    return task.assignedToFirstName
      ? `${task.assignedToFirstName} ${task.assignedToLastName ?? ''}`.trim()
      : 'Unassigned';
  }

  truncate(text: string | undefined, max: number): string {
    if (!text) return '';
    return text.length > max ? text.slice(0, max) + '…' : text;
  }

  priorityClass(p: string): string {
    return { HIGH: 'priority-high', MEDIUM: 'priority-medium', LOW: 'priority-low' }[p] ?? '';
  }

  statusBadgeClass(s: string): string {
    const map: Record<string, string> = {
      TODO: 'badge-default', IN_PROGRESS: 'badge-active',
      DONE: 'badge-completed', ON_HOLD: 'badge-hold', CANCELLED: 'badge-cancelled'
    };
    return map[s] ?? 'badge-default';
  }

  isOverdue(task: TaskDto): boolean {
    if (!task.dueDate || task.status === 'DONE' || task.status === 'CANCELLED') return false;
    return new Date(task.dueDate) < new Date();
  }

  totalVisible(): number { return this.columns.reduce((s, c) => s + c.tasks.length, 0); }
  trackById(_: number, t: any): any     { return t.id; }
  trackByStatus(_: number, c: any): any { return c.status; }

  assigneeInitials(task: TaskDto): string {
    const firstName = task.assignedToFirstName ?? '';
    const lastName  = task.assignedToLastName  ?? '';
    if (!firstName && !lastName) return '?';
    return (
      (firstName[0] ?? '') +
      (lastName[0]  ?? '')
    ).toUpperCase();
  }
}