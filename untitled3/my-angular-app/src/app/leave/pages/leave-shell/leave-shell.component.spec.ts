import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LeaveShellComponent } from './leave-shell.component';

describe('LeaveShellComponent', () => {
  let component: LeaveShellComponent;
  let fixture: ComponentFixture<LeaveShellComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LeaveShellComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LeaveShellComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
