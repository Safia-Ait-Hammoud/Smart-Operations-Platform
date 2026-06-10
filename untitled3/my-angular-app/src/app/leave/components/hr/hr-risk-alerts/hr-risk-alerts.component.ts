import { Component, OnInit } from '@angular/core';
import { RiskAlert } from '../../../models/risk-alert';
import { RiskAlertService } from '../../../services/risk-alerts.service';
import { DatePipe } from '@angular/common';



@Component({
  selector: 'app-hr-risk-alerts',
  templateUrl: './hr-risk-alerts.component.html',
  styleUrls: ['./hr-risk-alerts.component.scss'],
  imports: [DatePipe]
})
export class HrRiskAlertsComponent implements OnInit {

  alerts: RiskAlert[] = [];

  constructor(private service: RiskAlertService) {}

  ngOnInit(): void {
    this.loadAlerts();
  }

  loadAlerts() {
    this.service.getAll().subscribe(data => this.alerts = data);
  }

  resolve(id: number) {
    this.service.resolve(id).subscribe({
      next: () => {
        this.alerts = this.alerts.filter(alert => alert.id !== id);
      },
      error: err => console.error(err)
    });
  }
}
