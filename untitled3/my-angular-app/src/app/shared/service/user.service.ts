import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { UserDto } from '../model/userDto';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly base = 'http://localhost:8081/api';

  constructor(private http: HttpClient) {}

  /* ─── GET /api/user/all ─── */
  getAllUsers(): Observable<UserDto[]> {
    return this.http.get<UserDto[]>(`${this.base}/user/all`);
  }

  /* ─── GET /api/user/id/{id} ─── */
  getUserById(id: number): Observable<UserDto> {
    return this.http.get<UserDto>(`${this.base}/user/id/${id}`);
  }

  /* ─── POST /api/user/add ─── */
  createUser(payload: UserDto): Observable<UserDto> {
    return this.http.post<UserDto>(`${this.base}/user/add`, payload);
  }

  /* ─── PUT /api/user/update ─── */
  updateUser(payload: UserDto): Observable<UserDto> {
    return this.http.put<UserDto>(`${this.base}/user/update`, payload);
  }

  /* ─── DELETE /api/user/id/{id} ─── */
  deleteUser(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/user/id/${id}`);
  }
}
