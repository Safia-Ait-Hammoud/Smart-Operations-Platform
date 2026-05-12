import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { RiskAlert } from '../models/risk-alert';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class RiskAlertService {
  private api = 'http://localhost:8081/api/risk-alerts';

  constructor(private http: HttpClient) {}

  getAll(): Observable<RiskAlert[]> {
    return this.http.get<RiskAlert[]>(this.api);
  }

  getHighRisk(): Observable<RiskAlert[]> {
    return this.http.get<RiskAlert[]>(`${this.api}/high-risk`);
  }

  resolve(id: number) {
    return this.http.put(`${this.api}/${id}/resolve`, {});
  }
}