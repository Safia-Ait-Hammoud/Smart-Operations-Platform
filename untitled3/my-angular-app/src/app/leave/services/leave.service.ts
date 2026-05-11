import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { LeaveRequest } from '../models/leave-request.model';
import { LeaveBalance } from '../models/leave-balance.model';
import { environment } from '../../../environments/environment';
import { Observable, switchMap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class LeaveService {

  private API = `${environment.apiUrl}`;

  constructor(private http: HttpClient) {}

  private getEmployeeId(): any {
    const user = JSON.parse(localStorage.getItem('user')!);
    return user?.id || '0';
  }

  // GET employee leaves
 getMyLeaves() {
  return this.http.get<LeaveRequest[]>(
    `${this.API}/leave-requests/${this.getEmployeeId()}`
  );
}

  // GET leave balance
  getMyBalance() {
    return this.http.get<LeaveBalance>(
      `${this.API}/leave-balances/${this.getEmployeeId()}`
    );
  }
  getManagerId()
  {
    const empId = this.getEmployeeId();
    return this.http.get<number>(`${this.API}/employee/${empId}/manager-id`);
  }

  // POST new leave
 createLeave(leave: LeaveRequest) {
  leave.employeeId = this.getEmployeeId();

  return this.http.post(`${this.API}/leave-requests`, leave);
}

  deleteLeave(id:number){
    return this.http.delete(`${this.API}/leave-requests/${id}`);
  }


  getManagerLeaves(managerId: string): Observable<LeaveRequest[]> {
    return this.http.get<LeaveRequest[]>(
      `${this.API}/leave-requests/manager/${managerId}`
    );
  }

   approveLeave(id: number): Observable<void> {
    return this.http.put<void>(
      `${this.API}/leave-requests/${id}/approve`, {}
    );
  }
  rejectLeave(id: number): Observable<void> {
    return this.http.put<void>(
      `${this.API}/leave-requests/${id}/reject`, {}
    );
  }
  addManagerComment(leaveId: number, comment:string): Observable<void> {
    return this.http.put<void>(
      `${this.API}/leave-requests/${leaveId}/comment`, comment
    );
  }

  getHRLeaves() {
  return this.http.get<LeaveRequest[]>(
    `${this.API}/leave-requests/hr/pending`
  );
}

approveHR(id: number) {
  return this.http.put(
    `${this.API}/leave-requests/${id}/approve-hr`, {}
  );
}

rejectHR(id: number) {
  return this.http.put(
    `${this.API}/leave-requests/${id}/reject-hr`, {}
  );
}

addHRComment(id: number, comment: string) {
  return this.http.put(
    `${this.API}/leave-requests/${id}/commentHR`,
    comment,
    { responseType: 'text' }
  );
}
getCalendarLeaves() {
  return this.http.get<LeaveRequest[]>(`${this.API}/leave-requests/hr/calendar`);
}




}