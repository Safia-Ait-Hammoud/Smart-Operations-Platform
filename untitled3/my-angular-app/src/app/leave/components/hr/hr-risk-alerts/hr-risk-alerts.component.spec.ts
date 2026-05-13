import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HrRiskAlertsComponent } from './hr-risk-alerts.component';

describe('HrRiskAlertsComponent', () => {
  let component: HrRiskAlertsComponent;
  let fixture: ComponentFixture<HrRiskAlertsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HrRiskAlertsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HrRiskAlertsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
