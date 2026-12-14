export type SourceTagId =
  | 'activity'
  | 'prep'
  | 'card'
  | 'art'
  | 'video'
  | 'wxm'
  | 'seiyuu'
  | 'collab'
  | 'other';

export type PlaceType =
  | 'station'
  | 'dessert'
  | 'drink'
  | 'meal'
  | 'cafe'
  | 'snack'
  | 'shop'
  | 'experience'
  | 'game'
  | 'spot'
  | 'passby';

export type SpotStatus =
  | 'open'
  | 'closed_permanently'
  | 'renovating'
  | 'removed'
  | 'no_photo';

export type WeekdayCode = 'Mon' | 'Tue' | 'Wed' | 'Thu' | 'Fri' | 'Sat' | 'Sun';

export interface SpotMediaItem {
  url: string;
  focus?: string;
  caption?: string;
}

export interface Spot {
  id: string;
  nameJa: string;
  nameZh: string;
  googleQuery?: string;
  regionId: string;
  subAreaId?: string;
  parentId?: string;
  sourceTag: SourceTagId;
  placeType: PlaceType;
  lat: number;
  lng: number;
  description: string;
  descriptionJa?: string;
  descriptionEn?: string;
  descriptionKo?: string;
  hours?: string;
  closedDays?: WeekdayCode[];
  reservationRequired?: boolean;
  status?: SpotStatus;
  image?: string;
  imageFocus?: string;
  gallery?: SpotMediaItem[];
  anitabiId?: string;
}

export interface CategoryConfig {
  id: SourceTagId;
  short: string;
  label: string;
  fullLabel: string;
  color: string;
  bgColor: string;
  placeholderColor: string;
  order: number;
}

export interface SubAreaConfig {
  id: string;
  name: string;
  lat: number;
  lng: number;
  zoom: number;
}

export interface RegionConfig {
  id: string;
  name: string;
  nameJa: string;
  group: string;
  lat: number;
  lng: number;
  zoom: number;
  subAreas?: SubAreaConfig[];
}

export interface RegionsFile {
  defaultRegionId: string;
  regions: RegionConfig[];
}

export interface MapBounds {
  north: number;
  south: number;
  east: number;
  west: number;
}
