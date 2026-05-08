import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {Router, RouterModule} from '@angular/router';
import { DashboardService, DashboardStats } from './Dashbaord-services/Dashboard.service';
import { AuthService } from '../login/auth-services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule , RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  loading = true;
  error = false;

  userRole: string = '';
  userName: string = '';
  userId: number | null = null;

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user) {
      this.router.navigate(['/login']);
      return;
    }

    this.userRole = user.role;
    this.userName = `${user.firstName} ${user.lastName}`;
    this.userId   = user.id;

    this.loadStats();
  }

  loadStats(): void {
    this.loading = true;
    this.error   = false;

    let stats$;

    if (this.userRole === 'EMPLOYEE') {
      stats$ = this.dashboardService.getEmployeeStats(this.userId!);
    } else if (this.userRole === 'MANAGER') {
      stats$ = this.dashboardService.getManagerStats(this.userId!);
    } else {
      stats$ = this.dashboardService.getGlobalStats();
    }

    stats$.subscribe({
      next: (data) => {
        this.stats   = data;
        this.loading = false;
      },
      error: () => {
        this.error   = true;
        this.loading = false;
      }
    });
  }

  get completionPercent(): number {
    return Math.round(this.stats?.completionRate ?? 0);
  }

  get roleLabel(): string {
    const map: Record<string, string> = {
      EMPLOYEE: 'Employee',
      MANAGER: 'Manager',
      RH: 'HR'
    };
    return map[this.userRole] ?? this.userRole;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
