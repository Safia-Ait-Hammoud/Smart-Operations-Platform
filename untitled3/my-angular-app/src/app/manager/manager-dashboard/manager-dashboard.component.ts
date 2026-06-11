import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { DashboardService, DashboardStats } from '../Dashbaord-services/Dashboard.service';
import { AuthService } from '../../login/auth-services/auth.service';

@Component({
  selector: 'app-manager-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './manager-dashboard.component.html',
  styleUrls: ['./manager-dashboard.component.scss']
})
export class ManagerDashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  loading  = true;
  error    = false;
  userName = '';
  userId: number | null = null;

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user || user.role !== 'MANAGER') {
      this.router.navigate(['/unauthorized']);
      return;
    }
    this.userName = `${user.firstName} ${user.lastName}`;
    this.userId   = user.id;

    this.dashboardService.getManagerStats(this.userId!).subscribe({
      next:  (data) => { this.stats = data; this.loading = false; },
      error: ()     => { this.error = true;  this.loading = false; }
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
