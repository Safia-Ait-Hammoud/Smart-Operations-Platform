import { Component } from '@angular/core';
import {Router, RouterOutlet, RouterLink, RouterLinkActive} from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './admin.component.html',
  styleUrls: ['./admin.component.scss']
})

export class AdminComponent {
  sidebarOpen = true;
  navItems = [
    {label: 'Dashboard', icon: 'grid', route: '/admin/dashboard'},
    {label: 'Users', icon: 'users', route: '/admin/users'},
    {label: 'Employees', icon: 'employee', route: '/admin/employees'},
    {label: 'Departments', icon: 'building', route: '/admin/departments'},
    {label: 'Skills', icon: 'lightbulb', route: '/admin/skills'},
  ];

  constructor(private router: Router) {}

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }

  logout(): void {

    localStorage.removeItem('user');

    localStorage.removeItem('token');

    this.router.navigate(['/login']);
  }
}
