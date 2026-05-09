import { Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { managerGuard } from './login/auth-services/auth.guard';
import { ManagerDashboardComponent } from './manager/manager-dashboard/manager-dashboard.component';
import { ManagerProjectsComponent } from './projects/manager-projects/manager-projects.component';
import { ManagerTasksComponent } from './tasks/manager-tasks/manager-tasks.component';
import { UnauthorizedComponent } from './unauthorized/unauthorized.component';
//import { ManagerKanbanComponent } from './manager/manager-kanban/manager-kanban.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'unauthorized', component: UnauthorizedComponent },

  // Routes Manager protégées
  {
    path: 'manager',
    canActivate: [managerGuard],
    children: [
      { path: 'dashboard', component: ManagerDashboardComponent },
      { path: 'projects',  component: ManagerProjectsComponent  },
      { path: 'tasks',     component: ManagerTasksComponent     },
      // { path: 'kanban',    component: ManagerKanbanComponent    },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full'    }
    ]
  },

  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];