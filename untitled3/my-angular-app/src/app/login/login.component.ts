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

  email: string = '';
  password: string = '';
  message: string = '';
  isError: boolean = false;
  isLoading: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onLogin() {
    this.message = '';
    this.isLoading = true;

    this.authService.login({ email: this.email, password: this.password }).subscribe({
      next: (res) => {
        this.isLoading = false;
        this.isError = false;
        this.message = 'Login successful';

        // Store the full response — isLoggedIn() checks for this key
        localStorage.setItem('user', JSON.stringify(res));

        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.isLoading = false;
        this.isError = true;

        if (err.status === 404)      this.message = 'User not found';
        else if (err.status === 401) this.message = 'Invalid password';
        else if (err.status === 403) this.message = 'User inactive';
        else                         this.message = 'Login failed';
      }
    });
  }
}
