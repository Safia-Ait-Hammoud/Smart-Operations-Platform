import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface SkillDto {
  id: number;
  name: string;
  category: string;
}

export interface SkillCreateDto {
  name:     string;
  category: string;
}

@Injectable({ providedIn: 'root' })
export class SkillService {
  private base = `${environment.apiUrl}/skill`;

  constructor(private http: HttpClient) {}

  findAll(): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${this.base}/all`);
  }

  // Get skills from manager's team
  getTeamSkillsByManager(managerId: number): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${environment.apiUrl}/employee/manager/${managerId}/team-skills`);
  }
  /** GET /api/skill/id/{id} */
  findById(id: number): Observable<SkillDto> {
    return this.http.get<SkillDto>(`${this.base}/id/${id}`);
  }

  /** GET /api/skill/name/{name} */
  findByName(name: string): Observable<SkillDto> {
    return this.http.get<SkillDto>(`${this.base}/name/${encodeURIComponent(name)}`);
  }

  /** GET /api/skill/category/{category} */
  findByCategory(category: string): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${this.base}/category/${encodeURIComponent(category)}`);
  }

  /** POST /api/skill/add */
  create(payload: SkillCreateDto): Observable<SkillDto> {
    return this.http.post<SkillDto>(`${this.base}/add`, payload);
  }

  /** PUT /api/skill/update */
  update(payload: SkillDto): Observable<SkillDto> {
    return this.http.put<SkillDto>(`${this.base}/update`, payload);
  }

  /** DELETE /api/skill/id/{id} */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/id/${id}`);
  }

}
