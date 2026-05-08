import { Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { authGuard } from './login/auth-services/auth.guard';
import { DashboardComponent } from './dashboard/dashboard.component';
import { ProjectsComponent } from './projects/projects.component';
import {TasksComponent} from './tasks/tasks.component';
import { EmployeeLeavesComponent } from './leave/components/employee-leaves/employee-leaves.component';
import { ManagerLeavesComponent } from './leave/components/manager-component/manager-component.component';
export const routes: Routes = [
  { path: 'login', component: LoginComponent },

  // Protected routes
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [authGuard]
  },
  { path: 'projects',  component: ProjectsComponent,  canActivate: [authGuard] },
  { path: 'tasks',  component: TasksComponent,  canActivate: [authGuard] },
  { path: 'leaves',  component: ManagerLeavesComponent,  canActivate: [authGuard] },

  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];
