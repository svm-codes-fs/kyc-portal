import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

// Demo-only login state (there is no real auth on the backend).
// sessionStorage keeps the user signed in until the browser tab is closed.
const KEY = 'kyc-logged-in';

export function setLoggedIn(value: boolean) {
  try {
    if (value) sessionStorage.setItem(KEY, '1');
    else sessionStorage.removeItem(KEY);
  } catch { /* storage blocked: ignore */ }
}

export function isLoggedIn(): boolean {
  try { return sessionStorage.getItem(KEY) === '1'; } catch { return false; }
}

/** Sends the user to /login if they open an inner page without signing in. */
export const authGuard: CanActivateFn = () =>
  isLoggedIn() ? true : inject(Router).createUrlTree(['/login']);
