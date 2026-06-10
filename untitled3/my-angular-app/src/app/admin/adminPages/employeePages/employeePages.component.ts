import { Component } from '@angular/core';
import {SkillService} from '../../../shared/service/skill.service';
import {EmployeeService} from '../../../shared/service/employee.service';
import {EmployeeDto,ExperienceLevel} from '../../../shared/model/EmployeeDto';
import {DepartmentDto} from '../../../shared/model/departmentDto';
import {UserDto,Role} from '../../../shared/model/userDto';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {CommonModule} from '@angular/common';
import { PaginationComponent } from '../../../shared/pagination/pagination.component';

type ModalMode = 'create' | 'edit' | 'detail' | 'delete' | null;

@Component({
  selector: 'app-employee-pages',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule,PaginationComponent],
  templateUrl: './employeePages.component.html',
  styleUrl: './employeePages.component.scss'
})



export class EmployeePagesComponent {

  //// pagination
  currentPage = 1;
  pageSize    = 9;
  filteredEmployees: any[] = [];
  get paginatedEmployees(): any[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filteredEmployees.slice(start, start + this.pageSize);
  }

  onPageChange(page: number): void {
    this.currentPage = page;
  }

  /* ── Data ── */
  employees:   EmployeeDto[]   = [];
  departments: DepartmentDto[] = []
  filtered:    EmployeeDto[]   = [];

  /* ── UI State ── */
  loading  = false;
  saving   = false;
  deleting = false;
  error    = '';
  success  = '';

  /* ── Filters ── */
  searchTerm    = '';
  filterRole:   Role | ''            = '';
  filterExp:    ExperienceLevel | '' = '';
  filterDept    = '';
  filterStatus: 'all' | 'active' | 'inactive' = 'all';

  /* ── Modal ── */
  modalMode:        ModalMode    = null;
  selectedEmployee: EmployeeDto | null = null;

  /* ── Form ── */
  form!: FormGroup;

  /* ── Enum options ── */
  readonly experiences: ExperienceLevel[] = ['JUNIOR', 'MID', 'SENIOR', 'LEAD'];

  availableSkills: any[]                      = [];
  skillsByCategory: Record<string, any[]>     = {};
  availableCategories: string[]               = [];
  selectedCategory: string                    = '';

  constructor(
    private employeeService: EmployeeService,
    private fb: FormBuilder,
    private skillService: SkillService,
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadData();
    this.loadSkills();
  }

  private loadSkills(): void {
    this.skillService.findAll().subscribe({
      next: data => {
        this.availableSkills = data ?? [];

        // Grouper par catégorie
        this.skillsByCategory = {};
        this.availableSkills.forEach(s => {
          if (!this.skillsByCategory[s.category]) {
            this.skillsByCategory[s.category] = [];
          }
          this.skillsByCategory[s.category].push(s);
        });

        this.availableCategories = Object.keys(this.skillsByCategory).sort();
      },
      error: err => console.error('Erreur chargement compétences', err)
    });
  }

// ── Getter : skills de la catégorie sélectionnée ─────
  get skillsOfSelectedCategory(): any[] {
    if (!this.selectedCategory) return [];
    return this.skillsByCategory[this.selectedCategory] ?? [];
  }

// ── Helpers ──────────────────────────────────────────
  getSkillName(id: number): string {
    return this.availableSkills.find(s => s.id === id)?.name ?? '—';
  }

  isSkillSelected(id: number): boolean {
    return (this.form.value.skillIds ?? []).includes(id);
  }

  toggleSkill(id: number): void {
    const current: number[] = this.form.value.skillIds ?? [];
    const updated = current.includes(id)
      ? current.filter(x => x !== id)
      : [...current, id];
    this.form.patchValue({ skillIds: updated });
  }

  /* ── Form ── */
  private buildForm(): void {
    this.form = this.fb.group({
      firstName:       ['', [Validators.required, Validators.minLength(2)]],
      lastName:        ['', [Validators.required, Validators.minLength(2)]],
      email:           ['', [Validators.required, Validators.email]],
      password:        [''],
      role:            ['EMPLOYEE', Validators.required],
      isActive:        [true],
      jobTitle:        ['', Validators.required],
      experienceLevel: ['JUNIOR', Validators.required],
      hireDate:        ['', Validators.required],
      userId:          [null],
      departmentId:    [null],
      skillIds:        [[]]   // tableau d'ids sélectionnés
    });
  }

  /* ── Load ── */
  loadData(): void {
    console.log('eeeelooooo')
    this.loading = true;
    this.error   = '';

    this.employeeService.getAllEmployees().subscribe({
      next: data => {
        this.employees = data;
        this.applyFilters();
        this.loading = false;
        console.log('Premier employé :', this.employees[0]);
        console.log('userDto :', this.employees[0]?.userDto);
      },
      error: () => {
        this.error   = 'Erreur lors du chargement des employés.';
        this.loading = false;
      }
    });

    this.employeeService.getAllDepartments().subscribe({
      next: data => this.departments = data,
      error: ()  => {}
    });
  }

  /* ── Filters ── */
  applyFilters(): void {
    const term = this.searchTerm.toLowerCase().trim();
    this.filtered = this.employees.filter(e => {
      const matchSearch =
        !term ||
        e.userDto.firstName.toLowerCase().includes(term) ||
        e.userDto.lastName.toLowerCase().includes(term)  ||
        e.userDto.email.toLowerCase().includes(term)     ||
        e.jobTitle.toLowerCase().includes(term);

      const matchExp    = !this.filterExp  || e.experienceLevel === this.filterExp;
      const matchDept   = !this.filterDept || String(e.departmentId) === this.filterDept;
      const matchStatus =
        this.filterStatus === 'all'     ||
        (this.filterStatus === 'active'   &&  e.userDto.isActive) ||
        (this.filterStatus === 'inactive' && !e.userDto.isActive);

      return matchSearch && matchExp && matchDept && matchStatus;
    });
  }

  clearFilters(): void {
    this.searchTerm   = '';
    this.filterRole   = '';
    this.filterExp    = '';
    this.filterDept   = '';
    this.filterStatus = 'all';
    this.applyFilters();
  }

  /* ── Modal helpers ── */
  openCreate(): void {
    console.log('Opening create modal for employee');
    this.modalMode = 'create';
    this.error     = '';
    this.success   = '';
    this.selectedCategory = '';
    this.form.reset({ role: 'EMPLOYEE', isActive: true, experienceLevel: 'JUNIOR',
      departmentId: null, userId: null, skillIds: [] });
    this.form.get('password')!.setValidators([Validators.required, Validators.minLength(6)]);
    this.form.get('password')!.updateValueAndValidity();
  }

  openEdit(emp: EmployeeDto): void {
    console.log('Opening edit modal for employee', emp);
    console.log('Edit employee', emp);
    this.modalMode        = 'edit';
    this.selectedEmployee = emp;
    this.selectedCategory = '';
    this.error            = '';
    this.success          = '';
    this.form.get('password')!.clearValidators();
    this.form.get('password')!.updateValueAndValidity();
    this.form.patchValue({
      firstName:       emp.userDto.firstName,
      lastName:        emp.userDto.lastName,
      email:           emp.userDto.email,
      password:        '',
      role:            emp.userDto.role,
      isActive:        emp.userDto.isActive,
      jobTitle:        emp.jobTitle,
      experienceLevel: emp.experienceLevel,
      hireDate:        emp.hireDate,
      departmentId:    emp.departmentId,
      skillIds:        emp.skillIds ?? []
    });
  }

  openDetail(emp: EmployeeDto): void {
    this.selectedEmployee = emp;
    this.modalMode        = 'detail';
  }

  openDelete(emp: EmployeeDto): void {
    this.selectedEmployee = emp;
    this.modalMode        = 'delete';
    this.error            = '';
  }

  closeModal(): void {
    this.modalMode        = null;
    this.selectedEmployee = null;
    this.success          = '';
    this.error            = '';
  }



  /* ── Save (Create / Edit) ── */
  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }

    const v = this.form.value;
    this.saving = true;
    this.error = '';
    this.success = '';

    if (this.modalMode === 'create') {
      /* ─── POST /api/employee/add ─── */
      const createPayload: EmployeeDto = {
        userDto: {
          firstName: v.firstName,
          lastName: v.lastName,
          email: v.email,
          password: v.password,
          role: 'EMPLOYEE',
          isActive: v.isActive
        },
        jobTitle: v.jobTitle,
        skillIds: v.skillIds ?? [],
        experienceLevel: v.experienceLevel,
        hireDate: v.hireDate,
        departmentId: v.departmentId || null,
      };

      console.log('Payload envoyé:', createPayload);

      this.employeeService.createEmployee(createPayload).subscribe({
        next: saved => {
          console.log('Employé créé', saved);
          this.employees.unshift(saved);
          this.applyFilters();
          this.saving = false;
          this.success = 'Employé créé avec succès !';
          setTimeout(() => this.closeModal(), 1200);
        },
        error: err => {
          this.saving = false;
          this.error = err?.error?.message || 'Erreur lors de la création.';
        }
      });

    } else {
      /* ─── PUT /api/employee/update ─── */
      const updatePayload: EmployeeDto = {
        id: this.selectedEmployee!.id,
        userDto: {
          id: this.selectedEmployee!.userDto.id,
          firstName: v.firstName,
          lastName: v.lastName,
          email: v.email,
          password: v.password || undefined,  // Ne pas envoyer si vide
          role: v.role,
          isActive: v.isActive
        },
        jobTitle: v.jobTitle,
        experienceLevel: v.experienceLevel,
        hireDate: v.hireDate,
        departmentId: v.departmentId || null,
        skillIds: v.skillIds ?? []
      };

      this.employeeService.updateEmployee(updatePayload).subscribe({
        next: saved => {
          const idx = this.employees.findIndex(e => e.id === saved.id);
          if (idx !== -1) this.employees[idx] = saved;
          this.applyFilters();
          this.saving = false;
          this.success = 'Employé mis à jour avec succès !';
          setTimeout(() => this.closeModal(), 1200);
        },
        error: err => {
          this.saving = false;
          this.error = err?.error?.message || 'Erreur lors de la mise à jour.';
        }
      });
    }
  }

  /* ── Delete ── */
  confirmDelete(): void {
    if (!this.selectedEmployee || !this.selectedEmployee.id) return;
    this.deleting = true;
    this.employeeService.deleteEmployee(this.selectedEmployee.id).subscribe({
      next: () => {
        this.employees = this.employees.filter(e => e.id !== this.selectedEmployee!.id);
        this.applyFilters();
        this.deleting = false;
        this.closeModal();
      },
      error: err => {
        this.deleting = false;
        this.error    = err?.error?.message || 'Impossible de supprimer cet employé.';
      }
    });
  }

  /* ── Helpers ── */
  getInitials(emp: EmployeeDto): string {
    return `${emp.userDto.firstName?.[0] ?? ''}${emp.userDto.lastName?.[0] ?? ''}`.toUpperCase();
  }

  getAvatarColor(emp: EmployeeDto): string {
    const colors = ['#3b5bdb','#7c3aed','#0d9488','#f97316','#ef4444','#22c55e'];
    return colors[(emp.id || 0) % colors.length];
  }

  getDepartmentName(id: number | null): string {
    if (!id) return '—';
    return this.departments.find(d => d.id === id)?.name ?? '—';
  }

  getSkillNames(ids: number[]): string {
    if (!ids?.length) return '—';
    return ids
      .map(id => this.availableSkills.find(s => s.id === id)?.name ?? '')
      .filter(Boolean)
      .join(', ');
  }

  isInvalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c && c.invalid && (c.dirty || c.touched));
  }

  trackById(_: number, e: EmployeeDto): number {
    return e.id ?? 0;
  }

  get totalCount():    number { return this.employees.length; }
  get activeCount():   number { return this.employees.filter(e => e.userDto?.isActive === true).length; }
  get inactiveCount(): number { return this.employees.filter(e => e.userDto?.isActive !== true).length; }
}
