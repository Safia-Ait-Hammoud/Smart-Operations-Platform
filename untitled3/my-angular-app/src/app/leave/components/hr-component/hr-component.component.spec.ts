import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HRComponentComponent } from './hr-component.component';

describe('HRComponentComponent', () => {
  let component: HRComponentComponent;
  let fixture: ComponentFixture<HRComponentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HRComponentComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HRComponentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
