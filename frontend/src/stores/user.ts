import { defineStore } from "pinia";
import { userService } from "@/services";
import type { User } from "@/models";

import type {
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

export const useUserStore = defineStore("user", {
  state: () => ({
    currentUser: null as User | null,
    isLoading: false,
    error: null as string | null,
    accountValidated: true as boolean,
  }),

  getters: {
    hasLocation: (state): boolean => {
      const locId = state.currentUser?.locationId;
      return locId !== undefined && locId !== null && locId !== 0;
    },

    getUserId: (state): number | undefined => {
      return state.currentUser?.id;
    },

    companiesLink: (state): string | undefined => {
      return state.currentUser?.companies;
    },

    isAdmin: (state): boolean => {
      return !!state.currentUser?.admin;
    },
  },

  actions: {
    setUser(rawUser: any) {
      let finalId = rawUser.id;

      if (!finalId && rawUser.self) {
        const parts = rawUser.self.split("/");
        const idStr = parts[parts.length - 1] || parts[parts.length - 2];
        finalId = parseInt(idStr);
      }

      const cleanUser: User = {
        ...rawUser,
        id: finalId,
      };

      this.currentUser = cleanUser;
      this.error = null;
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
      this.isLoading = false;
      this.currentUser = null;
      this.error = null;
    },

    async fetchCurrentUser(userId?: number) {
      this.isLoading = true;
      this.error = null;
      try {
        const id = userId || this.currentUser?.id;
        if (!id) {
          throw new Error("No user ID provided");
        }

        const user = await userService.getById(id);
        this.setUser(user);
        return user;
      } catch (error) {
        console.error("Failed to fetch current user:", error);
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

    clearError() {
      this.error = null;
    },
  },
});
