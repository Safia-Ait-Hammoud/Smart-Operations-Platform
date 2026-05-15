import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {DepartmentDto} from '../model/departmentDto';

@Injectable({
  providedIn: 'root'
})
export class DepartmentService {

  private baseUrl = 'http://localhost:8081/api/department';

  constructor(private http: HttpClient) {}

  getAll(): Observable<DepartmentDto[]> {
    return this.http.get<DepartmentDto[]>(`${this.baseUrl}/all`);
  }

  getById(id: number): Observable<DepartmentDto> {
    return this.http.get<DepartmentDto>(`${this.baseUrl}/id/${id}`);
  }

  create(department: DepartmentDto): Observable<DepartmentDto> {
    return this.http.post<DepartmentDto>(`${this.baseUrl}/add`, department);
  }

  update(department: DepartmentDto): Observable<DepartmentDto> {
    return this.http.put<DepartmentDto>(`${this.baseUrl}/update`, department);
  }

  deleteById(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/id/${id}`);
  }
}
