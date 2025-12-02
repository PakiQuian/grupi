export interface User {
  id: number;

  firstName: string;
  lastName: string;
  email: string;

  validated: boolean;
  admin: boolean;
  blockLevel?: number;
  blockedUntil?: string;
  isBlocked?: boolean;
  hasReports?: boolean;

  self: string;
  location: string;
  company: string;
  reports: string;
  requests: string;
}
