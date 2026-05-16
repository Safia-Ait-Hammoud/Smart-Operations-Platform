import { Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import {managerGuard, employeeGuard, adminGuard, hrGuard} from './login/auth-services/auth.guard';
import { ManagerDashboardComponent } from './manager/manager-dashboard/manager-dashboard.component';
import { ManagerProjectsComponent } from './projects/manager-projects/manager-projects.component';
import { ProjectsComponent } from './projects/employee-projects/employee-projects.component';
import { ManagerTasksComponent } from './tasks/manager-tasks/manager-tasks.component';
import { TasksComponent } from './tasks/employee-tasks/employee-tasks.component';
import { UnauthorizedComponent } from './unauthorized/unauthorized.component';
import { DashboardComponent } from './employee/employee-dashboard/employee-dashboard.component';
import { ManagerKanbanComponent } from './manager/manager-kanban/manager-kanban.component';
import {AdminComponent} from './admin/admin.component';
import {EmployeePagesComponent} from './admin/adminPages/employeePages/employeePages.component';
import {DepartmentPagesComponent} from './admin/adminPages/departmentPages/departmentPages.component'
import {SkillPagesComponent} from './admin/adminPages/skillPages/skillPages.component';
import {DashboardPagesComponent} from './admin/adminPages/dashboardPages/dashboardPages.component';
import {UserPagesComponent} from './admin/adminPages/userPages/userPages.component';
import { LeaveShellComponent } from './leave/pages/leave-shell/leave-shell.component';
import {ManagerEmployeesComponent} from './manager-employees/manager-employees.component';

export const routes: Routes = [
  { path: 'login',        component: LoginComponent        },
  { path: 'unauthorized', component: UnauthorizedComponent },

  // Manager protected routes
  {
    path: 'manager',
    canActivate: [managerGuard],
    children: [
      { path: 'dashboard', component: ManagerDashboardComponent },
      { path: 'projects',  component: ManagerProjectsComponent  },
      { path: 'tasks',     component: ManagerTasksComponent     },
      { path: 'kanban', component: ManagerKanbanComponent    },
      { path: 'leaves',  component: LeaveShellComponent},
      { path: 'employees', component: ManagerEmployeesComponent},
      { path: '',          redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // Employee protected routes
  {
    path: 'employee',
    canActivate: [employeeGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'projects',  component: ProjectsComponent  },
      { path: 'tasks',     component: TasksComponent     },
      { path: 'leaves',  component: LeaveShellComponent },
      { path: '',          redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [adminGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {path: 'dashboard', component: DashboardPagesComponent},
      { path: 'employees',   component: EmployeePagesComponent },
      { path: 'departments', component: DepartmentPagesComponent },
      { path: 'skills',    component: SkillPagesComponent },
      { path: 'users',    component: UserPagesComponent }

    ]
  },
  {
    path: 'hr',
    canActivate: [hrGuard],
    children: [
      { path: 'leaves',  component: LeaveShellComponent },
      { path: '',          redirectTo: 'leaves', pathMatch: 'full' }
    ]
  },

  { path: '',   redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];
