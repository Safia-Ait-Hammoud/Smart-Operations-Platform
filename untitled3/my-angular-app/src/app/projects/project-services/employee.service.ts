import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface EmployeeDto {
  id: number;
  firstName: string;
  lastName: string;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private base = 'http://localhost:8081/api/employee';
  constructor(private http: HttpClient) {}
  findAll(): Observable<EmployeeDto[]> {
    return this.http.get<EmployeeDto[]>(`${this.base}/all`);
  }
}
