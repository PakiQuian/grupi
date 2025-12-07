import type { CachedListResponse } from '@/models/Http';
import api from './api';
import type { User } from '@/models';

export interface LoginCredentials {
  email: string;
  password: string;
}

export interface RegisterData {
  name: string;
  email: string;
  password: string;
  confirmPassword: string;
  locationId?: number;
  preferredLanguage?: 'en' | 'es';
}

export interface CompanyRegisterData extends RegisterData {
  companyName: string;
  cbu: string;
  companyImage?: File;
}

export interface PasswordResetData {
  password: string;
  passwordConfirmation: string;
  recoveryToken: string;
}

export interface CreateUserData {
  email: string;
  password: string;
  passwordConfirmation: string;
  firstName: string;
  lastName: string;
  locationId: number;
  isCompany: boolean;
  preferredLanguage?: 'en' | 'es';
}

export interface EditUserData {
  firstName: string;
  lastName: string;
  locationId: number;
}

export interface RecoverPasswordEmailData {
  email: string;
}

export interface RecoverPasswordData {
  password: string;
}

interface JwtPayload {
  userId: number;
  role: string | string[];
  sub: string;
  iat: number;
  exp: number;
}

export interface UserListParams {}

export class UserService {
  private decodeJwt(token: string): JwtPayload {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join(''),
      );
      return JSON.parse(jsonPayload);
    } catch (error) {
      throw new Error('Invalid JWT token format');
    }
  }

  async authenticate(credentials: LoginCredentials): Promise<{
    accessToken: string;
    refreshToken: string;
    userId: number;
    email: string;
    role: string;
    accountValidated?: boolean;
  }> {
    const encodedCredentials = btoa(`${credentials.email}:${credentials.password}`);

    const response = await api.head('/users', {
      headers: {
        Authorization: `Basic ${encodedCredentials}`,
        Accept: 'application/vnd.grupi.user.v1+json',
      },
    });

    const accessToken = response.headers['x-grupi-access-token'];
    const refreshToken = response.headers['x-grupi-refresh-token'];
    const accountValidatedHeader = response.headers['x-grupi-account-validated'];

    if (!accessToken || !refreshToken) {
      throw new Error('Authentication failed: Missing required headers');
    }

    const payload = this.decodeJwt(accessToken);

    let role: string;
    if (Array.isArray(payload.role)) {
      role = payload.role[0];
    } else {
      role = payload.role;
    }

    // Check if account validation header is present
    let accountValidated: boolean | undefined = undefined;
    if (accountValidatedHeader === 'true') {
      accountValidated = true;
    } else if (accountValidatedHeader === 'false') {
      accountValidated = false;
    }

    return {
      accessToken,
      refreshToken,
      userId: payload.userId,
      email: payload.sub,
      role,
      accountValidated,
    };
  }

  async list(params?: UserListParams, currentEtag?: string | null): Promise<CachedListResponse<User[]>> {
    const headers: Record<string, string> = {};
    if (currentEtag) {
      headers['If-None-Match'] = `"${currentEtag}"`;
    }
    const response = await api.get('/users', { params, headers });
    if (response.status === 304) {
      return {
        data: [],
        notModified: true,
        etag: currentEtag || null,
        totalCount: 0,
      };
    }
    const etag = response.headers['etag'] || null;
    return {
      data: response.data,
      notModified: false,
      etag: etag,
      totalCount: parseInt(response.headers['x-total-count'] || '0', 10),
    };
  }

  async getById(id: number): Promise<User> {
    const response = await api.get(`/users/${id}`, {
      headers: {
        Accept: 'application/vnd.grupi.user.v1+json',
      },
    });
    return response.data;
  }

  async create(data: CreateUserData): Promise<User> {
    const response = await api.post('/users', data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.user.v1+json',
      },
    });
    return response.data;
  }

  async update(id: number, data: EditUserData): Promise<void> {
    await api.patch(`/users/${id}`, data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.user.v1+json',
      },
    });
  }

  async requestPasswordRecovery(data: RecoverPasswordEmailData): Promise<void> {
    await api.patch('/users', data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.user.recover.password.v1+json',
      },
    });
  }

  async recoverPassword(email: string, token: string, data: RecoverPasswordData): Promise<void> {
    // First, authenticate with Basic Auth (email:token) to get userId
    const encodedCredentials = btoa(`${email}:${token}`);

    const authResponse = await api.head('/users', {
      headers: {
        Authorization: `Basic ${encodedCredentials}`,
        Accept: 'application/vnd.grupi.user.v1+json',
      },
    });

    const userId = authResponse.headers['x-grupi-user-id'];
    if (!userId) {
      throw new Error('Failed to authenticate with recovery token');
    }

    // Then send the password reset request with Basic Auth
    await api.patch(`/users/${userId}`, data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.user.recover.password.v1+json',
        Authorization: `Basic ${encodedCredentials}`,
      },
    });
  }

  // Legacy/auth methods (may be handled by separate auth system)
  async getCurrentUser(): Promise<User> {
    const response = await api.get('/user/me');
    return response.data;
  }

  async login(credentials: LoginCredentials): Promise<{ user: User; token: string }> {
    const response = await api.post('/api/user', credentials);

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem('auth_token', response.data.token);
    }

    return response.data;
  }

  async register(userData: RegisterData): Promise<{ user: User; token: string }> {
    const response = await api.post('/auth/register', userData);

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem('auth_token', response.data.token);
    }

    return response.data;
  }

  async registerCompany(userData: CompanyRegisterData): Promise<{ user: User; token: string }> {
    const formData = new FormData();

    // Add basic user data
    formData.append('name', userData.name);
    formData.append('email', userData.email);
    formData.append('password', userData.password);
    formData.append('confirmPassword', userData.confirmPassword);

    // Add company-specific data
    formData.append('companyName', userData.companyName);
    formData.append('cbu', userData.cbu);

    // Add location if provided
    if (userData.locationId) {
      formData.append('locationId', userData.locationId.toString());
    }

    // Add company image if provided
    if (userData.companyImage) {
      formData.append('companyImage', userData.companyImage);
    }

    const response = await api.post('/auth/register/company', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem('auth_token', response.data.token);
    }

    return response.data;
  }

  async updateProfile(userData: Partial<User>): Promise<User> {
    const response = await api.put('/user/profile', userData);
    return response.data;
  }

  async changePassword(userId: number, data: { oldPassword: string; newPassword: string }): Promise<void> {
    await api.patch(`/users/${userId}`, data, {
      headers: {
        'Content-Type': 'application/vnd.grupi.user.change.password.v1+json',
      },
    });
  }

  async getUserPools(userId?: number): Promise<User[]> {
    const endpoint = userId ? `/users/${userId}/pools` : '/user/pools';
    const response = await api.get(endpoint);
    return response.data;
  }

  async updatePreferredLanguage(userId: number, language: 'en' | 'es'): Promise<void> {
    await api.patch(
      `/users/${userId}`,
      { language },
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.user.language.v1+json',
        },
      },
    );
  }

  async blockUser(userId: number): Promise<void> {
    await api.patch(
      `/users/${userId}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.user.block.v1+json',
        },
      },
    );
  }

  async requestValidationEmail(userId: number): Promise<void> {
    await api.patch(
      `/users/${userId}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.grupi.user.validation.v1+json',
        },
      },
    );
  }

  // Initialize auth token from localStorage on app start
  initializeAuth(): void {
    const token = localStorage.getItem('auth_token');
    if (token) {
      // Token will be added by the interceptor
      console.log('Auth token initialized');
    }
  }
}

export const userService = new UserService();
