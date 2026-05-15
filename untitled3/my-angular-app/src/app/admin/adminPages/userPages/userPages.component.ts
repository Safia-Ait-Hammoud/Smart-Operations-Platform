import { Component, OnInit } from '@angular/core';
import { UserDto, Role } from '../../../shared/model/userDto';
import { UserService } from '../../../shared/service/user.service';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { PaginationComponent } from '../../../shared/pagination/pagination.component';

type ModalMode = 'create' | 'edit' | 'detail' | 'delete' | null;

@Component({
  selector: 'app-user-pages',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule,PaginationComponent],
  templateUrl: './userPages.component.html',
  styleUrl: './userPages.component.scss'
})
export class UserPagesComponent implements OnInit {

  /* ── Data ── */
  users:    UserDto[] = [];
  filtered: UserDto[] = [];

  /* ── UI State ── */
  loading  = false;
  saving   = false;
  deleting = false;
  error    = '';
  success  = '';

  /* ── Filters ── */
  searchTerm    = '';
  filterRole:   Role | '' = '';
  filterStatus: 'all' | 'active' | 'inactive' = 'all';

  /* ── Modal ── */
  modalMode:    ModalMode  = null;
  selectedUser: UserDto | null = null;

  /* ── Form ── */
  form!: FormGroup;

  /* ── Enum options ── */
  readonly roles: Role[] = ['ADMIN', 'MANAGER', 'HR'];

  // ── pagination ──────────────────
  currentPage = 1;
  pageSize    = 9;

  get paginatedUsers(): UserDto[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filtered.slice(start, start + this.pageSize);
  }

  onPageChange(page: number): void {
    this.currentPage = page;
  }

  constructor(
    private userService: UserService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadData();
  }

  /* ── Form ── */
  private buildForm(): void {
    this.form = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName:  ['', [Validators.required, Validators.minLength(2)]],
      email:     ['', [Validators.required, Validators.email]],
      password:  [''],
      role:      ['EMPLOYEE', Validators.required],
      isActive:  [true]
    });
  }

  /* ── Load ── */
  loadData(): void {
    this.loading = true;
    this.error   = '';
    this.userService.getAllUsers().subscribe({
      next: data => {
        this.users = (data ?? []).filter(u => u.role !== 'EMPLOYEE');
        this.applyFilters();
        this.loading = false;
      },
      error: () => {
        this.error   = 'Erreur lors du chargement des utilisateurs.';
        this.loading = false;
      }
    });
  }

  /* ── Filters ── */
  applyFilters(): void {
    const term = this.searchTerm.toLowerCase().trim();
    this.filtered = this.users.filter(u => {
      const matchSearch =
        !term ||
        u.firstName.toLowerCase().includes(term) ||
        u.lastName.toLowerCase().includes(term)  ||
        u.email.toLowerCase().includes(term);

      const matchRole   = !this.filterRole   || u.role === this.filterRole;
      const matchStatus =
        this.filterStatus === 'all' ||
        (this.filterStatus === 'active'   &&  u.isActive) ||
        (this.filterStatus === 'inactive' && !u.isActive);

      return matchSearch && matchRole && matchStatus;
    });
    this.currentPage = 1; // ← reset à chaque filtre
  }

  clearFilters(): void {
    this.searchTerm   = '';
    this.filterRole   = '';
    this.filterStatus = 'all';
    this.applyFilters();
  }

  /* ── Modal helpers ── */
  openCreate(): void {
    this.modalMode = 'create';
    this.error     = '';
    this.success   = '';
    this.form.reset({ role: 'EMPLOYEE', isActive: true });
    this.form.get('password')!.setValidators([Validators.required, Validators.minLength(6)]);
    this.form.get('password')!.updateValueAndValidity();
  }

  openEdit(user: UserDto): void {
    this.modalMode    = 'edit';
    this.selectedUser = user;
    this.error        = '';
    this.success      = '';
    this.form.get('password')!.clearValidators();
    this.form.get('password')!.updateValueAndValidity();
    this.form.patchValue({
      firstName: user.firstName,
      lastName:  user.lastName,
      email:     user.email,
      password:  '',
      role:      user.role,
      isActive:  user.isActive
    });
  }

  openDetail(user: UserDto): void {
    this.selectedUser = user;
    this.modalMode    = 'detail';
  }

  openDelete(user: UserDto): void {
    this.selectedUser = user;
    this.modalMode    = 'delete';
    this.error        = '';
  }

  closeModal(): void {
    this.modalMode    = null;
    this.selectedUser = null;
    this.success      = '';
    this.error        = '';
  }

  /* ── Save ── */
  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }

    const v = this.form.value;
    this.saving  = true;
    this.error   = '';
    this.success = '';

    if (this.modalMode === 'create') {
      const payload: UserDto = {
        firstName: v.firstName,
        lastName:  v.lastName,
        email:     v.email,
        password:  v.password,
        role:      v.role,
        isActive:  v.isActive
      };

      this.userService.createUser(payload).subscribe({
        next: saved => {
          this.users.unshift(saved);
          this.applyFilters();
          this.saving  = false;
          this.success = 'Utilisateur créé avec succès !';
          setTimeout(() => this.closeModal(), 1200);
        },
        error: err => {
          this.saving = false;
          this.error  = err?.error?.message || 'Erreur lors de la création.';
        }
      });

    } else {
      const payload: UserDto = {
        id:        this.selectedUser!.id,
        firstName: v.firstName,
        lastName:  v.lastName,
        email:     v.email,
        password:  v.password || undefined,
        role:      v.role,
        isActive:  v.isActive
      };

      this.userService.updateUser(payload).subscribe({
        next: saved => {
          const idx = this.users.findIndex(u => u.id === saved.id);
          if (idx !== -1) this.users[idx] = saved;
          this.applyFilters();
          this.saving  = false;
          this.success = 'Utilisateur mis à jour avec succès !';
          setTimeout(() => this.closeModal(), 1200);
        },
        error: err => {
          this.saving = false;
          this.error  = err?.error?.message || 'Erreur lors de la mise à jour.';
        }
      });
    }
  }

  /* ── Delete ── */
  confirmDelete(): void {
    if (!this.selectedUser?.id) return;
    this.deleting = true;
    this.userService.deleteUser(this.selectedUser.id).subscribe({
      next: () => {
        this.users = this.users.filter(u => u.id !== this.selectedUser!.id);
        this.applyFilters();
        this.deleting = false;
        this.closeModal();
      },
      error: err => {
        this.deleting = false;
        this.error    = err?.error?.message || 'Impossible de supprimer cet utilisateur.';
      }
    });
  }

  /* ── Helpers ── */
  getInitials(u: UserDto): string {
    return `${u.firstName?.[0] ?? ''}${u.lastName?.[0] ?? ''}`.toUpperCase();
  }

  getAvatarColor(u: UserDto): string {
    const colors = ['#3b5bdb','#7c3aed','#0d9488','#f97316','#ef4444','#22c55e'];
    return colors[(u.id || 0) % colors.length];
  }

  isInvalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c && c.invalid && (c.dirty || c.touched));
  }

  trackById(_: number, u: UserDto): number { return u.id ?? 0; }

  get totalCount():    number { return this.users.length; }
  get activeCount():   number { return this.users.filter(u => u.isActive === true).length; }
  get inactiveCount(): number { return this.users.filter(u => u.isActive !== true).length; }
}
