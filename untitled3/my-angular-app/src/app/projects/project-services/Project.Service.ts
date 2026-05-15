import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../login/auth-services/auth.service';

export interface TaskDto {
  id?: number;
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
  assignedToId?: number | null;
  assignedToFirstName?: string | null;
  assignedToLastName?: string | null;
  requiredSkills?: { id: number; name: string; category: string }[];
}

export interface ProjectDto {
  id?: number;
  name: string;
  description: string;
  status: string;
  priority: string;
  startDate: string;
  endDate: string;
  managerId?: number | null;
  managerFirstName?: string | null;
  managerLastName?: string | null;
  tasks?: TaskDto[];
}

@Injectable({ providedIn: 'root' })
export class ProjectService {
  private base = `${environment.apiUrl}/project`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  getAll(): Observable<ProjectDto[]> {
    return this.http.get<ProjectDto[]>(`${this.base}/all`, { headers: this.getHeaders() });
  }

  getById(id: number): Observable<ProjectDto> {
    return this.http.get<ProjectDto>(`${this.base}/id/${id}`, { headers: this.getHeaders() });
  }

  getByManager(managerId: number): Observable<ProjectDto[]> {
    return this.http.get<ProjectDto[]>(`${this.base}/manager/${managerId}`, { headers: this.getHeaders() });
  }
  getByEmployee(employeeId: number): Observable<ProjectDto[]> {
    return this.http.get<ProjectDto[]>(`${this.base}/employee/${employeeId}`);
  }

  create(project: Partial<ProjectDto>): Observable<ProjectDto> {
    return this.http.post<ProjectDto>(`${this.base}/add`, project, { headers: this.getHeaders() });
  }

  update(project: Partial<ProjectDto>): Observable<ProjectDto> {
    return this.http.put<ProjectDto>(`${this.base}/update`, project, { headers: this.getHeaders() });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/id/${id}`, { headers: this.getHeaders() });
  }
}
