import { defineStore } from "pinia";
import { userService } from "@/services";
import type { User } from "@/models";

import type {
  LoginCredentials,
  RegisterData,
  CompanyRegisterData,
} from "@/services/UserService";

export enum UserRole {
  ADMIN = "ROLE_ADMIN",
  COMPANY_VERIFIED = "ROLE_COMPANY_VERIFIED",
  COMPANY_UNVERIFIED = "ROLE_COMPANY_UNVERIFIED",
  COMPANY_PENDING = "ROLE_COMPANY_PENDING",
  CLIENT = "ROLE_CLIENT",
}

interface AuthTokens {
  accessToken: string;
  refreshToken: string;
  userId: number;
  email: string;
  role: string;
}

export const useUserStore = defineStore("user", {
  state: () => ({
    currentUser: null as User | null,
    accessToken: null as string | null,
    refreshToken: null as string | null,
    userId: null as number | null,
    email: null as string | null,
    role: null as UserRole | null,
    isAuthenticated: false,
    isLoading: false,
    error: null as string | null,
  }),

  getters: {
    hasLocation: (state) => {
      return state.currentUser?.location != null;
    },

    getUserId: (state) => {
      return state.userId || state.currentUser?.id;
    },

    isUser: (state) => {
      return state.role === UserRole.CLIENT;
    },

    isCompany: (state) => {
      return (
        state.role === UserRole.COMPANY_VERIFIED ||
        state.role === UserRole.COMPANY_UNVERIFIED ||
        state.role === UserRole.COMPANY_PENDING
      );
    },

    isAdmin: (state) => {
      return state.role === UserRole.ADMIN;
    },

    hasRole: (state) => (role: UserRole | string) => {
      return state.role === role;
    },
  },

  actions: {
    setUser(user: User) {
      this.currentUser = user;
      this.isAuthenticated = true;
      this.error = null;
      console.log("User state updated:", user);
    },

    setTokens(tokens: AuthTokens) {
      this.accessToken = tokens.accessToken;
      this.refreshToken = tokens.refreshToken;
      this.userId = tokens.userId;
      this.email = tokens.email;
      this.role = tokens.role as UserRole;
      this.isAuthenticated = true;

      console.log("Auth tokens set for user ID:", tokens.userId);
      console.log("User role:", tokens.role);

      localStorage.setItem("auth_token", tokens.accessToken);
      localStorage.setItem("refresh_token", tokens.refreshToken);
      localStorage.setItem("user_id", tokens.userId.toString());
      localStorage.setItem("user_email", tokens.email);
      localStorage.setItem("user_role", tokens.role);
    },

    clearTokens() {
      this.accessToken = null;
      this.refreshToken = null;
      this.userId = null;
      this.email = null;
      this.role = null;

      localStorage.removeItem("auth_token");
      localStorage.removeItem("refresh_token");
      localStorage.removeItem("user_id");
      localStorage.removeItem("user_email");
      localStorage.removeItem("user_role");
    },

    async login(credentials: LoginCredentials) {
      this.isLoading = true;
      this.error = null;

      try {
        const authData = await userService.authenticate(credentials);

        this.setTokens(authData);

        const user = await userService.getById(authData.userId);

        this.setUser(user);

        return user;
      } catch (error) {
        this.error = error instanceof Error ? error.message : "Login failed";
        this.clearTokens();
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async register(userData: RegisterData) {
      this.isLoading = true;
      this.error = null;

      try {
        const response = await userService.register(userData);
        this.setUser(response.user);
        return response.user;
      } catch (error) {
        this.error =
          error instanceof Error ? error.message : "Registration failed";
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async registerCompany(userData: CompanyRegisterData) {
      this.isLoading = true;
      this.error = null;

      try {
        const response = await userService.registerCompany(userData);
        this.setUser(response.user);
        return response.user;
      } catch (error) {
        this.error =
          error instanceof Error
            ? error.message
            : "Company registration failed";
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async logout() {
      this.isLoading = true;
      this.currentUser = null;
      this.isAuthenticated = false;
      this.clearTokens();
      this.error = null;
      this.isLoading = false;
    },

    async fetchCurrentUser() {
      this.isLoading = true;
      this.error = null;

      try {
        const userId = localStorage.getItem("user_id");
        if (!userId) {
          throw new Error("No user ID found");
        }

        const user = await userService.getById(parseInt(userId));
        this.setUser(user);
        return user;
      } catch (error) {
        console.error("Failed to fetch current user:", error);
        this.logout();
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async updateProfile(userData: Partial<User>) {
      this.isLoading = true;
      this.error = null;

      try {
        const updatedUser = await userService.updateProfile(userData);
        this.setUser(updatedUser);
        return updatedUser;
      } catch (error) {
        this.error =
          error instanceof Error ? error.message : "Profile update failed";
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    initializeAuth() {
      const token = localStorage.getItem("auth_token");
      const refreshToken = localStorage.getItem("refresh_token");
      const userId = localStorage.getItem("user_id");
      const email = localStorage.getItem("user_email");
      const role = localStorage.getItem("user_role");

      if (token && refreshToken && userId && email && role) {
        this.accessToken = token;
        this.refreshToken = refreshToken;
        this.userId = parseInt(userId);
        this.email = email;
        this.role = role as UserRole;
        this.isAuthenticated = true;
      }
    },

    clearError() {
      this.error = null;
    },
  },
});
