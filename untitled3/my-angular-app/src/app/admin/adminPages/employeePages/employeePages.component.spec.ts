import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmployeePagesComponent } from './employeePages.component';

describe('EmployeePagesComponent', () => {
  let component: EmployeePagesComponent;
  let fixture: ComponentFixture<EmployeePagesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeePagesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EmployeePagesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
