import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DepartmentService } from '../../../shared/service/department.service';
import {DepartmentDto} from '../../../shared/model/departmentDto';

@Component({
  selector: 'app-department-pages',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './departmentPages.component.html',
  styleUrls: ['./departmentPagescomponent.scss']
})
export class DepartmentPagesComponent implements OnInit {

  departments: DepartmentDto[] = [];
  filtered:    DepartmentDto[] = [];

  loading = true;
  error   = false;

  searchTerm = '';

  // Modals
  showCreate = false;
  showEdit   = false;
  showDelete = false;
  showDetail = false;

  selectedDept: DepartmentDto | null = null;
  saving  = false;
  deleting = false;
  alertMsg = '';
  alertType: 'success' | 'danger' = 'success';

  form: DepartmentDto = { name: '' };
  formErrors: any  = {};

  constructor(private deptService: DepartmentService) {}

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.error   = false;
    this.deptService.getAll().subscribe({
      next: (data) => {
        this.departments = data;
        this.applyFilter();
        this.loading = false;
      },
      error: () => { this.error = true; this.loading = false; }
    });
  }

  applyFilter(): void {
    const q = this.searchTerm.toLowerCase().trim();
    this.filtered = q
      ? this.departments.filter(d => d.name?.toLowerCase().includes(q))
      : [...this.departments];
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.applyFilter();
  }

  // ── Stats ──
  get totalDepts()      { return this.departments.length; }
  get totalEmployees()  { return this.departments.reduce((s, d) => s + (d.employeeCount ?? 0), 0); }
  get emptyDepts()      { return this.departments.filter(d => (d.employeeCount ?? 0) === 0).length; }

  // ── Helpers ──
  initials(name?: string): string {
    if (!name) return '?';
    return name.split(' ').map(w => w[0]).join('').substring(0, 2).toUpperCase();
  }

  avatarColor(name?: string): string {
    const colors = ['#3b5bdb','#7c3aed','#0d9488','#f97316','#ef4444','#16a34a','#be185d','#ca8a04'];
    const i = (name?.charCodeAt(0) ?? 0) % colors.length;
    return colors[i];
  }

  formatDate(dt?: string): string {
    if (!dt) return '—';
    return new Date(dt).toLocaleDateString('fr-FR');
  }

  // ── Create ──
  openCreate(): void {
    this.form = { name: '' };
    this.formErrors = {};
    this.alertMsg = '';
    this.showCreate = true;
  }

  submitCreate(): void {
    if (!this.validateForm()) return;
    this.saving = true;
    this.deptService.create(this.form).subscribe({
      next: () => {
        this.saving = false;
        this.showCreate = false;
        this.showAlert('Département créé avec succès.', 'success');
        this.load();
      },
      error: () => {
        this.saving = false;
        this.showAlert('Erreur lors de la création.', 'danger');
      }
    });
  }

  // ── Edit ──
  openEdit(dept: DepartmentDto): void {
    this.selectedDept = dept;
    this.form = { ...dept };
    this.formErrors = {};
    this.alertMsg = '';
    this.showEdit = true;
  }

  submitEdit(): void {
    if (!this.validateForm()) return;
    this.saving = true;
    this.deptService.update(this.form).subscribe({
      next: () => {
        this.saving = false;
        this.showEdit = false;
        this.showAlert('Département modifié avec succès.', 'success');
        this.load();
      },
      error: () => {
        this.saving = false;
        this.showAlert('Erreur lors de la modification.', 'danger');
      }
    });
  }

  // ── Delete ──
  openDelete(dept: DepartmentDto): void {
    this.selectedDept = dept;
    this.showDelete = true;
  }

  confirmDelete(): void {
    if (!this.selectedDept?.id) return;
    this.deleting = true;
    this.deptService.deleteById(this.selectedDept.id).subscribe({
      next: () => {
        this.deleting = false;
        this.showDelete = false;
        this.showAlert('Département supprimé.', 'success');
        this.load();
      },
      error: () => {
        this.deleting = false;
        this.showAlert('Erreur lors de la suppression.', 'danger');
      }
    });
  }

  // ── Detail ──
  openDetail(dept: DepartmentDto): void {
    this.selectedDept = dept;
    this.showDetail = true;
  }

  // ── Validation ──
  validateForm(): boolean {
    this.formErrors = {};
    if (!this.form.name?.trim()) {
      this.formErrors['name'] = 'Le nom est requis.';
    }
    return Object.keys(this.formErrors).length === 0;
  }

  showAlert(msg: string, type: 'success' | 'danger'): void {
    this.alertMsg  = msg;
    this.alertType = type;
    setTimeout(() => this.alertMsg = '', 3500);
  }

  closeAll(): void {
    this.showCreate = false;
    this.showEdit   = false;
    this.showDelete = false;
    this.showDetail = false;
  }
}
