import { Component, OnInit } from '@angular/core';
import {EmployeeLeavesComponent} from "../../components/employee-leaves/employee-leaves.component";
import {ManagerLeavesComponent} from "../../components/manager-component/manager-component.component";
import {HrLeavesComponent} from "../../components/hr-component/hr-component.component";

@Component({
  selector: 'app-leave-shell',
  templateUrl: './leave-shell.component.html',
  imports: [
    EmployeeLeavesComponent,
    ManagerLeavesComponent,
    HrLeavesComponent
  ]
})
export class LeaveShellComponent implements OnInit {

  role: string = '';

  ngOnInit(): void {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    this.role = user.role;
  }
}