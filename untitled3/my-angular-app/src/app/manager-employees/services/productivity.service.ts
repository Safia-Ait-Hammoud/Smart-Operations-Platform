import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ProductivityScore {
  id: number;
  employeeId: number;
  score: number;
  tasksCompleted: number;
  tasksAssigned: number;
  onTimeDeliveryRate: number;
  leaveFrequency: number;
  sickLeaveDays: number;
  hoursRatio: number;
  periodStart: string;
  periodEnd: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProductivityService {

  private baseUrl = 'http://localhost:8081/api/productivity';

  constructor(private http: HttpClient) {}

  getLatestByEmployee(employeeId: number): Observable<ProductivityScore> {
    return this.http.get<ProductivityScore>(
      `${this.baseUrl}/employee/${employeeId}/latest`
    );
  }

  computeScore(
    employeeId: number,
    start: string,
    end: string
  ): Observable<ProductivityScore> {
    const params = new HttpParams()
      .set('periodStart', start)
      .set('periodEnd', end);

    return this.http.post<ProductivityScore>(
      `${this.baseUrl}/compute/${employeeId}`,
      {},
      { params }
    );
  }
}
