import { describe, expect, it } from 'vitest';
import type { Spot } from '../types';
import { hydrateSpotsCatalog } from './spotCatalog';

const builtIn: Spot = {
  id: 'kz-omicho',
  nameJa: '近江町市場',
  nameZh: '近江町市场',
  regionId: 'kanazawa',
  sourceTag: 'activity',
  placeType: 'meal',
  lat: 36.5718,
  lng: 136.6565,
  description: 'Original desc',
  status: 'open',
};

const custom: Spot = {
  id: 'custom-1',
  nameJa: '吉崎なぎさ公園',
  nameZh: '吉崎渚公园',
  regionId: 'kaga',
  sourceTag: 'prep',
  placeType: 'spot',
  lat: 36.2889,
  lng: 136.2508,
  description: 'Custom desc',
};

describe('hydrateSpotsCatalog', () => {
  it('prepends custom spots before built-in spots', () => {
    const result = hydrateSpotsCatalog({
      builtInSpots: [builtIn],
      customSpots: [custom],
      globalSpotMedia: {},
      globalSpotCoords: {},
      globalSpotMeta: {},
      customImages: {},
    });
    expect(result.map((s) => s.id)).toEqual(['custom-1', 'kz-omicho']);
  });

  it('applies cloud coord, meta, and media overrides without mutating source', () => {
    const result = hydrateSpotsCatalog({
      builtInSpots: [builtIn],
      customSpots: [],
      globalSpotMedia: {
        'kz-omicho': {
          url: 'https://cdn.example.com/omicho.jpg',
          focus: '50% 20%',
          gallery: [{ url: 'https://cdn.example.com/omicho.jpg', focus: '50% 20%' }],
        },
      },
      globalSpotCoords: {
        'kz-omicho': { lat: 36.572, lng: 136.657 },
      },
      globalSpotMeta: {
        'kz-omicho': {
          status: 'closed_permanently',
          description: 'Updated desc',
        },
      },
      customImages: {},
    });
    expect(result[0].lat).toBe(36.572);
    expect(result[0].lng).toBe(136.657);
    expect(result[0].status).toBe('closed_permanently');
    expect(result[0].description).toBe('Updated desc');
    expect(result[0].image).toBe('https://cdn.example.com/omicho.jpg');
    expect(builtIn.status).toBe('open');
  });

  it('supports place_type, closed_days, hours clearing, and local customImage precedence', () => {
    const withHours: Spot = {
      ...builtIn,
      hours: '09:00-17:00',
      closedDays: ['Wed'],
    };
    const result = hydrateSpotsCatalog({
      builtInSpots: [withHours],
      customSpots: [],
      globalSpotMedia: {
        'kz-omicho': {
          url: 'https://cdn.example.com/global.jpg',
          focus: '50% 30%',
          gallery: [],
        },
      },
      globalSpotCoords: {},
      globalSpotMeta: {
        'kz-omicho': {
          place_type: 'station',
          region_id: 'kaga',
          source_tag: 'prep',
          hours: '',
          closed_days: ['Mon', 'Tue'],
        },
      },
      customImages: {
        'kz-omicho': 'data:image/jpeg;base64,LOCAL',
      },
    });
    expect(result[0].placeType).toBe('station');
    expect(result[0].regionId).toBe('kaga');
    expect(result[0].sourceTag).toBe('prep');
    expect(result[0].hours).toBeUndefined();
    expect(result[0].closedDays).toEqual(['Mon', 'Tue']);
    expect(result[0].image).toBe('data:image/jpeg;base64,LOCAL');
  });
});
