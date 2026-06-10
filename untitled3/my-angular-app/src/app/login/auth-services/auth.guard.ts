import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (!auth.isLoggedIn()) {
    router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
    return false;
  }
  return true;
};

// Guard réservé aux managers uniquement
export const managerGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (!auth.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }

  const user = auth.getCurrentUser();
  if (user?.role !== 'MANAGER') {
    router.navigate(['/unauthorized']);
    return false;
  }

  return true;
};
// Guard reserved for employees only
export const employeeGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);
  if (!auth.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }
  const user = auth.getCurrentUser();
  if (user?.role !== 'EMPLOYEE') {
    router.navigate(['/unauthorized']);
    return false;
  }
  return true;
};

export const adminGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (!auth.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }
  const user = auth.getCurrentUser();
  if (user?.role !== 'ADMIN') {
    router.navigate(['/unauthorized']);
    return false;
  }
  return true;
};
export const hrGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);
  if (!auth.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }
  const user = auth.getCurrentUser();
  if (user?.role !== 'HR') {
    router.navigate(['/unauthorized']);
    return false;
  }
  return true;
};
