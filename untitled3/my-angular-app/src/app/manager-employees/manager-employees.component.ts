import { Component, OnInit } from '@angular/core';
import { AuthService } from '../login/auth-services/auth.service';
import { Employee } from '../shared/model/employee.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  ProductivityService,
  ProductivityScore
} from './services/productivity.service';

@Component({
  selector: 'app-manager-employees',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './manager-employees.component.html',
  styleUrls: ['./manager-employees.component.scss']
})
export class ManagerEmployeesComponent implements OnInit {

  employees: Employee[] = [];

  productivityMap: {
    [employeeId: number]: ProductivityScore
  } = {};

  dateRanges: {
    [employeeId: number]: {
      start: string;
      end: string;
    }
  } = {};

  constructor(
    private authService: AuthService,
    private productivityService: ProductivityService
  ) {}

  ngOnInit(): void {
    this.loadEmployees();
  }

  loadEmployees(): void {

    this.authService.getManagedEmployees().subscribe({

      next: (data) => {

        this.employees = data;

        this.initializeDateRanges();

        this.loadProductivityScores();
      },

      error: (err) => {
        console.error(err);
      }
    });
  }

  initializeDateRanges(): void {

    const today = new Date();

    const firstDay = new Date(
      today.getFullYear(),
      today.getMonth(),
      1
    );

    const lastDay = new Date(
      today.getFullYear(),
      today.getMonth() + 1,
      0
    );

    this.employees.forEach(employee => {

      this.dateRanges[employee.id] = {

        start: firstDay.toISOString().split('T')[0],

        end: lastDay.toISOString().split('T')[0]
      };
    });
  }

  loadProductivityScores(): void {

    this.employees.forEach(employee => {

      this.productivityService
        .getLatestByEmployee(employee.id)
        .subscribe({

          next: (score) => {
            this.productivityMap[employee.id] = score;
          },

          error: () => {
            console.warn(
              'No productivity score for employee',
              employee.id
            );
          }
        });
    });
  }

  computeEmployeeScore(employeeId: number): void {

    const range = this.dateRanges[employeeId];

    if (!range.start || !range.end) {
      alert('Please select start and end dates');
      return;
    }

    this.productivityService
      .computeScore(
        employeeId,
        range.start,
        range.end
      )
      .subscribe({

        next: (score) => {

          this.productivityMap[employeeId] = score;

          console.log('AI score computed:', score);
        },

        error: (err) => {
          console.error(err);
        }
      });
  }

  getScore(employeeId: number): number | null {

    return this.productivityMap[employeeId]?.score ?? null;
  }

  getPerformanceLabel(score: number | null): string {

    if (score === null) return 'No Data';

    if (score >= 85) return 'Excellent';

    if (score >= 70) return 'Good';

    if (score >= 50) return 'Average';

    return 'At Risk';
  }

  getPerformanceClass(score: number | null): string {

    if (score === null) return 'nodata';

    if (score >= 85) return 'excellent';

    if (score >= 70) return 'good';

    if (score >= 50) return 'average';

    return 'risk';
  }
}
