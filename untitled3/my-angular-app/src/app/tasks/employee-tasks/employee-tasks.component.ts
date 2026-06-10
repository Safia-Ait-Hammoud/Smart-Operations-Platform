import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TaskService, TaskDto } from '../tasks-services/employee-task.service';
import { AuthService, CurrentUser } from '../../login/auth-services/auth.service';

interface GroupedProject {
  projectId: number;
  projectName: string;
  tasks: TaskDto[];
  expanded: boolean;
}

@Component({
  selector: 'app-tasks',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './employee-tasks.component.html',
  styleUrls: ['./employee-tasks.component.scss']
})
export class TasksComponent implements OnInit {
  grouped: GroupedProject[] = [];
  loading = true;
  error = false;
  currentUser: CurrentUser | null = null;
  updatingTaskId: number | null = null;
  statusUpdateError: string | null = null;

  constructor(
    private taskService: TaskService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.loadTasks();
  }

  loadTasks(): void {
    this.loading = true;
    this.error = false;

    this.taskService.getTasksByEmployee(this.currentUser!.id).subscribe({
      next: (tasks) => {
        this.grouped = this.groupByProject(tasks);
        this.loading = false;
      },
      error: () => {
        this.error = true;
        this.loading = false;
      }
    });
  }

  private groupByProject(tasks: TaskDto[]): GroupedProject[] {
    const map = new Map<number, GroupedProject>();

    for (const task of tasks) {
      if (!map.has(task.projectId)) {
        map.set(task.projectId, {
          projectId: task.projectId,
          projectName: task.projectName ?? `Project #${task.projectId}`,
          tasks: [],
          expanded: true
        });
      }
      map.get(task.projectId)!.tasks.push(task);
    }

    return Array.from(map.values());
  }

  changeTaskStatus(task: TaskDto, newStatus: string): void {
    this.updatingTaskId = task.id;
    this.statusUpdateError = null;

    this.taskService.changeStatus(task.id, newStatus).subscribe({
      next: (updatedTask) => {
        const group = this.grouped.find(g => g.tasks.some(t => t.id === updatedTask.id));
        if (group) {
          const idx = group.tasks.findIndex(t => t.id === updatedTask.id);
          if (idx !== -1) group.tasks[idx] = updatedTask;
        }
        this.updatingTaskId = null;
      },
      error: () => {
        this.statusUpdateError = 'Failed to update task status. Please try again.';
        setTimeout(() => this.statusUpdateError = null, 3000);
        this.updatingTaskId = null;
      }
    });
  }

  getAvailableStatuses(currentStatus: string): string[] {
    const flow: Record<string, string[]> = {
      'TODO':        ['IN_PROGRESS'],
      'IN_PROGRESS': ['IN_REVIEW'],
      'IN_REVIEW':   ['DONE', 'IN_PROGRESS'],
      'DONE':        []
    };
    return flow[currentStatus] ?? [];
  }

  toggle(group: GroupedProject): void {
    group.expanded = !group.expanded;
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      TODO:        'status-todo',
      IN_PROGRESS: 'status-progress',
      IN_REVIEW:   'status-review',
      DONE:        'status-done'
    };
    return map[status] ?? 'status-todo';
  }

  getStatusLabel(status: string): string {
    const map: Record<string, string> = {
      TODO:        'To Do',
      IN_PROGRESS: 'In Progress',
      IN_REVIEW:   'In Review',
      DONE:        'Done'
    };
    return map[status] ?? status;
  }

  getPriorityClass(priority: string): string {
    const map: Record<string, string> = {
      HIGH: 'priority-high', MEDIUM: 'priority-medium', LOW: 'priority-low'
    };
    return map[priority] ?? 'priority-low';
  }

  getInitials(firstName: string, lastName: string): string {
    return `${firstName?.charAt(0) ?? ''}${lastName?.charAt(0) ?? ''}`.toUpperCase();
  }

  get totalTasks(): number {
    return this.grouped.reduce((acc, g) => acc + g.tasks.length, 0);
  }

  get doneTasks(): number {
    return this.grouped.reduce((acc, g) =>
      acc + g.tasks.filter(t => t.status === 'DONE').length, 0);
  }

  getDoneCount(group: GroupedProject): number {
    return group.tasks.filter(t => t.status === 'DONE').length;
  }

  getProgressPct(group: GroupedProject): number {
    if (!group.tasks.length) return 0;
    return Math.round((this.getDoneCount(group) / group.tasks.length) * 100);
  }
}
