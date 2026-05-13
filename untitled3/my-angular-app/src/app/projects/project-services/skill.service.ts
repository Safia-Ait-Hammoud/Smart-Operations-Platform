import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface SkillDto {
  id: number;
  name: string;
  category: string;
}

@Injectable({ providedIn: 'root' })
export class SkillService {
  private base = `${environment.apiUrl}/skill`;

  constructor(private http: HttpClient) {}

  findAll(): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${this.base}/all`);
  }

  // ADD THIS - Get skills from manager's team
  getTeamSkillsByManager(managerId: number): Observable<SkillDto[]> {
    return this.http.get<SkillDto[]>(`${environment.apiUrl}/employee/manager/${managerId}/team-skills`);
  }
}
