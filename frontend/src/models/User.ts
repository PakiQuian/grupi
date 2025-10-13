import type { Location } from './Location'
import type { Company } from './Company'

export interface User {
  id: number
  name?: string
  email: string
  username?: string
  firstName?: string
  lastName?: string
  displayName?: string
  validated?: boolean
  admin?: boolean
  location?: Location
  company?: Company
  // Add other user properties as needed
}