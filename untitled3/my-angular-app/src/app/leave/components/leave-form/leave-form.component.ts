import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { LeaveService } from '../../services/leave.service';
import { LeaveRequest } from '../../models/leave-request.model';

@Component({
  selector: 'app-leave-form',
  standalone: true,
  imports: [CommonModule, FormsModule], // ⭐ THIS FIXES ngModel + ngForm
  templateUrl: './leave-form.component.html',
  styleUrls: ['./leave-form.component.scss']
})
export class LeaveFormComponent {

  @Output() leaveCreated = new EventEmitter<void>();
  @Output() close = new EventEmitter<void>();

  loading = false;
  message = '';
  isError = false;

  leave :LeaveRequest = {
    employeeId: 0,
    managerId: JSON.parse(localStorage.getItem('user')!).managerId || 0,
    startDate: '',
    endDate: '',
    type: 'ANNUAL',
    reason: ''
  };
  constructor(private leaveService: LeaveService) {}

  closePopup() {
    this.close.emit();
  }

  submitLeave() {
    this.loading = true;
    this.message = '';

    this.leaveService.createLeave(this.leave).subscribe({
      next: () => {
        this.loading = false;
        this.isError = false;
        this.message = 'Leave request submitted successfully 🎉';

        setTimeout(() => {
          this.leaveCreated.emit();
          this.close.emit();
        }, 1200);
      },
      error: () => {
        this.loading = false;
        this.isError = true;
        this.message = 'Error submitting leave request ❌';
      }
    });
  }
}