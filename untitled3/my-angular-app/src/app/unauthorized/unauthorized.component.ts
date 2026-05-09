import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../login/auth-services/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-unauthorized',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div style="display:flex;flex-direction:column;align-items:center;
                justify-content:center;height:100vh;gap:16px;font-family:sans-serif;">
      <h2>Accès non autorisé</h2>
      <p>Votre rôle ne vous donne pas accès à cette interface.</p>
      <button (click)="logout()"
        style="padding:10px 24px;background:#3b5bdb;color:#fff;border:none;
               border-radius:8px;cursor:pointer;">
        Se déconnecter
      </button>
    </div>
  `
})
export class UnauthorizedComponent {
  constructor(private auth: AuthService, private router: Router) {}
  logout() { this.auth.logout(); this.router.navigate(['/login']); }
}