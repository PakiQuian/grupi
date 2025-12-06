import axios from 'axios';
import { useAuthStore } from '@/stores/auth';
import i18n from '@/i18n';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
  validateStatus: (status) => {
    return (status >= 200 && status < 300) || status === 304;
  },
});

api.interceptors.request.use(
  (config) => {
    // Authentication logic
    if (!config.headers.Authorization) {
      const authStore = useAuthStore();
      if (authStore.accessToken) {
        config.headers = config.headers || {};
        config.headers.Authorization = `Bearer ${authStore.accessToken}`;
      }
    }

    // Locale logic
    const currentLocale = i18n.global.locale.value;
    config.headers = config.headers || {};
    config.headers['Accept-Language'] = currentLocale;

    if (config.data instanceof FormData) {
      delete config.headers['Content-Type'];
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

// Refresh token logic
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    const authStore = useAuthStore();

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      if (authStore.refreshToken) {
        try {
          // Use the same endpoint as login but with Bearer authorization using refresh token
          const response = await axios.head(`${import.meta.env.VITE_API_BASE_URL}/users`, {
            headers: {
              Authorization: `Bearer ${authStore.refreshToken}`,
              Accept: 'application/vnd.grupi.user.v1+json',
              'Accept-Language': i18n.global.locale.value,
            },
          });

          const accessToken = response.headers['x-grupi-access-token'];
          const refreshToken = response.headers['x-grupi-refresh-token'];

          if (!accessToken || !refreshToken) {
            throw new Error('Token refresh failed: Missing required headers');
          }

          authStore.setTokens(accessToken, refreshToken);

          originalRequest.headers.Authorization = `Bearer ${accessToken}`;

          return api(originalRequest);
        } catch (refreshError) {
          handleLogout(authStore);
          return Promise.reject(refreshError);
        }
      } else {
        handleLogout(authStore);
      }
    }

    if (error.response?.status === 403) {
      window.location.href = '/unauthorized';
      return Promise.reject(error);
    }

    if (error.response?.status === 500) {
      window.location.href = '/internal-server-error';
      return Promise.reject(error);
    }

    if (error.response?.status === 404) {
      window.location.href = '/not-found';
      return Promise.reject(error);
    }

    return Promise.reject(error);
  },
);

function handleLogout(authStore: ReturnType<typeof useAuthStore>) {
  authStore.logout();
}

export default api;
