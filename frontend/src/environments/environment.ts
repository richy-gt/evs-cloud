// Archivo de configuracion de entorno para Pedidos360
// Configurado para Azure Entra ID (tenant-et) y despliegue hibrido (localhost / Azure VM)

const isBrowser = typeof window !== 'undefined';
const isLocalHost =
  !isBrowser ||
  window.location.hostname === 'localhost' ||
  window.location.hostname === '127.0.0.1';

const originUrl = isBrowser ? window.location.origin : 'http://localhost:4200';

export const environment = {
  production: !isLocalHost,

  // Configuracion de Microsoft Entra ID (tenant-et)
  azure: {
    clientId: 'ddfe47d5-903b-4d58-96ce-94474f13c3b6',
    tenantId: '3499a1f5-8294-43d1-8bfc-110cf74bff98',
    authority: 'https://login.microsoftonline.com/3499a1f5-8294-43d1-8bfc-110cf74bff98',
    redirectUri: originUrl,
    postLogoutRedirectUri: `${originUrl}/login`,
    scopes: ['api://31652cc5-7081-4d6d-ac90-f094d3f084ea/access_as_user', 'User.Read'],
  },

  // Configuracion del Backend / Proxy HTTPS
  api: {
    baseUrl: isLocalHost ? 'http://localhost:8080/api' : `${originUrl}/api`,
    localBaseUrl: 'http://localhost:8080/api',
  },

  enableMockAuthWhenUnconfigured: true,
};
