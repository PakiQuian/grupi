import i18n from '@/i18n';

/**
 * Default currency code
 */
export const DEFAULT_CURRENCY = 'ARS';

/**
 * Maps locale to appropriate locale string for currency formatting
 */
const getCurrencyLocale = (locale: string): string => {
  if (locale.startsWith('es')) {
    return 'es-AR'; // Argentine Spanish for ARS
  }
  return 'en-US'; // English US as fallback
};

/**
 * Formats a number as currency using ARS (Argentine Peso) as the default currency.
 * The locale formatting (number format, decimal separators, etc.) respects the current i18n locale.
 *
 * @param value - The numeric value to format
 * @param currency - Optional currency code (defaults to ARS)
 * @returns Formatted currency string
 */
export const formatCurrency = (value: number, currency: string = DEFAULT_CURRENCY): string => {
  const currentLocale = i18n.global.locale.value as string;
  const currencyLocale = getCurrencyLocale(currentLocale);

  return new Intl.NumberFormat(currencyLocale, {
    style: 'currency',
    currency,
  }).format(value);
};

/**
 * Creates a currency formatter function that can be used in computed properties
 * This is useful for reactive currency formatting in Vue components
 *
 * @param currency - Optional currency code (defaults to ARS)
 * @returns A function that formats numbers as currency
 */
export const createCurrencyFormatter = (currency: string = DEFAULT_CURRENCY) => {
  return (value: number): string => formatCurrency(value, currency);
};

