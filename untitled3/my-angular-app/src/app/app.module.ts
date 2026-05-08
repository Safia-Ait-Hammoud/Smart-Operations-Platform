import { MatDialogModule } from '@angular/material/dialog';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { FormsModule } from '@angular/forms';
import { NgModule } from '@angular/core';
import { F } from '@angular/cdk/keycodes';
import { FullCalendarModule } from '@fullcalendar/angular';

@NgModule({
  imports: [
    MatDialogModule,
    BrowserAnimationsModule,
    FormsModule,
    FullCalendarModule
  ]
})
export class AppModule {}