import { describe, expect, it } from 'vitest';
import type { RegionConfig, Spot } from '../types';
import { formatDistance, parseCoordsInput } from './geo';
import { normalizeSearchText, searchSpotsGlobally } from './search';

const regions: RegionConfig[] = [
  { id: 'kanazawa', name: '金泽市内', nameJa: '金沢市内', group: '石川县', lat: 36.5613, lng: 136.6562, zoom: 13 },
  { id: 'kaga', name: '加贺温泉乡', nameJa: '加賀温泉郷', group: '石川县', lat: 36.3, lng: 136.35, zoom: 12 }
];

const spots: Spot[] = [
  {
    id: 'kz-station',
    nameJa: '金沢駅 鼓門',
    nameZh: '金泽站 鼓门',
    regionId: 'kanazawa',
    sourceTag: 'activity',
    placeType: 'station',
    lat: 36.578081,
    lng: 136.648176,
    description: '北陆新干线玄关口'
  },
  {
    id: 'kz-omicho',
    nameJa: '近江町市場',
    nameZh: '近江町市场',
    regionId: 'kanazawa',
    sourceTag: 'prep',
    placeType: 'meal',
    lat: 36.5718,
    lng: 136.6565,
    description: '花帆和沙耶香逛过的海鲜市场'
  },
  {
    id: 'kz-kenrokuen',
    nameJa: '兼六園',
    nameZh: '兼六园',
    regionId: 'kanazawa',
    sourceTag: 'card',
    placeType: 'spot',
    lat: 36.5621,
    lng: 136.6626,
    description: '日本三大名园'
  }
];

describe('geo utilities', () => {
  it('formats distances in meters and kilometers', () => {
    expect(formatDistance(320)).toBe('320m');
    expect(formatDistance(1460)).toBe('1.5km');
  });

  it('parses Google Maps pin, camera @lat,lng, and plain coordinate pairs', () => {
    expect(
      parseCoordsInput('https://www.google.com/maps/place/Test/@36.57,136.64,17z/data=!3d36.578081!4d136.648176')
    ).toEqual({ lat: 36.578081, lng: 136.648176 });

    expect(parseCoordsInput('https://www.google.com/maps/@36.5718,136.6565,16z')).toEqual({
      lat: 36.5718,
      lng: 136.6565
    });

    expect(parseCoordsInput('36.5621, 136.6626')).toEqual({
      lat: 36.5621,
      lng: 136.6626
    });

    expect(parseCoordsInput('99.1234, 136.6626')).toBeNull();
    expect(parseCoordsInput('not a coordinate')).toBeNull();
  });
});

describe('search utilities', () => {
  it('folds Japanese shinjitai, traditional kanji, and katakana into unified tokens', () => {
    expect(normalizeSearchText('金沢駅')).toBe('金泽站');
    expect(normalizeSearchText('カフェ')).toBe(normalizeSearchText('かふぇ'));
  });

  it('matches spots via shinjitai, romaji landmark aliases, and descriptions', () => {
    expect(searchSpotsGlobally(spots, '金沢駅', regions)[0]?.id).toBe('kz-station');
    expect(searchSpotsGlobally(spots, 'tsuzumimon', regions)[0]?.id).toBe('kz-station');
    expect(searchSpotsGlobally(spots, 'omicho', regions)[0]?.id).toBe('kz-omicho');
    expect(searchSpotsGlobally(spots, 'kenrokuen', regions)[0]?.id).toBe('kz-kenrokuen');
    expect(searchSpotsGlobally(spots, '花帆', regions).map((s) => s.id)).toContain('kz-omicho');
    expect(searchSpotsGlobally(spots, '   ', regions)).toHaveLength(3);
  });
});
