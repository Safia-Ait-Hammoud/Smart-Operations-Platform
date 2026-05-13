import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface TaskDto {
  id: number;
  title: string;
  description: string;
  status: string;
  priority: string;
  dueDate: string;
  assignedToId: number | null;
  assignedToFirstName: string | null;
  assignedToLastName: string | null;
  estimatedHours: number;
  requiredSkillIds?: number[];
}

export interface ProjectDto {
  id: number;
  name: string;
  description: string;
  status: string;
  priority: string;
  startDate: string;
  endDate: string;
  managerId: number | null;
  managerFirstName: string | null;   // ← flat, no nested object
  managerLastName: string | null;
  tasks: TaskDto[];
}

@Injectable({ providedIn: 'root' })
export class ProjectService {
  private base = `${environment.apiUrl}/project`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<ProjectDto[]> {
    return this.http.get<ProjectDto[]>(`${this.base}/all`);
  }
  getByManager(managerId: number) {
    return this.http.get<ProjectDto[]>(`${this.base}/manager/${managerId}`);
  }

  getByEmployee(employeeId: number) {
    return this.http.get<ProjectDto[]>(`${this.base}/employee/${employeeId}`);
  }

  getById(id: number): Observable<ProjectDto> {
    return this.http.get<ProjectDto>(`${this.base}/id/${id}`);
  }

  create(project: Partial<ProjectDto>): Observable<ProjectDto> {
    return this.http.post<ProjectDto>(`${this.base}/add`, project);
  }

  update(project: Partial<ProjectDto>): Observable<ProjectDto> {
    return this.http.put<ProjectDto>(`${this.base}/update`, project);
  }

  delete(id: number): Observable<number> {
    return this.http.delete<number>(`${this.base}/id/${id}`);
  }
}
