import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../login/auth-services/auth.service';
import type { TaskDto } from '../../projects/project-services/Project.Service';

export type { TaskDto };

@Injectable({ providedIn: 'root' })
export class TaskService {
  private apiUrl = `${environment.apiUrl}/task`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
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

  getTaskById(id: number): Observable<TaskDto> {
    return this.http.get<TaskDto>(`${this.apiUrl}/id/${id}`, { headers: this.getHeaders() });
  }

  createTask(task: Partial<TaskDto>): Observable<TaskDto> {
    return this.http.post<TaskDto>(`${this.apiUrl}/add`, task, { headers: this.getHeaders() });
  }

  updateTask(task: Partial<TaskDto>): Observable<TaskDto> {
    return this.http.put<TaskDto>(`${this.apiUrl}/update`, task, { headers: this.getHeaders() });
  }

  updateTaskStatus(id: number, status: string): Observable<TaskDto> {
    return this.http.patch<TaskDto>(`${this.apiUrl}/id/${id}/status`, { status }, { headers: this.getHeaders() });
  }

  deleteTask(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/id/${id}`, { headers: this.getHeaders() });
  }
}