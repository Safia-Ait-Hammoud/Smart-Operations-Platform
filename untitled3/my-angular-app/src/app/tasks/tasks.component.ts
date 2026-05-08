// tasks.component.ts (modified version)
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProjectService, ProjectDto } from '../projects/project-services/Project.Service';
import { TaskService } from './tasks-services/task.service';
import { AuthService, CurrentUser } from '../login/auth-services/auth.service';

// Import the TaskDto from task service
import { TaskDto as TaskServiceTaskDto } from './tasks-services/task.service';

// Create a unified interface for the component
interface UnifiedTask {
  id: number;
  title: string;
  description: string; // Make it required
  status: 'TODO' | 'IN_PROGRESS' | 'DONE' | 'ON_HOLD' | 'CANCELLED';
  priority: 'HIGH' | 'MEDIUM' | 'LOW';
  dueDate?: string;
  completedAt?: string;
  estimatedHours?: number;
  actualHours?: number;
  createdAt?: string;
  projectId: number;
  assignedToId?: number;
  assignedToFirstName?: string;
  assignedToLastName?: string;
  requiredSkills?: any[];
}

interface UnifiedProject {
  id: number;
  name: string;
  description?: string;
  status: string;
  startDate?: string;
  endDate?: string;
  tasks?: UnifiedTask[];
}

interface GroupedProject {
  project: UnifiedProject;
  expanded: boolean;
}

@Component({
  selector: 'app-tasks',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tasks.component.html',
  styleUrls: ['./tasks.component.scss']
})
export class TasksComponent implements OnInit {
  grouped: GroupedProject[] = [];
  loading = true;
  error = false;
  currentUser: CurrentUser | null = null;
  updatingTaskId: number | null = null;
  statusUpdateError: string | null = null;

  constructor(
    private projectService: ProjectService,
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
    this.projectService.getAll().subscribe({
      next: (projects) => {
        // Convert projects to unified format with proper typing
        this.grouped = projects.map(p => ({
          project: this.convertToUnifiedProject(p),
          expanded: true
        }));
        this.loading = false;
      },
      error: () => {
        this.error = true;
        this.loading = false;
      }
    });
  }

  // Adapter method to convert ProjectDto to UnifiedProject
  private convertToUnifiedProject(project: any): UnifiedProject {
    return {
      id: project.id,
      name: project.name,
      description: project.description,
      status: project.status,
      startDate: project.startDate,
      endDate: project.endDate,
      tasks: project.tasks?.map((task: any) => this.convertToUnifiedTask(task))
    };
  }

  // Adapter method to convert any Task-like object to UnifiedTask
  private convertToUnifiedTask(task: any): UnifiedTask {
    return {
      id: task.id,
      title: task.title,
      description: task.description || '', // Convert undefined to empty string
      status: task.status,
      priority: task.priority,
      dueDate: task.dueDate,
      completedAt: task.completedAt,
      estimatedHours: task.estimatedHours,
      actualHours: task.actualHours,
      createdAt: task.createdAt,
      projectId: task.projectId,
      assignedToId: task.assignedToId,
      assignedToFirstName: task.assignedToFirstName,
      assignedToLastName: task.assignedToLastName,
      requiredSkills: task.requiredSkills
    };
  }

  canChangeTaskStatus(task: UnifiedTask): boolean {
    if (!this.currentUser) return false;

    // Admin or Manager can change any task status
    if (this.currentUser.role === 'MANAGER' || this.currentUser.role === 'RH') {
      return true;
    }

    // Employee can only change status of tasks assigned to them
    return task.assignedToId === this.currentUser.id;
  }

  changeTaskStatus(task: UnifiedTask, newStatus: string): void {
    if (!this.canChangeTaskStatus(task)) {
      this.statusUpdateError = 'You don\'t have permission to change this task status';
      setTimeout(() => this.statusUpdateError = null, 3000);
      return;
    }

    this.updatingTaskId = task.id;
    this.statusUpdateError = null;

    this.taskService.changeStatus(task.id, newStatus).subscribe({
      next: (updatedTask) => {
        // Update the task in the local data
        const projectGroup = this.grouped.find(g =>
          g.project.tasks?.some(t => t.id === updatedTask.id)
        );

        if (projectGroup && projectGroup.project.tasks) {
          const taskIndex = projectGroup.project.tasks.findIndex(t => t.id === updatedTask.id);
          if (taskIndex !== -1) {
            // Convert the updated task to unified format
            projectGroup.project.tasks[taskIndex] = this.convertToUnifiedTask(updatedTask);
          }
        }

        this.updatingTaskId = null;
      },
      error: (error) => {
        console.error('Error updating task status:', error);
        this.statusUpdateError = 'Failed to update task status. Please try again.';
        setTimeout(() => this.statusUpdateError = null, 3000);
        this.updatingTaskId = null;
      }
    });
  }

  getAvailableStatuses(currentStatus: string): string[] {
    const statusFlow: Record<string, string[]> = {
      'TODO': ['IN_PROGRESS', 'CANCELLED'],
      'IN_PROGRESS': ['DONE', 'ON_HOLD', 'CANCELLED'],
      'ON_HOLD': ['IN_PROGRESS', 'CANCELLED'],
      'DONE': [],
      'CANCELLED': []
    };
    return statusFlow[currentStatus] || [];
  }

  toggle(item: GroupedProject): void {
    item.expanded = !item.expanded;
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      IN_PROGRESS: 'status-progress',
      DONE: 'status-done',
      TODO: 'status-todo',
      ON_HOLD: 'status-hold',
      CANCELLED: 'status-cancelled'
    };
    return map[status] ?? 'status-todo';
  }

  getStatusLabel(status: string): string {
    const map: Record<string, string> = {
      IN_PROGRESS: 'In Progress',
      DONE: 'Done',
      TODO: 'To Do',
      ON_HOLD: 'On Hold',
      CANCELLED: 'Cancelled'
    };
    return map[status] ?? status;
  }

  getPriorityClass(priority: string): string {
    const map: Record<string, string> = {
      HIGH: 'priority-high',
      MEDIUM: 'priority-medium',
      LOW: 'priority-low'
    };
    return map[priority] ?? 'priority-low';
  }

  getInitials(firstName: string, lastName: string): string {
    return `${firstName?.charAt(0) ?? ''}${lastName?.charAt(0) ?? ''}`.toUpperCase();
  }

  get totalTasks(): number {
    return this.grouped.reduce((acc, g) => acc + (g.project.tasks?.length ?? 0), 0);
  }

  get doneTasks(): number {
    return this.grouped.reduce((acc, g) =>
      acc + (g.project.tasks?.filter(t => t.status === 'DONE').length ?? 0), 0);
  }

  getDoneCount(project: UnifiedProject): number {
    return project.tasks?.filter((t: UnifiedTask) => t.status === 'DONE').length ?? 0;
  }

  getProgressPct(project: UnifiedProject): number {
    if (!project.tasks?.length) return 0;
    return Math.round((this.getDoneCount(project) / project.tasks.length) * 100);
  }
}
