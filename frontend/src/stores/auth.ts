import { defineStore } from "pinia";
import { useUserStore } from "./user";
import { useCompanyStore } from "./company";
import { userService, api } from "@/services";
import type { LoginCredentials } from "@/services/UserService";

interface AuthState {
  isLoading: boolean;
  error: string | null;
  accessToken: string | null;
  refreshToken: string | null;
  userId: number | null;
  email: string | null;
  role: string | null;
}

export enum UserRole {
  ADMIN = "ROLE_ADMIN",
  COMPANY_VERIFIED = "ROLE_COMPANY_VERIFIED",
  COMPANY_UNVERIFIED = "ROLE_COMPANY_UNVERIFIED",
  COMPANY_PENDING = "ROLE_COMPANY_PENDING",
  CLIENT = "ROLE_CLIENT",
}

export const useAuthStore = defineStore("auth", {
  state: (): AuthState => ({
    isLoading: false,
    error: null,
    accessToken: null,
    refreshToken: null,
    userId: null,
    email: null,
    role: null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,
    isAdmin: (state) => state.role === UserRole.ADMIN,
    isCompany: (state) =>
      state.role === UserRole.COMPANY_VERIFIED ||
      state.role === UserRole.COMPANY_UNVERIFIED ||
      state.role === UserRole.COMPANY_PENDING,
    isUser: (state) => state.role === UserRole.CLIENT,
    hasRole: (state) => (role: UserRole | string) => state.role === role,
  },

  actions: {
    async login(credentials: LoginCredentials) {
      this.isLoading = true;
      this.error = null;

      try {
        const authData = await userService.authenticate(credentials);

        this.setAuthData(authData);

        await this.fetchUserAndCompany(authData.userId, authData.role);
      } catch (err: any) {
        this.error = err?.message || "Login failed";
        this.logout();
        throw err;
      } finally {
        this.isLoading = false;
      }
    },

    async fetchUserAndCompany(userId: number, role: string) {
      const userStore = useUserStore();
      const companyStore = useCompanyStore();

      try {
        const user = await userService.getById(userId);

        userStore.setUser(user);

        const isCompanyUser = [
          "ROLE_COMPANY_VERIFIED",
          "ROLE_COMPANY_UNVERIFIED",
        ].includes(role);

        const companiesLink = (user as any).companies;

        if (isCompanyUser && companiesLink) {
          try {
            const response = await api.get(companiesLink);

            if (Array.isArray(response.data) && response.data.length > 0) {
              companyStore.setCompany(response.data[0]);
            } else {
              console.warn(
                "User has company role but API returned no companies."
              );
              companyStore.clearCompany();
            }
          } catch (companyErr) {
            console.error("Failed to fetch company via link", companyErr);
            companyStore.clearCompany();
          }
        } else {
          companyStore.clearCompany();
        }
      } catch (err) {
        console.error("Failed to fetch user profile", err);
        throw err;
      }
    },

    setAuthData(data: {
      accessToken: string;
      refreshToken: string;
      userId: number;
      email: string;
      role: string;
    }) {
      this.accessToken = data.accessToken;
      this.refreshToken = data.refreshToken;
      this.userId = data.userId;
      this.email = data.email;
      this.role = data.role;

      localStorage.setItem("auth_token", data.accessToken);
      localStorage.setItem("refresh_token", data.refreshToken);
      localStorage.setItem("user_id", String(data.userId));
      localStorage.setItem("user_email", data.email);
      localStorage.setItem("user_role", data.role);
    },

    setTokens(accessToken: string, refreshToken: string) {
      this.accessToken = accessToken;
      this.refreshToken = refreshToken;

      localStorage.setItem("auth_token", accessToken);
      localStorage.setItem("refresh_token", refreshToken);
    },

    logout() {
      this.$reset();

      localStorage.removeItem("auth_token");
      localStorage.removeItem("refresh_token");
      localStorage.removeItem("user_id");
      localStorage.removeItem("user_email");
      localStorage.removeItem("user_role");

      const userStore = useUserStore();
      const companyStore = useCompanyStore();

      userStore.currentUser = null;
      companyStore.clearCompany();
    },

    async initializeAuth() {
      const token = localStorage.getItem("auth_token");
      const userId = localStorage.getItem("user_id");
      const role = localStorage.getItem("user_role");

      if (token && userId && role) {
        this.accessToken = token;
        this.refreshToken = localStorage.getItem("refresh_token");
        this.userId = parseInt(userId);
        this.email = localStorage.getItem("user_email");
        this.role = role;

        try {
          await this.fetchUserAndCompany(this.userId, this.role);
        } catch (error) {
          console.error("Session invalid", error);
          this.logout();
        }
      }
    },
  },
});
