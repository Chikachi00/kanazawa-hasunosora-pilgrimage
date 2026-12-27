import { describe, expect, it } from 'vitest';
import type { Spot } from '../types';
import { buildGoogleMapsPlaceSearchUrl, buildGoogleMapsSpotUrl } from './googleMaps';

const baseSpot: Spot = {
  id: 'kz-station',
  nameJa: '金沢駅 鼓門',
  nameZh: '金泽站 鼓门',
  googleQuery: 'Kanazawa Station Tsuzumi-mon Gate',
  regionId: 'kanazawa',
  sourceTag: 'activity',
  placeType: 'station',
  lat: 36.578081,
  lng: 136.648176,
  description: '',
};

describe('googleMaps URL builders', () => {
  it('encodes place name biased around coordinates', () => {
    const url = buildGoogleMapsPlaceSearchUrl('金沢駅 / 鼓門', 36.578081, 136.648176);
    expect(url).toBe(
      `https://www.google.com/maps/search/${encodeURIComponent('金沢駅 鼓門')}/@36.578081,136.648176,17z`
    );
  });

  it('falls back to coordinate query when name is blank', () => {
    expect(buildGoogleMapsPlaceSearchUrl('   ', 36.5, 136.6)).toBe(
      'https://www.google.com/maps/search/?api=1&query=36.5,136.6'
    );
  });

  it('prefers googleQuery for unmodified built-in spot', () => {
    const url = buildGoogleMapsSpotUrl(baseSpot, false);
    expect(url).toContain(encodeURIComponent('Kanazawa Station Tsuzumi-mon Gate'));
    expect(url).toContain('@36.578081,136.648176,17z');
  });

  it('ignores legacy googleQuery when spot has cloud coord override', () => {
    const url = buildGoogleMapsSpotUrl(baseSpot, true);
    expect(url).toContain(encodeURIComponent('金沢駅 鼓門'));
    expect(url).not.toContain('Tsuzumi-mon');
  });

  it('ignores googleQuery for custom-* spots', () => {
    const customSpot: Spot = {
      ...baseSpot,
      id: 'custom-123456',
      nameJa: '新宿ビュッフェ',
      googleQuery: 'wrong legacy query',
    };
    const url = buildGoogleMapsSpotUrl(customSpot, false);
    expect(url).toContain(encodeURIComponent('新宿ビュッフェ'));
    expect(url).not.toContain('wrong');
  });
});
