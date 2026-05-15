import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth-services/auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  email    = '';
  password = '';
  message  = '';
  isError  = false;
  isLoading = false;

  constructor(private authService: AuthService, private router: Router) {}

  onLogin() {
    this.message  = '';
    this.isLoading = true;

    this.authService.login({ email: this.email, password: this.password }).subscribe({
      next: (res) => {
        this.isLoading = false;
        this.isError = false;
        localStorage.setItem('token', res.token);
        localStorage.setItem('user', JSON.stringify(res));

        // ← Redirection selon le rôle
        const role = res.role as string;
        if (role === 'MANAGER') {
          this.router.navigate(['/manager/dashboard']);
        } else if (role === 'EMPLOYEE') {
          this.router.navigate(['/employee/dashboard']);
        } else if (role === 'ADMIN') {
          this.router.navigate(['/admin/dashboard']);
        }
        else if (role === 'HR') {
          this.router.navigate(['/hr/leaves']);
        }else {
          this.router.navigate(['/unauthorized']);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.isError   = true;
        if      (err.status === 404) this.message = 'User not found';
        else if (err.status === 401) this.message = 'Invalid password';
        else if (err.status === 403) this.message = 'User inactive';
        else                          this.message = 'Login failed';
      }
    });
  }
}
