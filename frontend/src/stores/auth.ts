import { defineStore } from 'pinia';
import { userService, api } from '@/services';
import type { LoginCredentials, RegisterData, CompanyRegisterData } from '@/services/UserService';
import type { User, Company, Location } from '@/models';
import router from '@/router';

interface AuthState {
  isLoading: boolean;
  error: string | null;
  accessToken: string | null;
  refreshToken: string | null;
  userId: number | null;
  email: string | null;
  role: string | null;
  currentUser: User | null;
  currentCompany: Company | null;
  preferredLocation: Location | null;
  accountValidated: boolean;
}

export enum UserRole {
  ADMIN = 'ROLE_ADMIN',
  COMPANY_VERIFIED = 'ROLE_COMPANY_VERIFIED',
  COMPANY_UNVERIFIED = 'ROLE_COMPANY_UNVERIFIED',
  COMPANY_PENDING = 'ROLE_COMPANY_PENDING',
  CLIENT = 'ROLE_CLIENT',
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    isLoading: false,
    error: null,
    accessToken: null,
    refreshToken: null,
    userId: null,
    email: null,
    role: null,
    currentUser: null,
    currentCompany: null,
    preferredLocation: null,
    accountValidated: true,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,
    isAdmin: (state) => state.role === UserRole.ADMIN,
    isCompany: (state) => state.role === UserRole.COMPANY_VERIFIED || state.role === UserRole.COMPANY_UNVERIFIED || state.role === UserRole.COMPANY_PENDING,
    isUser: (state) => state.role === UserRole.CLIENT,
    hasRole: (state) => (role: UserRole | string) => state.role === role,

    hasLocation: (state): boolean => {
      const locId = state.preferredLocation?.id;
      return locId !== undefined && locId !== null && locId !== 0;
    },

    getUserId: (state): number | undefined => {
      return state.currentUser?.id;
    },

    getCompanyId: (state): number | undefined => {
      return state.currentCompany?.id;
    },

    companiesLink: (state): string | undefined => {
      return state.currentUser?.companies;
    },
  },

  actions: {
    setUser(rawUser: any) {
      let finalId = rawUser.id;

      if (!finalId && rawUser.self) {
        const parts = rawUser.self.split('/');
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

    setCompany(company: Company) {
      this.currentCompany = company;
    },

    clearCompany() {
      this.currentCompany = null;
    },

    setPreferredLocation(location: Location) {
      this.preferredLocation = location;
    },

    clearPreferredLocation() {
      this.preferredLocation = null;
    },

    clearError() {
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
        this.error = error instanceof Error ? error.message : 'Registration failed';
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
        this.error = error instanceof Error ? error.message : 'Company registration failed';
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async fetchCurrentUser(userId?: number) {
      this.isLoading = true;
      this.error = null;
      try {
        const id = userId || this.currentUser?.id;
        if (!id) {
          throw new Error('No user ID provided');
        }

        const user = await userService.getById(id);
        this.setUser(user);
        return user;
      } catch (error) {
        console.error('Failed to fetch current user:', error);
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
        this.error = error instanceof Error ? error.message : 'Profile update failed';
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    async login(credentials: LoginCredentials) {
      this.isLoading = true;
      this.error = null;

      try {
        const authData = await userService.authenticate(credentials);
        this.setAuthData(authData);
        if (typeof authData.accountValidated === 'boolean') {
          this.accountValidated = authData.accountValidated;
        }
        await this.fetchUserCompanyAndLocation(authData.userId, authData.role);
      } catch (err: any) {
        this.error = err?.message || 'Login failed';
        this.logout();
        throw err;
      } finally {
        this.isLoading = false;
      }
    },

    async fetchUserCompanyAndLocation(userId: number, role: string) {
      try {
        const user = await userService.getById(userId);
        this.setUser(user);

        const isCompanyUser = ['ROLE_COMPANY_VERIFIED', 'ROLE_COMPANY_UNVERIFIED'].includes(role);

        const companiesLink = user.companies;
        const locationLink = user.location;

        if (isCompanyUser && companiesLink) {
          try {
            const response = await api.get(companiesLink);

            if (Array.isArray(response.data) && response.data.length > 0) {
              this.setCompany(response.data[0]);
            } else {
              console.warn('User has company role but API returned no companies.');
              this.clearCompany();
            }
          } catch (companyErr) {
            console.error('Failed to fetch company via link', companyErr);
            this.clearCompany();
          }
        } else {
          this.clearCompany();
        }

        if (locationLink) {
          try {
            const response = await api.get(locationLink);
            this.setPreferredLocation(response.data);
          } catch (locationErr) {
            console.error('Failed to fetch location via link', locationErr);
            this.clearPreferredLocation();
          }
        }
      } catch (err) {
        console.error('Failed to fetch user profile', err);
        throw err;
      }
    },

    setAuthData(data: { accessToken: string; refreshToken: string; userId: number; email: string; role: string; accountValidated?: boolean }) {
      this.accessToken = data.accessToken;
      this.refreshToken = data.refreshToken;
      this.userId = data.userId;
      this.email = data.email;
      this.role = data.role;
      if (typeof data.accountValidated === 'boolean') {
        this.accountValidated = data.accountValidated;
      }

      localStorage.setItem('auth_token', data.accessToken);
      localStorage.setItem('refresh_token', data.refreshToken);
      localStorage.setItem('user_id', String(data.userId));
      localStorage.setItem('user_email', data.email);
      localStorage.setItem('user_role', data.role);
      if (typeof data.accountValidated === 'boolean') {
        localStorage.setItem('account_validated', String(data.accountValidated));
      }
    },

    setTokens(accessToken: string, refreshToken: string) {
      this.accessToken = accessToken;
      this.refreshToken = refreshToken;

      localStorage.setItem('auth_token', accessToken);
      localStorage.setItem('refresh_token', refreshToken);
    },

    logout() {
      router.push('/');

      this.$reset();

      this.currentUser = null;
      this.clearCompany();
      this.clearPreferredLocation();

      localStorage.removeItem('auth_token');
      localStorage.removeItem('refresh_token');
      localStorage.removeItem('user_id');
      localStorage.removeItem('user_email');
      localStorage.removeItem('user_role');
      localStorage.removeItem('account_validated');
    },

    async initializeAuth() {
      const token = localStorage.getItem('auth_token');
      const refreshToken = localStorage.getItem('refresh_token');
      const userId = localStorage.getItem('user_id');
      const role = localStorage.getItem('user_role');
      const email = localStorage.getItem('user_email');
      const accountValidated = localStorage.getItem('account_validated');

      if (token && refreshToken && userId && role && email) {
        this.accessToken = token;
        this.refreshToken = refreshToken;
        this.userId = parseInt(userId);
        this.email = email;
        this.role = role;
        if (accountValidated !== null) {
          this.accountValidated = accountValidated === 'true';
        }

        try {
          await this.fetchUserCompanyAndLocation(this.userId, this.role);
        } catch (error) {
          console.error('Session invalid', error);
          this.logout();
        }
      }
    },
  },
});
