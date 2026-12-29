import {
  createKeycloak,
  setActiveKeycloak
} from './keycloak';

const keycloakInitOptions = () => ({
  onLoad: 'check-sso' as const,
  silentCheckSsoRedirectUri:
    window.location.origin + '/assets/silent-check-sso.html',
  silentCheckSsoFallback: false,
  checkLoginIframe: false
});

export async function initializeKeycloakForClient(clientId: string) {
  const kc = createKeycloak(clientId);

  try {
    await kc.init(keycloakInitOptions());
  } catch (error: unknown) {
    // A blocked or timed-out silent SSO check should not prevent interactive login.
    console.warn('Keycloak silent SSO check failed; continuing signed out.', error);
  }

  setActiveKeycloak(kc);
  return kc;
}

export function initializeKeycloak(): () => Promise<boolean> {
  return async () => {
    const clientId = localStorage.getItem('auth_client');

    if (!clientId) {
      return false;
    }

    const kc = await initializeKeycloakForClient(clientId);
    return kc.authenticated ?? false;
  };
}
