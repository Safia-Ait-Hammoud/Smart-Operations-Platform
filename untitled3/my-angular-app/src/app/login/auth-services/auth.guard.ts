import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (route, state) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn()) {
    return true;           // Allow access
  } else {
    // Redirect to login page and save the URL they tried to visit
    router.navigate(['/login'], {
      queryParams: { returnUrl: state.url }
    });
    return false;          // Block access
  }

};
