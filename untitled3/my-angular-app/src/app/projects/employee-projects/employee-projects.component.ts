import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProjectService, ProjectDto } from '../project-services/Project.Service';
import { AuthService } from '../../login/auth-services/auth.service';

export type ProjectStatus = 'NOT_STARTED' | 'IN_PROGRESS' | 'ON_HOLD' | 'COMPLETED';
export type Priority      = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type TaskStatus    = 'TODO' | 'IN_PROGRESS' | 'DONE';

@Component({
  selector:    'app-projects',
  standalone:  true,
  imports:     [CommonModule, FormsModule],
  templateUrl: './employee-projects.component.html',
  styleUrls:   ['./employee-projects.component.scss']
})
export class ProjectsComponent implements OnInit {

  projects: ProjectDto[] = [];
  loading  = false;
  error    = false;

  constructor(
    private projectService: ProjectService,
    private authService:    AuthService
  ) {}

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.loading = true;
    this.error   = false;

    const user = this.authService.getCurrentUser();
    if (!user) {
      this.error   = true;
      this.loading = false;
      return;
    }

    this.projectService.getByEmployee(user.id).subscribe({
      next:  data => { this.projects = data ?? []; this.loading = false; },
      error: ()   => { this.error = true;           this.loading = false; }
    });
  }

  // ── card helpers ──────────────────────────────────────────────────────────
  getPriorityClass(priority: string): string {
    const map: Record<string, string> = {
      LOW: 'priority-low', MEDIUM: 'priority-medium',
      HIGH: 'priority-high', CRITICAL: 'priority-critical'
    };
    return map[priority] ?? '';
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      NOT_STARTED: 'status-not-started', IN_PROGRESS: 'status-in-progress',
      ON_HOLD:     'status-on-hold',      COMPLETED:   'status-completed',
      TODO:        'status-not-started',  DONE:        'status-completed'
    };
    return map[status] ?? '';
  }

  getStatusLabel(status: string): string {
    const map: Record<string, string> = {
      NOT_STARTED: 'Not Started', IN_PROGRESS: 'In Progress',
      ON_HOLD: 'On Hold', COMPLETED: 'Completed'
    };
    return map[status] ?? status;
  }

  getProgress(project: ProjectDto): number {
    const tasks = project.tasks ?? [];
    if (!tasks.length) return 0;
    const done = tasks.filter(t =>
      (t.status as any) === 'DONE' || (t.status as any) === 'COMPLETED'
    ).length;
    return Math.round((done / tasks.length) * 100);
  }

  getDoneCount(project: ProjectDto): number {
    return (project.tasks ?? []).filter(t =>
      (t.status as any) === 'DONE' || (t.status as any) === 'COMPLETED'
    ).length;
  }

  getInitials(first: string, last: string): string {
    return `${first?.[0] ?? ''}${last?.[0] ?? ''}`.toUpperCase();
  }
}
