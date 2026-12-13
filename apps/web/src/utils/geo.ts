export function haversineMeters(
  lat1: number,
  lng1: number,
  lat2: number,
  lng2: number
): number {
  const R = 6371000;
  const toRad = (d: number) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

export function formatDistance(meters: number): string {
  if (meters < 1000) {
    return `${Math.round(meters)}m`;
  }
  return `${(meters / 1000).toFixed(1)}km`;
}

/**
 * Parse latitude/longitude from:
 * - Google Maps right-click copy: "36.57808, 136.64782" or "36.57808 136.64782"
 * - Google Maps URL with exact pin: "...!3d36.57808!4d136.64782..."
 * - Google Maps URL with camera: ".../@36.57808,136.64782,17z..."
 * - Query param: "?q=36.57808,136.64782"
 */
export function parseCoordsInput(raw: string): { lat: number; lng: number } | null {
  const text = raw.trim();
  if (!text) return null;

  // 1. Highest accuracy: Google Maps place pin !3d<lat>!4d<lng>
  const bangMatch = text.match(/!3d(-?\d+\.\d+)!4d(-?\d+\.\d+)/);
  if (bangMatch) {
    const lat = Number(bangMatch[1]);
    const lng = Number(bangMatch[2]);
    if (isValidLatLng(lat, lng)) return { lat: round6(lat), lng: round6(lng) };
  }

  // 2. Google Maps @lat,lng
  const atMatch = text.match(/@(-?\d+\.\d+)\s*,\s*(-?\d+\.\d+)/);
  if (atMatch) {
    const lat = Number(atMatch[1]);
    const lng = Number(atMatch[2]);
    if (isValidLatLng(lat, lng)) return { lat: round6(lat), lng: round6(lng) };
  }

  // 3. Plain "lat, lng" or "lat lng" or "q=lat,lng"
  const pairMatch = text.match(/(-?\d{1,2}\.\d{3,})\s*[,\s]\s*(-?\d{1,3}\.\d{3,})/);
  if (pairMatch) {
    const lat = Number(pairMatch[1]);
    const lng = Number(pairMatch[2]);
    if (isValidLatLng(lat, lng)) return { lat: round6(lat), lng: round6(lng) };
  }

  return null;
}

function isValidLatLng(lat: number, lng: number): boolean {
  return Number.isFinite(lat) && Number.isFinite(lng) && lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
}

function round6(n: number): number {
  return Number(n.toFixed(6));
}
