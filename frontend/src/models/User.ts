export interface User {
  id: number;

  firstName: string;
  lastName: string;
  email: string;

  validated: boolean;
  admin: boolean;

  locationId: number;

  self: string;
  companies: string;
  reports: string;
  requests: string;
}
