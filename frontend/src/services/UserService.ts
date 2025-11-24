import api from "./api";
import type { User } from "@/models";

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
  firstName: string;
  lastName: string;
  locationId: number;
  isCompany: boolean;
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

export class UserService {
  async authenticate(credentials: LoginCredentials): Promise<{
    accessToken: string;
    refreshToken: string;
    userId: number;
  }> {
    const encodedCredentials = btoa(
      `${credentials.email}:${credentials.password}`
    );

    const response = await api.head("/users", {
      headers: {
        Authorization: `Basic ${encodedCredentials}`,
        Accept: "application/vnd.grupi.user.v1+json",
      },
    });

    const accessToken = response.headers["x-grupi-access-token"];
    const refreshToken = response.headers["x-grupi-refresh-token"];
    const userId = response.headers["x-grupi-user-id"];

    if (!accessToken || !refreshToken || !userId) {
      throw new Error("Authentication failed: Missing required headers");
    }

    return {
      accessToken,
      refreshToken,
      userId: parseInt(userId),
    };
  }

  // UserController endpoints
  async getById(id: number): Promise<User> {
    const response = await api.get(`/users/${id}`, {
      headers: {
        Accept: "application/vnd.grupi.user.v1+json",
      },
    });
    return response.data;
  }

  async create(data: CreateUserData): Promise<User> {
    const response = await api.post("/users", data, {
      headers: {
        "Content-Type": "application/vnd.grupi.user.v1+json",
      },
    });
    return response.data;
  }

  async update(id: number, data: EditUserData): Promise<void> {
    await api.patch(`/users/${id}`, data, {
      headers: {
        "Content-Type": "application/vnd.grupi.user.v1+json",
      },
    });
  }

  async requestPasswordRecovery(data: RecoverPasswordEmailData): Promise<void> {
    await api.post("/users", data, {
      headers: {
        "Content-Type": "application/vnd.grupi.user.password.v1+json",
      },
    });
  }

  async recoverPassword(
    userId: number,
    data: RecoverPasswordData
  ): Promise<void> {
    await api.patch(`/users/${userId}`, data, {
      headers: {
        "Content-Type": "application/vnd.grupi.user.password.v1+json",
      },
    });
  }

  // Legacy/auth methods (may be handled by separate auth system)
  async getCurrentUser(): Promise<User> {
    const response = await api.get("/user/me");
    return response.data;
  }

  async login(
    credentials: LoginCredentials
  ): Promise<{ user: User; token: string }> {
    const response = await api.post("/api/user", credentials);

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem("auth_token", response.data.token);
    }

    return response.data;
  }

  async register(
    userData: RegisterData
  ): Promise<{ user: User; token: string }> {
    const response = await api.post("/auth/register", userData);

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem("auth_token", response.data.token);
    }

    return response.data;
  }

  async registerCompany(
    userData: CompanyRegisterData
  ): Promise<{ user: User; token: string }> {
    const formData = new FormData();

    // Add basic user data
    formData.append("name", userData.name);
    formData.append("email", userData.email);
    formData.append("password", userData.password);
    formData.append("confirmPassword", userData.confirmPassword);

    // Add company-specific data
    formData.append("companyName", userData.companyName);
    formData.append("cbu", userData.cbu);

    // Add location if provided
    if (userData.locationId) {
      formData.append("locationId", userData.locationId.toString());
    }

    // Add company image if provided
    if (userData.companyImage) {
      formData.append("companyImage", userData.companyImage);
    }

    const response = await api.post("/auth/register/company", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });

    // Store the token for future requests
    if (response.data.token) {
      localStorage.setItem("auth_token", response.data.token);
    }

    return response.data;
  }

  async logout(): Promise<void> {
    try {
      await api.post("/auth/logout");
    } finally {
      // Clear token regardless of API response
      localStorage.removeItem("auth_token");
    }
  }

  async updateProfile(userData: Partial<User>): Promise<User> {
    const response = await api.put("/user/profile", userData);
    return response.data;
  }

  async changePassword(data: {
    currentPassword: string;
    newPassword: string;
  }): Promise<void> {
    await api.put("/user/password", data);
  }

  async getUserPools(userId?: number): Promise<User[]> {
    const endpoint = userId ? `/users/${userId}/pools` : "/user/pools";
    const response = await api.get(endpoint);
    return response.data;
  }

  async requestPasswordReset(email: string): Promise<void> {
    await api.post("/auth/forgot-password", { email });
  }

  async resetPassword(data: PasswordResetData): Promise<void> {
    await api.post("/auth/reset-password", data);
  }

  // Initialize auth token from localStorage on app start
  initializeAuth(): void {
    const token = localStorage.getItem("auth_token");
    if (token) {
      // Token will be added by the interceptor
      console.log("Auth token initialized");
    }
  }
}

export const userService = new UserService();
