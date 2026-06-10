import { Component, OnInit } from '@angular/core';
import { FullCalendarModule } from '@fullcalendar/angular';
import { CalendarOptions } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import { LeaveService } from '../../../services/leave.service';
@Component({
  selector: 'app-hr-absence-calendar',
  standalone: true,
  imports: [FullCalendarModule],
  templateUrl: './hr-absence-calendar.component.html',
  styleUrls: ['./hr-absence-calendar.component.scss']
})
export class HrAbsenceCalendarComponent implements OnInit {

  calendarOptions: CalendarOptions = {
  plugins: [dayGridPlugin, interactionPlugin], // ⭐ REQUIRED
  initialView: 'dayGridMonth',
    initialDate: '2025-07-01',
  height: 'auto',
  events: []   // start empty to avoid crash
};

  constructor(private leaveService: LeaveService) {}

 ngOnInit(): void {
  this.leaveService.getCalendarLeaves().subscribe(leaves => {

    const events = leaves.map(leave => ({
      title: `${leave.employeeId} - ${leave.type}`,
      start: leave.startDate,
      end: leave.endDate,
      color: this.getColor(leave.type)
    }));

    this.calendarOptions = {
      ...this.calendarOptions,
      events: events
    };
  });
}

  loadCalendar() {
    this.leaveService.getCalendarLeaves().subscribe(leaves => {

      const events = leaves.map(leave => ({
        title: `${leave.employeeId} - ${leave.type}`,
        start: leave.startDate,
        end: leave.endDate,
        color: this.getColor(leave.type)
      }));

      this.calendarOptions = {
        ...this.calendarOptions,
        events: events
      };
    });
  }

  getColor(type: string) {
    if (type === 'SICK') return '#fa5252';
    if (type === 'ANNUAL') return '#3b5bdb';
    return '#f08c00';
  }
}
