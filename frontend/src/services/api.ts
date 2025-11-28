import axios from "axios";
import { useAuthStore } from "@/stores/auth";
import i18n from "@/i18n";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use(
  (config) => {
    // Only add Bearer token if Authorization header is not already set
    // This allows Basic Auth and other authorization methods to work
    if (!config.headers.Authorization) {
      const authStore = useAuthStore();
      if (authStore.accessToken) {
        config.headers = config.headers || {};
        config.headers.Authorization = `Bearer ${authStore.accessToken}`;
      }
    }

    // Add Accept-Language header with current locale
    const currentLocale = i18n.global.locale.value;
    config.headers = config.headers || {};
    config.headers["Accept-Language"] = currentLocale;

    // Don't set Content-Type for FormData - let the browser set it with boundary
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type'];
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    const authStore = useAuthStore();

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      if (authStore.refreshToken) {
        try {
          const currentLocale = i18n.global.locale.value;
          const response = await axios.post(
            `${import.meta.env.VITE_API_BASE_URL}/auth/refresh`,
            {
              refreshToken: authStore.refreshToken,
            },
            {
              headers: {
                "Accept-Language": currentLocale,
              },
            }
          );

          const { accessToken, refreshToken } = response.data;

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

    return Promise.reject(error);
  }
);

function handleLogout(authStore: ReturnType<typeof useAuthStore>) {
  authStore.logout();
  if (window.location.pathname !== "/login") {
    window.location.href = "/login";
  }
}

export default api;
