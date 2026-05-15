import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { LeaveService } from '../../services/leave.service';

@Component({
  selector: 'app-comment-dialog',
  templateUrl: './comment-dialog.component.html',
  styleUrls: ['./comment-dialog.component.scss']
})
export class CommentDialogComponent {

  comment: string = '';

  constructor(
    private leaveService: LeaveService,
    private dialogRef: MatDialogRef<CommentDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { leaveId: number }
  ) {}

  get role(): string {
    const user = JSON.parse(localStorage.getItem('user')!);
    return user?.role || '';
  }

 submit() {
  const role = this.role.toUpperCase();

  if (!this.comment.trim()) return;

  if (role.includes('MANAGER')) {
    this.leaveService.addManagerComment(this.data.leaveId, this.comment)
      .subscribe(() => this.dialogRef.close(true));

  } else if (role.includes('HR')) {
    this.leaveService.addHRComment(this.data.leaveId, this.comment)
      .subscribe(() => this.dialogRef.close(true));
  }
}



  close() {
    this.dialogRef.close(false);
  }
}
