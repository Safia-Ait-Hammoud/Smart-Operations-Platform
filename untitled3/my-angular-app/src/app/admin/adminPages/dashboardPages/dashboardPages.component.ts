import { Component, OnInit, AfterViewInit, ViewChild, ElementRef, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { Router } from '@angular/router';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard-pages',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboardPages.component.html',
  styleUrls: ['./dashboardPages.component.scss']
})
export class DashboardPagesComponent implements OnInit, AfterViewInit, OnDestroy {

  @ViewChild('deptChart') deptChartRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('skillChart') skillChartRef!: ElementRef<HTMLCanvasElement>;

  private deptChartInstance: Chart | null = null;
  private skillChartInstance: Chart | null = null;

  stats = {
    totalUsers:  0,
    employees:   0,
    managers:    0,
    hrUsers:     0,
    admins:      0,
    departments: 0,
    skills:      0
  };

  departments: { name: string; count: number; color: string }[] = [];
  topSkills:   { name: string; count: number }[] = [];
  loading = true;
  chartsReady = false;

  constructor(private router: Router, private http: HttpClient) {}

  ngOnInit(): void { this.loadStats(); }

  ngAfterViewInit(): void { this.chartsReady = true; }

  loadStats(): void {
    forkJoin({
      users:       this.http.get<any[]>('http://localhost:8081/api/user/all'),
      employees:   this.http.get<any[]>('http://localhost:8081/api/employee/all'),
      departments: this.http.get<any[]>('http://localhost:8081/api/department/all'),
      skills:      this.http.get<any[]>('http://localhost:8081/api/skill/all'),
    }).subscribe({
      next: ({ users, employees, departments, skills }) => {
        this.stats.totalUsers  = users.length;
        this.stats.employees   = employees.length;
        this.stats.managers    = users.filter(u => u.role === 'MANAGER').length;
        this.stats.hrUsers     = users.filter(u => u.role === 'HR').length;
        this.stats.admins      = users.filter(u => u.role === 'ADMIN').length;
        this.stats.departments = departments.length;
        this.stats.skills      = skills.length;

        this.buildDepartments(employees, departments);
        this.buildTopSkills(skills);

        this.loading = false;

        setTimeout(() => this.renderCharts(), 100);
      },
      error: () => { this.loading = false; }
    });
  }

  // Adapte selon la structure exacte de tes objets employee/department
  buildDepartments(employees: any[], departments: any[]): void {
    const colors = ['#3b5bdb', '#7c3aed', '#22c55e', '#0d9488', '#f97316',
      '#ef4444', '#f59e0b', '#06b6d4', '#84cc16', '#ec4899'];

    this.departments = departments.map((dept, i) => {
      const count = employees.filter(e =>
        e.department?.id === dept.id || e.departmentId === dept.id
      ).length;
      return {
        name:  dept.name,
        count,
        color: colors[i % colors.length]
      };
    }).sort((a, b) => b.count - a.count);
  }

  buildTopSkills(skills: any[]): void {
    // Si chaque skill est une entrée distincte avec un nom, on compte les occurrences
    const countMap = new Map<string, number>();
    skills.forEach(s => {
      const name = s.name || s.skillName || s.label || 'Inconnu';
      countMap.set(name, (countMap.get(name) || 0) + 1);
    });

    this.topSkills = Array.from(countMap.entries())
      .map(([name, count]) => ({ name, count }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 12);
  }

  renderCharts(): void {
    this.renderDeptChart();
    this.renderSkillChart();
  }

  renderDeptChart(): void {
    if (!this.deptChartRef) return;
    if (this.deptChartInstance) this.deptChartInstance.destroy();

    this.deptChartInstance = new Chart(this.deptChartRef.nativeElement, {
      type: 'doughnut',
      data: {
        labels: this.departments.map(d => d.name),
        datasets: [{
          data:            this.departments.map(d => d.count),
          backgroundColor: this.departments.map(d => d.color),
          borderWidth: 0,
          hoverOffset: 4
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '68%',
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              label: ctx => ' ' + ctx.label + ' : ' + ctx.parsed + ' employees'
            }
          }
        }
      }
    });
  }

  renderSkillChart(): void {
    if (!this.skillChartRef) return;
    if (this.skillChartInstance) this.skillChartInstance.destroy();

    const top8 = this.topSkills.slice(0, 8);
    const barColors = ['#3b5bdb','#3b5bdb','#7c3aed','#7c3aed',
      '#0d9488','#0d9488','#22c55e','#22c55e'];

    this.skillChartInstance = new Chart(this.skillChartRef.nativeElement, {
      type: 'bar',
      data: {
        labels: top8.map(s => s.name),
        datasets: [{
          data:            top8.map(s => s.count),
          backgroundColor: barColors.slice(0, top8.length),
          borderRadius: 4,
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: {
            grid: { display: false },
            ticks: { font: { size: 11 }, color: '#94a3b8' }
          },
          y: {
            beginAtZero: true,
            grid: { color: 'rgba(0,0,0,0.05)' },
            ticks: { font: { size: 11 }, color: '#94a3b8', stepSize: 1 }
          }
        }
      }
    });
  }

  deptBarWidth(count: number): string {
    const max = Math.max(...this.departments.map(d => d.count), 1);
    return Math.round((count / max) * 100) + '%';
  }

  deptPct(count: number): string {
    const total = this.departments.reduce((s, d) => s + d.count, 0) || 1;
    return Math.round((count / total) * 100) + '%';
  }

  isTopThree(index: number): boolean { return index < 3; }

  logout(): void {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    this.router.navigate(['/login']);
  }

  ngOnDestroy(): void {
    this.deptChartInstance?.destroy();
    this.skillChartInstance?.destroy();
  }
}
