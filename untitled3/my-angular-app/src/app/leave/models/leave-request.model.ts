import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms'; 
export interface LeaveRequest {
  id?: number;
  employeeId?: number;
  managerId?: number;

  type: 'ANNUAL' | 'SICK' | 'UNPAID';
  status?: 'PENDING' | 'APPROVED_MANAGER' | 'APPROVED_HR' | 'REJECTED';

  startDate: string;
  endDate: string;
  reason: string;
  firstname?: string;
  lastname?: string;

  managerComment?: string;
  hrComment?: string;
  createdAt?: string;
}