import { Component, OnInit } from '@angular/core';
import { LeaveRequest } from '../../models/leave-request.model';
import { LeaveService } from '../../services/leave.service';
import { MatDialog } from '@angular/material/dialog';
import { CommentDialogComponent } from '../comment-dialog/comment-dialog.component';

@Component({
  selector: 'app-manager-leaves',
  templateUrl: './manager-component.component.html',
  styleUrls: ['./manager-component.component.scss']
})
export class ManagerLeavesComponent implements OnInit {

  leaves: LeaveRequest[] = [];
  filteredLeaves: LeaveRequest[] = [];

  filterStatus: string = 'ALL';
  loading = false;

  managerId = JSON.parse(localStorage.getItem('user') || '{}').id;

  constructor(
    private leaveService: LeaveService,
    private dialog: MatDialog   // ✅ FIX HERE
  ) {}

  ngOnInit(): void {
    this.loadLeaves();
  }

  loadLeaves() {
    this.loading = true;

    this.leaveService.getManagerLeaves(this.managerId).subscribe({
      next: (data) => {
        this.leaves = data;
        this.filteredLeaves = data;
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  filterByStatus(status: string) {
    this.filterStatus = status;

    this.filteredLeaves = status === 'ALL'
      ? this.leaves
      : this.leaves.filter(l => l.status === status);
  }

  approve(id: number) {
    this.leaveService.approveLeave(id).subscribe(() => {
      this.loadLeaves();
    });
  }

  reject(id: number) {
    this.leaveService.rejectLeave(id).subscribe(() => {
      this.loadLeaves();
    });
  }

  openCommentModal(leaveId: number) {
    const dialogRef = this.dialog.open(CommentDialogComponent, {
      width: '400px',
      data: { leaveId }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadLeaves(); // refresh after comment
      }
    });
  }
}