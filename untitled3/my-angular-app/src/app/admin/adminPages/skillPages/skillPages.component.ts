import { Component, OnInit } from '@angular/core';
import { CommonModule }      from '@angular/common';
import { FormsModule }       from '@angular/forms';
import { SkillService, SkillDto, SkillCreateDto } from '../../../shared/service/skill.service';
import { PaginationComponent } from '../../../shared/pagination/pagination.component';

type Mode = 'list' | 'create' | 'edit';

@Component({
  selector: 'app-skill-pages',
  standalone: true,
  imports: [CommonModule, FormsModule, PaginationComponent],
  templateUrl: './skillPages.component.html',
  styleUrls: ['./skillPages.component.scss']
})
export class SkillPagesComponent implements OnInit {

  /* ── state ── */
  skills:    SkillDto[] = [];
  filtered:  SkillDto[] = [];
  loading  = true;
  saving   = false;
  deleting: number | null = null;
  mode: Mode = 'list';
  toast: { msg: string; type: 'success' | 'error' } | null = null;

  /* ── filters ── */
  searchTerm = '';
  filterCat  = '';
  categories: string[] = [];

  /* ── form ── */
  form: SkillDto | SkillCreateDto = { name: '', category: '' };
  editId: number | null = null;

  /* ── modal ── */
  confirmDelete: SkillDto | null = null;

  // ── pagination ──────────────────────
  currentPage = 1;
  pageSize    = 9;

  get paginatedSkills(): SkillDto[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filtered.slice(start, start + this.pageSize);
  }

  onPageChange(page: number): void {
    this.currentPage = page;
  }

  constructor(private skillService: SkillService) {}

  ngOnInit(): void { this.load(); }

  /* ════ DATA ════ */
  load(): void {
    this.loading = true;
    this.skillService.findAll().subscribe({
      next: (data) => {
        this.skills    = data;
        this.categories = [...new Set(data.map(s => s.category))].sort();
        this.applyFilter();
        this.loading = false;
      },
      error: () => { this.loading = false; this.showToast('Erreur de chargement', 'error'); }
    });
  }

  applyFilter(): void {
    let res = [...this.skills];
    if (this.searchTerm.trim())
      res = res.filter(s => s.name.toLowerCase().includes(this.searchTerm.toLowerCase()));
    if (this.filterCat)
      res = res.filter(s => s.category === this.filterCat);
    this.filtered = res;
    this.currentPage = 1;
  }

  /* ════ CRUD ════ */
  openCreate(): void {
    this.form   = { name: '', category: '' };
    this.editId = null;
    this.mode   = 'create';
  }

  openEdit(skill: SkillDto): void {
    this.form   = { ...skill };
    this.editId = skill.id;
    this.mode   = 'edit';
  }

  save(): void {
    if (!this.form.name.trim() || !this.form.category.trim()) {
      this.showToast('Veuillez remplir tous les champs.', 'error'); return;
    }
    this.saving = true;

    const obs = this.editId !== null
      ? this.skillService.update({ ...(this.form as SkillDto), id: this.editId })
      : this.skillService.create(this.form as SkillCreateDto);

    obs.subscribe({
      next: () => {
        this.showToast(this.editId ? 'Skill mis à jour ✓' : 'Skill créé ✓', 'success');
        this.saving = false;
        this.mode   = 'list';
        this.load();
      },
      error: () => { this.saving = false; this.showToast('Erreur lors de l\'enregistrement', 'error'); }
    });
  }

  askDelete(skill: SkillDto): void { this.confirmDelete = skill; }

  confirmDel(): void {
    if (!this.confirmDelete) return;
    this.deleting = this.confirmDelete.id;
    this.skillService.delete(this.confirmDelete.id).subscribe({
      next: () => {
        this.showToast('Skill supprimé ✓', 'success');
        this.deleting      = null;
        this.confirmDelete = null;
        this.load();
      },
      error: () => { this.deleting = null; this.showToast('Erreur lors de la suppression', 'error'); }
    });
  }

  cancelDel(): void { this.confirmDelete = null; }
  cancel():    void { this.mode = 'list'; }

  /* ════ TOAST ════ */
  private toastTimer: any;
  showToast(msg: string, type: 'success' | 'error'): void {
    clearTimeout(this.toastTimer);
    this.toast = { msg, type };
    this.toastTimer = setTimeout(() => this.toast = null, 3200);
  }

  /* ════ HELPERS ════ */
  get categoryColors(): Record<string, string> {
    const palette = ['#6366f1','#0ea5e9','#10b981','#f59e0b','#ef4444','#8b5cf6','#ec4899','#14b8a6'];
    const map: Record<string, string> = {};
    this.categories.forEach((c, i) => map[c] = palette[i % palette.length]);
    return map;
  }
}
