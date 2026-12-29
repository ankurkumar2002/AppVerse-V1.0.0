import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { getKeycloak } from '../auth/keycloak';

export const authGuard: CanActivateFn = async () => {
  const router = inject(Router);

  try {
    const kc = getKeycloak();
    console.log(kc);

    if (kc.authenticated) {
      console.log(kc.authenticated)
      return true;
    }

    const redirectUrl = new URL(window.location.href);
    const hasAuthCallback =
      redirectUrl.searchParams.has('code') ||
      redirectUrl.searchParams.has('error') ||
      redirectUrl.hash.includes('code=') ||
      redirectUrl.hash.includes('error=');

    // If Keycloak returned a callback but token exchange failed, stop here
    // instead of immediately starting another authorization request.
    if (hasAuthCallback) {
      ['code', 'state', 'session_state', 'iss', 'error', 'error_description'].forEach(
        (parameter) => redirectUrl.searchParams.delete(parameter)
      );
      redirectUrl.hash = '';
      window.history.replaceState(window.history.state, '', redirectUrl.toString());
      return router.parseUrl('/landing');
    }

    ['code', 'state', 'session_state', 'iss', 'error', 'error_description'].forEach(
      (parameter) => redirectUrl.searchParams.delete(parameter)
    );
    redirectUrl.hash = '';

    await kc.login({
      redirectUri: redirectUrl.toString()
    });

    return false;
  } catch {
    router.navigate(['/landing']);
    return false;
  }
};
