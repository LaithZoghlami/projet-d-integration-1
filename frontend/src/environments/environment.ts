const host = typeof window !== 'undefined' && window.location && window.location.hostname ? window.location.hostname : 'localhost';

export const environment = {
  production: false,
  apiUrl: `http://${host}:8080/api`,
  wsUrl: `ws://${host}:8080/ws/realtime`
};
