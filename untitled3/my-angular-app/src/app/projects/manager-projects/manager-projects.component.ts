import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { ProjectService, ProjectDto, TaskDto } from '../project-services/Project.Service';
import { EmployeeService } from '../../shared/service/employee.service';
import { AuthService } from '../../login/auth-services/auth.service';
import {EmployeeDto} from '../../shared/model/EmployeeDto';

declare const bootstrap: any;

@Component({
  selector: 'app-manager-projects',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './manager-projects.component.html',
  styleUrls: ['./manager-projects.component.scss']
})
export class ManagerProjectsComponent implements OnInit {

  /* ── Modal refs ── */
  @ViewChild('addModalRef')  addModalRef!: ElementRef;
  @ViewChild('editModalRef') editModalRef!: ElementRef;
  @ViewChild('detailModalRef') detailModalRef!: ElementRef;

  private bsAddModal!: any;
  private bsEditModal!: any;
  private bsDetailModal!: any;

  /* ── Data ── */
  projects: ProjectDto[] = [];
  filteredProjects: ProjectDto[] = [];
  employees: EmployeeDto[] = [];
  selectedProject: ProjectDto | null = null;

  /* ── State ── */
  loading = true;
  error    = false;
  saving   = false;
  deleting = false;
  submitted = false;
  saveSuccess = false;
  saveError   = '';

  /* ── Filters ── */
  searchTerm  = '';
  filterStatus = '';
  filterPriority = '';

  /* ── Add Form ── */
  addForm: Partial<ProjectDto> = this.emptyForm();

  /* ── Edit Form ── */
  editForm: Partial<ProjectDto> = this.emptyForm();

  readonly statusOptions  = ['ON_HOLD', 'COMPLETED', 'CANCELLED', 'PLANNED','IN_PROGRESS'];
  readonly priorityOptions = ['HIGH', 'MEDIUM', 'LOW'];

  private managerId!: number;

  constructor(
    private projectService: ProjectService,
    private employeeService: EmployeeService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user || user.role !== 'MANAGER') {
      this.router.navigate(['/unauthorized']);
      return;
    }
    this.managerId = user.id;
    this.loadProjects();
    this.loadEmployees();
  }

  ngAfterViewInit(): void {
    this.bsAddModal    = new bootstrap.Modal(this.addModalRef.nativeElement);
    this.bsEditModal   = new bootstrap.Modal(this.editModalRef.nativeElement);
    this.bsDetailModal = new bootstrap.Modal(this.detailModalRef.nativeElement);
  }

  /* ───────────── Data Loading ───────────── */

  loadProjects(): void {
    this.loading = true;
    this.error   = false;
    this.projectService.getAll().subscribe({
      next: data => {
        this.projects = data ?? [];
        this.applyFilters();
        this.loading = false;
      },
      error: () => { this.error = true; this.loading = false; }
    });
  }

  loadEmployees(): void {
    this.employeeService.findAll().subscribe({
      next: (data: EmployeeDto[]) => this.employees = data ?? [],
      error: () => {}
    });
  }

  /* ───────────── Filters ───────────── */

  applyFilters(): void {
    let list = [...this.projects];
    const q = this.searchTerm.trim().toLowerCase();

    if (q) {
      list = list.filter(p =>
        p.name.toLowerCase().includes(q) ||
        (p.description || '').toLowerCase().includes(q)
      );
    }
    if (this.filterStatus)   list = list.filter(p => p.status   === this.filterStatus);
    if (this.filterPriority) list = list.filter(p => p.priority === this.filterPriority);

    this.filteredProjects = list;
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.filterStatus = '';
    this.filterPriority = '';
    this.applyFilters();
  }

  /* ───────────── Detail Modal ───────────── */

  openDetail(project: ProjectDto): void {
    this.selectedProject = project;
    this.bsDetailModal.show();
  }

  /* ───────────── Add ───────────── */

  openAdd(): void {
    this.addForm   = this.emptyForm();
    this.submitted = false;
    this.saveSuccess = false;
    this.saveError   = '';
    this.bsAddModal.show();
  }

  createProject(): void {
    this.submitted = true;
    if (!this.addForm.name || !this.addForm.startDate || !this.addForm.endDate) return;

    this.saving = true;
    this.saveError = '';
    this.saveSuccess = false;

    const payload: Partial<ProjectDto> = {
      ...this.addForm,
      managerId: this.managerId
    };

    this.projectService.create(payload).subscribe({
      next: created => {
        this.saving = false;
        this.saveSuccess = true;
        this.projects = [created, ...this.projects];
        this.applyFilters();
        setTimeout(() => { this.bsAddModal.hide(); this.resetAddForm(); }, 1200);
      },
      error: err => {
        this.saving = false;
        this.saveError = err?.error?.message || 'Error creating project.';
      }
    });
  }

  resetAddForm(): void {
    this.addForm = this.emptyForm();
    this.submitted = false;
    this.saveSuccess = false;
    this.saveError = '';
  }

  /* ───────────── Edit ───────────── */

  openEdit(project: ProjectDto): void {
    this.editForm = {
      id:          project.id,
      name:        project.name,
      description: project.description,
      status:      project.status,
      priority:    project.priority,
      startDate:   project.startDate,
      endDate:     project.endDate,
      managerId:   project.managerId
    };
    this.submitted   = false;
    this.saveSuccess = false;
    this.saveError   = '';
    this.bsEditModal.show();
  }

  updateProject(): void {
    this.submitted = true;
    if (!this.editForm.name || !this.editForm.startDate || !this.editForm.endDate) return;

    this.saving    = true;
    this.saveError = '';
    this.saveSuccess = false;

    this.projectService.update(this.editForm).subscribe({
      next: updated => {
        this.saving = false;
        this.saveSuccess = true;
        const i = this.projects.findIndex(p => p.id === updated.id);
        if (i !== -1) this.projects[i] = updated;
        this.applyFilters();
        setTimeout(() => { this.bsEditModal.hide(); this.resetEditForm(); }, 1200);
      },
      error: err => {
        this.saving = false;
        this.saveError = err?.error?.message || 'Error updating project.';
      }
    });
  }

  resetEditForm(): void {
    this.editForm    = this.emptyForm();
    this.submitted   = false;
    this.saveSuccess = false;
    this.saveError   = '';
  }

  /* ───────────── Delete ───────────── */

  confirmDelete(project: ProjectDto): void {
    if (!confirm(`Delete the project "${project.name}" ? This action is irreversible.`)) return;

    this.projectService.delete(project.id!).subscribe({
      next: () => {
        this.projects = this.projects.filter(p => p.id !== project.id);
        this.applyFilters();
      },
      error: () => alert('Failed to delete project.')
    });
  }

  /* ───────────── Helpers ───────────── */

  private emptyForm(): Partial<ProjectDto> {
    return {
      name: '', description: '', status: 'PLANNING',
      priority: 'MEDIUM', startDate: '', endDate: ''
    };
  }

  statusClass(status: string): string {
    const map: Record<string, string> = {
      IN_PROGRESS: 'badge-inprogress',
      COMPLETED: 'badge-completed',
      ON_HOLD: 'badge-hold',
      CANCELLED: 'badge-cancelled',
      PLANNED: 'badge-planning'
    };
    return map[status] ?? 'badge-default';
  }

  priorityClass(priority: string): string {
    return { HIGH: 'priority-high', MEDIUM: 'priority-medium', LOW: 'priority-low' }[priority] ?? '';
  }

  tasksDone(project: ProjectDto): number {
    return (project.tasks || []).filter(t => t.status === 'DONE').length;
  }

  tasksTotal(project: ProjectDto): number {
    return (project.tasks || []).length;
  }

  progress(project: ProjectDto): number {
    const total = this.tasksTotal(project);
    return total ? Math.round((this.tasksDone(project) / total) * 100) : 0;
  }

  trackById(_: number, p: ProjectDto): any { return p.id; }
}
