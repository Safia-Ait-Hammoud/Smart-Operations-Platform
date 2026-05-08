import { Component, OnInit, ViewChild, ElementRef, AfterViewInit } from '@angular/core';
import { CommonModule }  from '@angular/common';
import { FormsModule }   from '@angular/forms';
import { Modal } from 'bootstrap';
import { ProjectService, ProjectDto, TaskDto } from './project-services/Project.Service';
import { EmployeeService, EmployeeDto } from './project-services/employee.service';
import { AuthService } from '../login/auth-services/auth.service';
import { SkillService, SkillDto } from './project-services/skill.service';

// ── Mirror your Java enums exactly ───────────────────────────────────────────
export type ProjectStatus = 'NOT_STARTED' | 'IN_PROGRESS' | 'ON_HOLD' | 'COMPLETED';
export type Priority      = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type TaskStatus    = 'TODO' | 'IN_PROGRESS' | 'DONE';

// Keep the original interface for edit modal (has assignedToId)
interface EditTaskForm {
  title:          string;
  description:    string;
  status:         TaskStatus;
  priority:       Priority | '';
  assignedToId:   number | null;
  dueDate:        string;
  estimatedHours: number | null;
}

// New interface for add modal (has requiredSkillIds)
interface NewTaskForm {
  title:           string;
  description:     string;
  status:          TaskStatus;
  priority:        Priority | '';
  requiredSkillIds: number[];
  dueDate:         string;
  estimatedHours:  number | null;
}

@Component({
  selector:    'app-projects',
  standalone:  true,
  imports:     [CommonModule, FormsModule],
  templateUrl: './projects.component.html',
  styleUrls:   ['./projects.component.scss']
})
export class ProjectsComponent implements OnInit, AfterViewInit {

  // ── existing state ────────────────────────────────────────────────────────
  projects: ProjectDto[] = [];
  loading  = false;
  error    = false;

  // ── modal / form state ────────────────────────────────────────────────────
  @ViewChild('addProjectModalRef') modalRef!: ElementRef;
  private bsModal!: Modal;
  @ViewChild('editProjectModalRef') editModalRef!: ElementRef;
  private bsEditModal!: Modal;

  employees: EmployeeDto[] = [];

  // ADD: Skills array for add modal
  skills: SkillDto[] = [];

  newProject = this.emptyProject();
  newTasks:   NewTaskForm[] = [];
  editingProject: ProjectDto | null = null;
  editTasks: EditTaskForm[] = [];  // Keep using EditTaskForm for edit modal
  saving      = false;
  submitted   = false;
  saveSuccess = false;
  saveError   = '';

  // ── constructor ───────────────────────────────────────────────────────────
  constructor(
    private projectService:  ProjectService,
    private employeeService: EmployeeService,
    private authService: AuthService,
    private skillService: SkillService
  ) {}

  // ── lifecycle ─────────────────────────────────────────────────────────────
  ngOnInit(): void {
    this.loadProjects();
    this.loadEmployees();
    this.loadSkills();  // ADD THIS
  }

  ngAfterViewInit(): void {
    this.bsModal = new Modal(this.modalRef.nativeElement);
    if (this.editModalRef) {
      this.bsEditModal = new Modal(this.editModalRef.nativeElement);
    }
  }

  canModifyProjects(): boolean {
    const user = this.authService.getCurrentUser();
    return user?.role === 'MANAGER' || user?.role === 'RH';
  }

  // ADD: Toggle skill selection for new tasks
  toggleSkill(taskIndex: number, skillId: number): void {
    const task = this.newTasks[taskIndex];
    const index = task.requiredSkillIds.indexOf(skillId);
    if (index > -1) {
      task.requiredSkillIds.splice(index, 1);
    } else {
      task.requiredSkillIds.push(skillId);
    }
  }

  // ADD: Load skills method
  private loadSkills(): void {
    const user = this.authService.getCurrentUser();

    if (!user) {
      this.loadAllSkills();
      return;
    }

    // If user is a MANAGER or RH, get their team's skills
    if (user.role === 'MANAGER' || user.role === 'RH') {
      const managerId = (user as any).employeeId || user.id;

      if (managerId) {
        this.skillService.getTeamSkillsByManager(managerId).subscribe({
          next: data => {
            this.skills = data ?? [];
            console.log('Team skills loaded:', this.skills);
          },
          error: (err) => {
            console.error('Failed to load team skills:', err);
            this.loadAllSkills();
          }
        });
      } else {
        this.loadAllSkills();
      }
    } else {
      this.loadAllSkills();
    }
  }

  private loadAllSkills(): void {
    this.skillService.findAll().subscribe({
      next: data => this.skills = data ?? [],
      error: () => {
        console.error('Failed to load all skills');
        this.skills = [];
      }
    });
  }

  // ── Edit functionality ───────────────────────────────────────────────────
  openEditModal(project: ProjectDto): void {
    this.editingProject = { ...project };

    // Convert existing tasks to edit format (KEEP assignedToId)
    this.editTasks = (project.tasks || []).map(task => ({
      title: task.title || '',
      description: task.description || '',
      status: task.status as TaskStatus || 'TODO',
      priority: task.priority as Priority | '' || '',
      assignedToId: task.assignedToId || null,
      dueDate: task.dueDate ? task.dueDate.toString() : '',
      estimatedHours: task.estimatedHours || null
    }));

    this.saveSuccess = false;
    this.saveError = '';
    this.submitted = false;

    if (this.bsEditModal) {
      this.bsEditModal.show();
    }
  }

  updateProject(): void {
    this.submitted = true;
    this.saveError = '';
    this.saveSuccess = false;

    if (!this.isEditValid()) return;

    const taskDtos: Partial<TaskDto>[] = this.editTasks.map(t => ({
      title: t.title.trim(),
      description: t.description?.trim() || undefined,
      status: t.status as any,
      priority: (t.priority || undefined) as any,
      assignedToId: t.assignedToId ?? undefined,
      dueDate: t.dueDate ? t.dueDate as any : undefined,
      estimatedHours: t.estimatedHours ?? undefined
    }));

    const payload: Partial<ProjectDto> = {
      id: this.editingProject?.id,
      name: this.editingProject?.name?.trim() || '',
      description: this.editingProject?.description?.trim() || undefined,
      priority: this.editingProject?.priority as any,
      status: this.editingProject?.status as any,
      startDate: this.editingProject?.startDate as any,
      endDate: this.editingProject?.endDate as any,
      managerId: this.editingProject?.managerId ?? undefined,
      tasks: taskDtos as TaskDto[]
    };

    this.saving = true;

    this.projectService.update(payload).subscribe({
      next: updated => {
        this.saving = false;
        this.saveSuccess = true;

        const index = this.projects.findIndex(p => p.id === updated.id);
        if (index !== -1) {
          this.projects[index] = updated;
        }

        setTimeout(() => {
          this.bsEditModal.hide();
          this.editingProject = null;
          this.editTasks = [];
        }, 1200);
      },
      error: err => {
        this.saving = false;
        this.saveError = err?.error?.message ?? 'Could not update project. Please try again.';
      }
    });
  }

  private isEditValid(): boolean {
    if (!this.editingProject?.name?.trim()) return false;
    if (!this.editingProject?.priority) return false;
    if (!this.editingProject?.status) return false;
    for (const t of this.editTasks) {
      if (!t.title?.trim()) return false;
    }
    return true;
  }

  addEditTaskRow(): void {
    this.editTasks.push({
      title: '', description: '', status: 'TODO',
      priority: '', assignedToId: null,
      dueDate: '', estimatedHours: null
    });
  }

  removeEditTaskRow(i: number): void {
    this.editTasks.splice(i, 1);
  }

  // ── Delete functionality ──────────────────────────────────────────────────
  confirmDelete(project: ProjectDto): void {
    if (confirm(`Are you sure you want to delete "${project.name}"? This action cannot be undone.`)) {
      this.deleteProject(project.id!);
    }
  }

  deleteProject(id: number): void {
    this.projectService.delete(id).subscribe({
      next: () => {
        this.projects = this.projects.filter(p => p.id !== id);
        console.log('Project deleted successfully');
      },
      error: err => {
        console.error('Failed to delete project:', err);
        alert('Failed to delete project. Please try again.');
      }
    });
  }

  // ── Edit modal reset ──────────────────────────────────────────────────────
  resetEditForm(): void {
    this.editingProject = null;
    this.editTasks = [];
    this.submitted = false;
    this.saving = false;
    this.saveSuccess = false;
    this.saveError = '';
  }

  // ── data ──────────────────────────────────────────────────────────────────
  loadProjects(): void {
    this.loading = true;
    this.error   = false;
    this.projectService.getAll().subscribe({
      next:  data => { this.projects = data ?? []; this.loading = false; },
      error: ()   => { this.error = true;           this.loading = false; }
    });
  }

  private loadEmployees(): void {
    this.employeeService.findAll().subscribe({
      next:  data => this.employees = data ?? [],
      error: ()   => {}
    });
  }

  // ── form helpers ──────────────────────────────────────────────────────────
  private emptyProject() {
    return {
      name:        '',
      description: '',
      priority:    '' as Priority | '',
      status:      '' as ProjectStatus | '',
      startDate:   '' as any,
      endDate:     '' as any,
      managerId:   null as number | null
    };
  }

  addTaskRow(): void {
    this.newTasks.push({
      title: '', description: '', status: 'TODO',
      priority: '', requiredSkillIds: [],
      dueDate: '', estimatedHours: null
    });
  }

  removeTaskRow(i: number): void {
    this.newTasks.splice(i, 1);
  }

  resetForm(): void {
    this.newProject  = this.emptyProject();
    this.newTasks    = [];
    this.submitted   = false;
    this.saving      = false;
    this.saveSuccess = false;
    this.saveError   = '';
  }

  // ── validation ────────────────────────────────────────────────────────────
  private isValid(): boolean {
    if (!this.newProject.name?.trim()) return false;
    if (!this.newProject.priority)     return false;
    if (!this.newProject.status)       return false;
    for (const t of this.newTasks) {
      if (!t.title?.trim()) return false;
    }
    return true;
  }

  // ── save ──────────────────────────────────────────────────────────────────
  saveProject(): void {
    this.submitted   = true;
    this.saveError   = '';
    this.saveSuccess = false;

    if (!this.isValid()) return;

    const taskDtos: Partial<TaskDto>[] = this.newTasks.map(t => ({
      title:          t.title.trim(),
      description:    t.description?.trim() || undefined,
      status:         t.status         as any,
      priority:       (t.priority || undefined) as any,
      requiredSkillIds: t.requiredSkillIds,
      dueDate:        t.dueDate        ? t.dueDate as any : undefined,
      estimatedHours: t.estimatedHours ?? undefined
    }));

    const payload: Partial<ProjectDto> = {
      name:        this.newProject.name.trim(),
      description: this.newProject.description?.trim() || undefined,
      priority:    this.newProject.priority  as any,
      status:      this.newProject.status    as any,
      startDate:   this.newProject.startDate as any,
      endDate:     this.newProject.endDate   as any,
      managerId:   this.newProject.managerId ?? undefined,
      tasks:       taskDtos as TaskDto[]
    };

    this.saving = true;

    this.projectService.create(payload).subscribe({
      next: created => {
        this.saving      = false;
        this.saveSuccess = true;
        this.projects    = [created, ...this.projects];
        setTimeout(() => {
          this.bsModal.hide();
          this.resetForm();
        }, 1200);
      },
      error: err => {
        this.saving    = false;
        this.saveError = err?.error?.message ?? 'Could not save project. Please try again.';
      }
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
