import type { Spot } from '../types';

/**
 * Build a Google Maps URL that searches for a place name biased around the
 * given coordinates (`@lat,lng,17z`), so Google Maps opens the real store/POI
 * detail page (reviews, photos, hours) instead of dropping a raw coordinate pin.
 */
export function buildGoogleMapsPlaceSearchUrl(name: string, lat: number, lng: number): string {
  const safeQuery = name.replace(/\//g, ' ').replace(/\s+/g, ' ').trim();
  if (!safeQuery) {
    return `https://www.google.com/maps/search/?api=1&query=${lat},${lng}`;
  }
  return `https://www.google.com/maps/search/${encodeURIComponent(safeQuery)}/@${lat},${lng},17z`;
}

/**
 * Build a Google Maps navigation URL for a pilgrimage spot.
 *
 * - For `custom-*` spots or spots whose coordinates were calibrated in the cloud,
 *   ignore any legacy built-in `googleQuery` and search by the current `nameJa`
 *   (fallback `nameZh`) centered at the calibrated `@lat,lng,17z`.
 * - For unmodified built-in spots, prefer `googleQuery` (fallback `nameJa`/`nameZh`)
 *   centered at `@lat,lng,17z`.
 */
export function buildGoogleMapsSpotUrl(spot: Spot, hasCoordOverride = false): string {
  const primaryName = (spot.nameJa || spot.nameZh || '').trim();
  const query =
    hasCoordOverride || spot.id.startsWith('custom-')
      ? primaryName
      : (spot.googleQuery || primaryName).trim();

  return buildGoogleMapsPlaceSearchUrl(query, spot.lat, spot.lng);
}
