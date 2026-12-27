import type { SpotMediaOverride, SpotMetaOverride } from '../lib/supabase';
import type { SourceTagId, Spot, WeekdayCode } from '../types';

export interface HydrateSpotsInput {
  builtInSpots: Spot[];
  customSpots: Spot[];
  globalSpotMedia: Record<string, SpotMediaOverride>;
  globalSpotCoords: Record<string, { lat: number; lng: number }>;
  globalSpotMeta: Record<string, SpotMetaOverride>;
  customImages: Record<string, string>;
}

/**
 * Pure merge of built-in spots + cloud custom spots + media/coord/meta overrides + local custom images.
 */
export function hydrateSpotsCatalog({
  builtInSpots,
  customSpots,
  globalSpotMedia,
  globalSpotCoords,
  globalSpotMeta,
  customImages
}: HydrateSpotsInput): Spot[] {
  const combined = customSpots.length > 0 ? [...customSpots, ...builtInSpots] : builtInSpots;
  const hasGlobal = Object.keys(globalSpotMedia).length > 0;
  const hasCoords = Object.keys(globalSpotCoords).length > 0;
  const hasMeta = Object.keys(globalSpotMeta).length > 0;
  const hasLocal = Object.keys(customImages).length > 0;
  if (!hasGlobal && !hasCoords && !hasMeta && !hasLocal) return combined;

  return combined.map((s) => {
    const globalItem = globalSpotMedia[s.id];
    const coordItem = globalSpotCoords[s.id];
    const metaItem = globalSpotMeta[s.id];
    const img = customImages[s.id] || globalItem?.url || s.image;
    const focus = globalItem?.focus || s.imageFocus;
    const gallery = globalItem?.gallery;
    const lat = coordItem ? coordItem.lat : s.lat;
    const lng = coordItem ? coordItem.lng : s.lng;
    const nameZh = metaItem?.name_zh ? metaItem.name_zh : s.nameZh;
    const nameJa = metaItem?.name_ja ? metaItem.name_ja : s.nameJa;
    const sourceTag = (metaItem?.source_tag as SourceTagId) || s.sourceTag;
    const regionId = metaItem?.region_id || s.regionId;
    const placeType = (metaItem?.place_type as Spot['placeType']) || s.placeType;
    const description =
      metaItem?.description !== undefined && metaItem?.description !== null
        ? metaItem.description
        : s.description;
    const hours =
      metaItem?.hours !== undefined && metaItem?.hours !== null
        ? metaItem.hours || undefined
        : s.hours;
    const closedDays =
      metaItem?.closed_days !== undefined && metaItem?.closed_days !== null
        ? (metaItem.closed_days as WeekdayCode[])
        : s.closedDays;
    const status =
      metaItem?.status !== undefined && metaItem?.status !== null
        ? (metaItem.status as Spot['status'])
        : s.status;

    if (
      !metaItem &&
      img === s.image &&
      focus === s.imageFocus &&
      !gallery &&
      lat === s.lat &&
      lng === s.lng
    ) {
      return s;
    }

    return {
      ...s,
      nameZh,
      nameJa,
      sourceTag,
      regionId,
      placeType,
      description,
      hours,
      closedDays,
      status,
      lat,
      lng,
      image: img,
      imageFocus: focus,
      gallery
    };
  });
}
