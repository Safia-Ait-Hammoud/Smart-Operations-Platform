import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HrAbsenceCalendarComponent } from './hr-absence-calendar.component';

describe('HrAbsenceCalendarComponent', () => {
  let component: HrAbsenceCalendarComponent;
  let fixture: ComponentFixture<HrAbsenceCalendarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HrAbsenceCalendarComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HrAbsenceCalendarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
