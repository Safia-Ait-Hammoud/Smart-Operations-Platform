import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {DepartmentDto} from '../model/departmentDto';
import {SkillDto} from '../model/skillDto'
import {EmployeeDto} from '../model/EmployeeDto';


@Injectable({ providedIn: 'root' })
export class EmployeeService {

  private readonly base = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  /* alias de getAllEmployees() */
  findAll(): Observable<EmployeeDto[]> {
    return this.http.get<EmployeeDto[]>(`${this.base}/employee/all`);
  }

  /* ─── GET /api/employee/all ─── */
  getAllEmployees(): Observable<EmployeeDto[]> {
    return this.http.get<EmployeeDto[]>(`${this.base}/employee/all`);
  }

  /* ─── GET /api/employee/id/{id} ─── */
  getEmployeeById(id: number): Observable<EmployeeDto> {
    return this.http.get<EmployeeDto>(`${this.base}/employee/id/${id}`);
  }

  /* ─── GET /api/employee/department/{departmentId} ─── */
  getEmployeesByDepartment(departmentId: number): Observable<EmployeeDto[]> {
    return this.http.get<EmployeeDto[]>(`${this.base}/employee/department/${departmentId}`);
  }

  /* ─── GET /api/employee/manager/{managerId}/team-skills ─── */
  getManagerTeamSkills(managerId: number): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${this.base}/employee/manager/${managerId}/team-skills`);
  }

  /* ─── POST /api/employee/add ─── */
  createEmployee(payload: EmployeeDto): Observable<EmployeeDto> {
    return this.http.post<EmployeeDto>(`${this.base}/employee/add`, payload);
  }

  /* ─── PUT /api/employee/update ─── */
  updateEmployee(payload: EmployeeDto): Observable<EmployeeDto> {
    return this.http.put<EmployeeDto>(`${this.base}/employee/update`, payload);
  }

  /* ─── DELETE /api/employee/id/{id} ─── */
  deleteEmployee(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/employee/id/${id}`);
  }

  /* ─── GET /api/department/all ─── */
  getAllDepartments(): Observable<DepartmentDto[]> {
    return this.http.get<DepartmentDto[]>(`${this.base}/department/all`);
  }
}
