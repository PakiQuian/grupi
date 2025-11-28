// TODO: Esto esta mal pero funciona. Verificar si se debe agregar al DTO o llamara a cada category por separado con caching
function extractIdFromUrl(url: string | undefined): number | null {
  if (!url) return null;
  const match = url.match(/\/(\d+)(?:\/?$)/);
  return match ? parseInt(match[1], 10) : null;
}

export { extractIdFromUrl };
