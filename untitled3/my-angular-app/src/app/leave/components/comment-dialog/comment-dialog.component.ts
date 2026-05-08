import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { LeaveService } from '../../services/leave.service';

@Component({
  selector: 'app-comment-dialog',
  templateUrl: './comment-dialog.component.html'
})
export class CommentDialogComponent {

  comment: string = '';

  constructor(
    private leaveService: LeaveService,
    private dialogRef: MatDialogRef<CommentDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { leaveId: number }
  ) {}

  submit() {
    this.leaveService.addManagerComment(this.data.leaveId, this.comment)
      .subscribe(() => {
        this.dialogRef.close(true);
      });
  }

  close() {
    this.dialogRef.close(false);
  }
}