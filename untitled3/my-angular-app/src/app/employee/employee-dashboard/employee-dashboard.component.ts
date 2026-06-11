import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { DashboardService, DashboardStats } from '../Dashboard-services/Dashboard.service';
import { AuthService } from '../../login/auth-services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './employee-dashboard.component.html',
  styleUrls: ['./employee-dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  loading = true;
  error = false;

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

    this.userName = `${user.firstName} ${user.lastName}`;
    this.userId   = user.id;

    this.loadStats();
  }

  loadStats(): void {
    this.loading = true;
    this.error   = false;

    this.dashboardService.getEmployeeStats(this.userId!).subscribe({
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
    return Math.round(this.stats?.taskCompletionRate ?? 0);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
