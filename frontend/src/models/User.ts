import type { Company } from './Company';
import type { Location } from './Location';
import type { Report } from './Report';

export interface User {
  id: number;

  firstName: string;
  lastName: string;
  email: string;

  validated: boolean;
  admin: boolean;
  blockLevel: number;
  blockedUntil?: string;
  isBlocked: boolean;
  hasReports: boolean;
  isCompany: boolean;
  preferredLanguage?: 'en' | 'es';

  self: string;
  location: string;
  company?: string;
  reports: string;
  requests: string;
}

export interface EnrichedUser {
  user: User;
  company?: Company;
  location?: Location;
  reports?: Report[];
}
