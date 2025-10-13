import type { Location } from '@/models'

export const mockLocations: (Location & { poolsCount: number })[] = [
  { id: 1, name: 'No Location', poolsCount: 0 },
  { id: 2, name: 'Downtown', poolsCount: 12 },
  { id: 3, name: 'Westside', poolsCount: 8 },
  { id: 4, name: 'Uptown', poolsCount: 15 },
  { id: 5, name: 'Eastside', poolsCount: 6 },
  { id: 6, name: 'Suburbs', poolsCount: 9 },
  { id: 7, name: 'City Center', poolsCount: 18 },
  { id: 8, name: 'Industrial District', poolsCount: 4 }
]