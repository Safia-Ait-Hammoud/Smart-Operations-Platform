import { Component, OnInit } from '@angular/core';
import { LeaveService } from '../../services/leave.service';
import { LeaveRequest } from '../../models/leave-request.model';
import { LeaveBalance } from '../../models/leave-balance.model';
import { LeaveFormComponent } from '../leave-form/leave-form.component';

@Component({
  selector: 'app-employee-leaves',
  templateUrl: './employee-leaves.component.html',
  styleUrls: ['./employee-leaves.component.scss'],
  imports: [LeaveFormComponent]
})
export class EmployeeLeavesComponent implements OnInit {

  leaves: LeaveRequest[] = [];
  balance!: LeaveBalance;

  showForm = false;
  loading = true;

  constructor(private leaveService: LeaveService) {}

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.loading = true;

    this.leaveService.getMyLeaves().subscribe({
    next: (data) => {
    this.leaves = Array.isArray(data) ? data : [data];
    this.loading = false;
    },
    error: () => this.loading = false
    });

    this.leaveService.getMyBalance().subscribe({
      next: (data) => this.balance = data
    });
  }

  toggleForm(){
    this.showForm = !this.showForm;
  }

  onLeaveCreated(){
    this.showForm = false;
    this.loadData();
  }

  deleteLeave(id:number){
    this.leaveService.deleteLeave(id).subscribe(() => {
      this.loadData();
    });
  }
}