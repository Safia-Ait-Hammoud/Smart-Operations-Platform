import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../login/auth-services/auth.service';

export interface RecommendationRequest {
  title: string;
  requiredSkills: string[];
  dueDate: string;
  estimatedHours: number;
  priority: string;
}

export interface EmployeeRecommendation {
  employeeId: number;
  fullName: string;
  jobTitle: string;
  experienceLevel: string;
  confidenceScore: number;
  skillMatchScore: number;
  skillSimilarity: number;
  currentWorkload: number;
  onTimeRate: number;
  matchingSkills ? : string[];
}

@Injectable({ providedIn: 'root' })
export class RecommendationService {
  private apiUrl = `${environment.apiUrl}/tasks/recommend`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  getRecommendations(request: RecommendationRequest): Observable<EmployeeRecommendation[]> {
    return this.http.post<EmployeeRecommendation[]>(this.apiUrl, request, {
      headers: this.getHeaders()
    });
  }
}
