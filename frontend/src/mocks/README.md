# Mock Data

This folder contains mock data that can be used throughout the application during development, before the actual API is ready.

## Structure

- `products.ts` - Mock product data with complete product information
- `companies.ts` - Mock company/vendor data
- `categories.ts` - Mock category data with product counts
- `pools.ts` - Mock pool data with complete pool information including product details
- `locations.ts` - Mock location data with pool counts
- `index.ts` - Main export file for easy importing

## Usage

### Import all mock data:
```typescript
import { mockProducts, mockCompanies, mockCategories, mockPools, mockLocations } from '@/mocks'
```

### Import specific mock data:
```typescript
import { mockProducts } from '@/mocks/products'
import { mockCompanies } from '@/mocks/companies'
import { mockCategories } from '@/mocks/categories'
```

### Import types:
```typescript
import type { Product, Company, CategoryWithCount, Pool } from '@/mocks'
// or from models directly:
import type { Product, Company, CategoryWithCount, Pool } from '@/models'
```

## Benefits

1. **Centralized**: All mock data is in one place
2. **Reusable**: Other components can easily reference the same mock data
3. **Type-safe**: All mock data is properly typed with TypeScript
4. **Consistent**: Ensures consistent data across the application
5. **Easy to maintain**: Changes to mock data only need to be made in one place

## Adding New Mock Data

1. Create a new file in this directory (e.g., `users.ts`)
2. Define your mock data with proper typing
3. Export it from the file
4. Add the export to `index.ts`
5. Update this README if necessary

## Example

```typescript
// mocks/users.ts
import type { User } from '@/models'

export const mockUsers: User[] = [
  {
    id: 1,
    name: 'John Doe',
    email: 'john@example.com'
  }
  // ... more users
]

// mocks/index.ts
export { mockUsers } from './users'

// In your component
import { mockUsers } from '@/mocks'
```

## Migration to Real API

When the actual API is ready, simply replace the mock data imports with actual API calls in your components. The interface should remain the same, making the transition seamless.