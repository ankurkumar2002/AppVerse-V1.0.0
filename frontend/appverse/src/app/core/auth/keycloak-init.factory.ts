import {
  createKeycloak,
  setActiveKeycloak
} from './keycloak';

export function initializeKeycloak(): () => Promise<boolean> {
  return async () => {
    const clientId = localStorage.getItem('auth_client');

    if (!clientId) {
      return false;
    }

    const kc = createKeycloak(clientId);

    const authenticated = await kc.init({
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri:
        window.location.origin + '/assets/silent-check-sso.html',
      silentCheckSsoFallback: false,
      checkLoginIframe: false
    }).catch((error: unknown) => {
      // A blocked or timed-out third-party-cookie check should not prevent
      // Angular from bootstrapping. Interactive login remains available.
      console.warn('Keycloak silent SSO check failed; continuing signed out.', error);
      return false;
    });

    setActiveKeycloak(kc);

    return authenticated;
  };
}
