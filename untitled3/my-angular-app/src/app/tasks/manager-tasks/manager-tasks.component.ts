import { Component, OnInit, AfterViewInit, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { TaskService, TaskDto } from '../tasks-services/task.service';
import { ProjectService, ProjectDto } from '../../projects/project-services/Project.Service';
import { EmployeeService } from '../../shared/service/employee.service';
import { AuthService } from '../../login/auth-services/auth.service';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { TaskStateService } from '../tasks-services/task-state.service';

import { SkillService } from '../../shared/service/skill.service';
import {EmployeeDto} from '../../shared/model/EmployeeDto';
declare const bootstrap: any;

@Component({
  selector: 'app-manager-tasks',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './manager-tasks.component.html',
  styleUrls: ['./manager-tasks.component.scss']
})
export class ManagerTasksComponent implements OnInit, AfterViewInit {

  @ViewChild('addModalRef')    addModalRef!: ElementRef;
  @ViewChild('editModalRef')   editModalRef!: ElementRef;
  @ViewChild('detailModalRef') detailModalRef!: ElementRef;

  private bsAddModal!: any;
  private bsEditModal!: any;
  private bsDetailModal!: any;

  tasks: TaskDto[]         = [];
  filteredTasks: TaskDto[] = [];
  projects: ProjectDto[]   = [];
  employees: EmployeeDto[] = [];
  selectedTask: any        = null;
  availableSkills: any[]        = [];
  skillsByCategory: any         = {};
  selectedCategory              = '';
  selectedSkillId: number | null = null;
  availableCategories: string[] = [];

  loading     = true;
  error       = false;
  saving      = false;
  submitted   = false;
  saveSuccess = false;
  saveError   = '';

  searchTerm     = '';
  filterStatus   = '';
  filterPriority = '';
  filterProject  = '';

  addForm:  any = this.emptyForm();
  editForm: any = this.emptyForm();


  readonly statusOptions   = ['TODO', 'IN_PROGRESS', 'DONE', 'IN_REVIEW'];
  readonly priorityOptions = ['HIGH', 'MEDIUM', 'LOW'];

  constructor(
    private taskService: TaskService,
    private projectService: ProjectService,
    private employeeService: EmployeeService,
    private authService: AuthService,
    private taskState      : TaskStateService,
    private skillService: SkillService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user || user.role !== 'MANAGER') {
      this.router.navigate(['/unauthorized']);
      return;
    }
    this.loadAll();
  }

  ngAfterViewInit(): void {
    this.bsAddModal    = new bootstrap.Modal(this.addModalRef.nativeElement);
    this.bsEditModal   = new bootstrap.Modal(this.editModalRef.nativeElement);
    this.bsDetailModal = new bootstrap.Modal(this.detailModalRef.nativeElement);
  }

  /* ── Loading ── */

  loadAll(): void {
    this.loading = true;
    this.error   = false;
    this.taskService.getAllTasks().subscribe({
      next: data => {
        this.tasks = data ?? [];
        this.taskState.setTasks(this.tasks);
        this.applyFilters();
        this.loading = false;
      },
      error: () => { this.error = true; this.loading = false; }
    });
    this.projectService.getAll().subscribe({
      next: data => this.projects = data ?? [],
      error: () => {}
    });
    this.employeeService.findAll().subscribe({
      next: (data: EmployeeDto[]) => this.employees = data ?? [],
      error: () => {}
    });
    this.skillService.findAll().subscribe({  next: data => {
        this.availableSkills = data ?? [];
        // Grouper par catégorie
        this.skillsByCategory = {};
        this.availableSkills.forEach(s => {
          if (!this.skillsByCategory[s.category]) {
            this.skillsByCategory[s.category] = [];
          }
          this.skillsByCategory[s.category].push(s);
        });
        this.availableCategories = Object.keys(this.skillsByCategory);
      },
      error: () => {}
    });
  }

  // Getter pour les skills filtrés par catégorie
  get skillsOfSelectedCategory(): any[] {
    if (!this.selectedCategory) return [];
    return this.skillsByCategory[this.selectedCategory] ?? [];
  }

  /* ── Stats ── */

  count(status: string): number {
    return this.tasks.filter(t => t.status === status).length;
  }

  /* ── Filters ── */

  applyFilters(): void {
    let list = [...this.tasks];
    const q  = this.searchTerm.trim().toLowerCase();
    if (q) list = list.filter(t =>
      t.title.toLowerCase().includes(q) ||
      (t.description || '').toLowerCase().includes(q)
    );
    if (this.filterStatus)   list = list.filter(t => t.status   === this.filterStatus);
    if (this.filterPriority) list = list.filter(t => t.priority === this.filterPriority);
    if (this.filterProject)  list = list.filter(t => Number(t.projectId) === Number(this.filterProject));
    this.filteredTasks = list;
  }

  clearFilters(): void {
    this.searchTerm     = '';
    this.filterStatus   = '';
    this.filterPriority = '';
    this.filterProject  = '';
    this.applyFilters();
  }

  /* ── Helpers ── */

  projectName(projectId: number): string {
    return this.projects.find(p => p.id === Number(projectId))?.name ?? '—';
  }

  assigneeName(task: any): string {
    if (task.assignedToFirstName) return `${task.assignedToFirstName} ${task.assignedToLastName ?? ''}`.trim();
    return '—';
  }

  statusClass(status: string): string {
    const map: Record<string, string> = {
      TODO: 'badge-todo',
      IN_PROGRESS: 'badge-inprogress',
      DONE: 'badge-done',
      IN_REVIEW:   'badge-review',
    };
    return map[status] ?? 'badge-default';
  }

  priorityClass(p: string): string {
    return { HIGH: 'priority-high', MEDIUM: 'priority-medium', LOW: 'priority-low' }[p] ?? '';
  }

  trackById(_: number, t: any): any { return t.id; }

  /* ── Skills ── */

  addSkill(form: any): void {
    if (!this.selectedSkillId) return;
    const skill = this.availableSkills.find(s => s.id === this.selectedSkillId);
    if (!skill) return;
    const exists = (form.requiredSkills ?? []).some((s: any) => s.id === skill.id);
    if (!exists) form.requiredSkills = [...(form.requiredSkills ?? []), skill];
    this.selectedSkillId   = null;
    this.selectedCategory  = '';
  }

  removeSkill(form: any, i: number): void {
    form.requiredSkills = form.requiredSkills.filter((_: any, idx: number) => idx !== i);
  }

  /* ── Detail ── */

  openDetail(task: any): void {
    this.selectedTask = task;
    this.bsDetailModal.show();
  }

  /* ── Add ── */

  openAdd(): void {
    this.addForm      = this.emptyForm();

    this.submitted    = false;
    this.saveSuccess  = false;
    this.saveError    = '';
    this.bsAddModal.show();
  }

  createTask(): void {
    this.submitted = true;
    if (!this.addForm.title || !this.addForm.projectId) return;

    this.saving      = true;
    this.saveError   = '';
    this.saveSuccess = false;

    const payload = {
      ...this.addForm,
      projectId:      Number(this.addForm.projectId),
      assignedToId:   this.addForm.assignedToId ? Number(this.addForm.assignedToId) : null,
      requiredSkills: this.addForm.requiredSkills ?? []
    };

    this.taskService.createTask(payload).subscribe({
      next: created => {
        this.saving      = false;
        this.saveSuccess = true;
        this.tasks       = [created, ...this.tasks];
        this.taskState.addTask(created);
        this.applyFilters();
        setTimeout(() => { this.bsAddModal.hide(); this.resetAddForm(); }, 1200);
      },
      error: err => {
        this.saving    = false;
        this.saveError = err?.error?.message || err?.message || 'Error creating task.';
      }
    });
  }

  resetAddForm(): void {
    this.addForm      = this.emptyForm();
    this.submitted    = false;
    this.saveSuccess  = false;
    this.saveError    = '';
  }

  /* ── Edit ── */

  openEdit(task: any): void {
    this.editForm = {
      id:             task.id,
      title:          task.title,
      description:    task.description ?? '',
      status:         task.status,
      priority:       task.priority,
      dueDate:        task.dueDate ?? '',
      estimatedHours: task.estimatedHours,
      projectId:      task.projectId,
      assignedToId:   task.assignedToId ?? null,
      requiredSkills: task.requiredSkills ? [...task.requiredSkills] : []
    };
    this.submitted    = false;
    this.saveSuccess  = false;
    this.saveError    = '';
    this.bsEditModal.show();
  }

  updateTask(): void {
    this.submitted = true;
    if (!this.editForm.title || !this.editForm.projectId) return;

    this.saving      = true;
    this.saveError   = '';
    this.saveSuccess = false;

    const payload = {
      ...this.editForm,
      projectId:      Number(this.editForm.projectId),
      assignedToId:   this.editForm.assignedToId ? Number(this.editForm.assignedToId) : null,
      requiredSkills: this.editForm.requiredSkills ?? []
    };



    this.taskService.updateTask(payload).subscribe({
      next: updated => {
        console.log('RÉPONSE COMPLÈTE:', JSON.stringify(updated));
        this.saving      = false;
        this.saveSuccess = true;
        // Mise à jour locale immédiate
        const i = this.tasks.findIndex(t => t.id === updated.id);
        if (i !== -1) this.tasks[i] = updated
        this.tasks = [...this.tasks]; // trigger change detection
        this.applyFilters();
        this.taskState.updateTask(updated);
        setTimeout(() => { this.bsEditModal.hide(); this.resetEditForm(); }, 1200);
      },
      error: err => {
        this.saving    = false;
        this.saveError = err?.error?.message || err?.message || 'Error updating task.';
      }
    });

  }

  resetEditForm(): void {
    this.editForm     = this.emptyForm();
    this.submitted    = false;
    this.saveSuccess  = false;
    this.saveError    = '';
  }

  /* ── Delete ── */

  confirmDelete(task: any): void {
    if (!confirm(`Delete the task "${task.title}" ?`)) return;
    this.taskService.deleteTask(task.id).subscribe({
      next: () => {
        this.tasks = this.tasks.filter(t => t.id !== task.id);
        this.taskState.removeTask(task.id);
        this.applyFilters();
      },
      error: () => alert('Failed to delete task.')
    });
  }

  /* ── emptyForm ── */

  private emptyForm(): any {
    return {
      title: '', description: '',
      status: 'TODO', priority: 'MEDIUM',
      projectId: undefined, assignedToId: null,
      estimatedHours: undefined, dueDate: '',
      requiredSkills: []
    };
  }
}
