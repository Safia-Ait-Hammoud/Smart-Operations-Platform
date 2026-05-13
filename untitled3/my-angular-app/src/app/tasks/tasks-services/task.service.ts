// task.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../login/auth-services/auth.service';

export interface TaskDto {
  id: number;
  title: string;
  description?: string;
  status: 'TODO' | 'IN_PROGRESS' | 'DONE' | 'ON_HOLD' | 'CANCELLED';
  priority: 'HIGH' | 'MEDIUM' | 'LOW';
  dueDate?: string;
  completedAt?: string;
  estimatedHours?: number;
  actualHours?: number;
  createdAt?: string;
  projectId: number;
  assignedToId?: number;
  assignedToFirstName?: string;
  assignedToLastName?: string;
  requiredSkills?: any[];
}

@Injectable({
  providedIn: 'root'
})
export class TaskService {
  private apiUrl = `${environment.apiUrl}/task`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  changeStatus(taskId: number, status: string): Observable<TaskDto> {
    return this.http.put<TaskDto>(
      `${this.apiUrl}/id/${taskId}/status/${status}`,
      {},
      { headers: this.getHeaders() }
    );
  }

  getAllTasks(): Observable<TaskDto[]> {
    return this.http.get<TaskDto[]>(`${this.apiUrl}/all`, { headers: this.getHeaders() });
  }

  getTasksByProject(projectId: number): Observable<TaskDto[]> {
    return this.http.get<TaskDto[]>(`${this.apiUrl}/project/${projectId}`, { headers: this.getHeaders() });
  }

  getTasksByEmployee(employeeId: number): Observable<TaskDto[]> {
    return this.http.get<TaskDto[]>(`${this.apiUrl}/employee/${employeeId}`, { headers: this.getHeaders() });
  }
}
