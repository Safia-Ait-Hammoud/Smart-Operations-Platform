import { Component, OnInit, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LeaveService } from '../../services/leave.service';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { CommentDialogComponent } from '../comment-dialog/comment-dialog.component';
import { HrAbsenceCalendarComponent } from '../hr/hr-absence-calendar/hr-absence-calendar.component';
import { HrRiskAlertsComponent } from '../hr/hr-risk-alerts/hr-risk-alerts.component';

@Component({
  selector: 'app-hr-leaves',
  standalone: true,
  templateUrl: './hr-component.component.html',
  styleUrls: ['./hr-component.component.scss'],
  imports: [
    CommonModule,
    MatDialogModule,
    CommentDialogComponent,
    HrAbsenceCalendarComponent,
    HrRiskAlertsComponent
  ]
})
export class HrLeavesComponent implements OnInit {

  leaves: any[] = [];
  filteredLeaves: any[] = [];
  filterStatus = 'ALL';

  constructor(
    private leaveService: LeaveService,
    @Inject(MatDialog) private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.loadLeaves();
  }

  loadLeaves() {
    this.leaveService.getHRLeaves().subscribe(data => {
      this.leaves = data;
      this.filteredLeaves = data;
    });
  }

  filter(status: string) {
    this.filterStatus = status;
    this.filteredLeaves = status === 'ALL'
      ? this.leaves
      : this.leaves.filter(l => l.status === status);
  }

  approve(id: number) {
    this.leaveService.approveHR(id).subscribe(() => this.loadLeaves());
  }

  reject(id: number) {
    this.leaveService.rejectHR(id).subscribe(() => this.loadLeaves());
  }

  openComment(id: number) {
    const dialogRef = this.dialog.open(CommentDialogComponent, {
      width: '400px',
      data: { leaveId: id }
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) this.loadLeaves();
    });
  }
}
