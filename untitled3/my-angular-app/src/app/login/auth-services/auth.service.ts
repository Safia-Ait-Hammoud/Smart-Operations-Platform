import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Employee } from '../../shared/model/employee.model';

export interface UserDto {
  email: string;
  password: string;
  employeeId?: number;
}

export interface CurrentUser {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: 'EMPLOYEE' | 'MANAGER' | 'HR'|'ADMIN';
  active: boolean;
  employeeId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = `${environment.apiUrl}/user/login`;

  constructor(private http: HttpClient) {}

  login(user: UserDto): Observable<any> {
    return this.http.post(this.apiUrl, user);
  }

  getCurrentUser(): CurrentUser | null {
    const raw = localStorage.getItem('user');
    if (!raw) return null;
    try {
      return JSON.parse(raw) as CurrentUser;
    } catch {
      return null;
    }
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('user');
  }
  getManagedEmployees(): Observable<Employee[]> {
    const currentUser = this.getCurrentUser();

    if (!currentUser?.employeeId) {
      throw new Error('Missing employeeId for manager');
    }

    return this.http.get<Employee[]>(
      `${environment.apiUrl}/employee/manager/${currentUser.employeeId}`
    );
  }

  logout(): void {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
  }
}
