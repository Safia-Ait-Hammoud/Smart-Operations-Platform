import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface DashboardStats {
  totalProjects: number;
  totalTasks: number;
  completedTasks: number;
  pendingTasks: number;
  inProgressTasks: number;
  totalEmployees: number;
  completionRate: number;
  taskCompletionRate: number;
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private base = `${environment.apiUrl}/dashboard`;

  constructor(private http: HttpClient) {}

  getGlobalStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.base}/stats`);
  }

  getManagerStats(managerId: number): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.base}/stats/manager/${managerId}`);
  }

  getEmployeeStats(employeeId: number): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.base}/stats/employee/${employeeId}`);
  }
}
