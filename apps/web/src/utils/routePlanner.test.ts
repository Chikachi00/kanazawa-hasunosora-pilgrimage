import { describe, expect, it } from 'vitest';
import type { Spot } from '../types';
import { buildGoogleMapsMultiStopUrl, optimizePilgrimageRoute } from './routePlanner';

function makeSpot(id: string, lat: number, lng: number, extra?: Partial<Spot>): Spot {
  return {
    id,
    nameJa: id,
    nameZh: id,
    sourceTag: 'activity',
    placeType: 'spot',
    regionId: 'kanazawa',
    lat,
    lng,
    description: '',
    ...extra
  };
}

describe('optimizePilgrimageRoute', () => {
  it('orders spots optimally with Held-Karp for N <= 12 and appends permanently closed spots last', () => {
    const startLat = 36.5781;
    const startLng = 136.6482; // Kanazawa Station
    const far = makeSpot('far', 36.5621, 136.6626);
    const near = makeSpot('near', 36.575, 136.652);
    const mid = makeSpot('mid', 36.5718, 136.6565, { closedDays: ['Wed'] });
    const closed = makeSpot('closed', 36.577, 136.649, { status: 'closed_permanently' });

    const res = optimizePilgrimageRoute([far, closed, mid, near], startLat, startLng, 'Wed');
    expect(res.algorithmLabel).toContain('Held-Karp');
    expect(res.stops.map((s) => s.spot.id)).toEqual(['near', 'mid', 'far', 'closed']);
    expect(res.stops[1].isClosedOnDay).toBe(true);
    expect(res.stops[3].isPermanentlyClosed).toBe(true);
  });

  it('switches to 2-Opt for N > 12', () => {
    const spots = Array.from({ length: 14 }, (_, i) =>
      makeSpot(`s${i}`, 36.56 + i * 0.002, 136.65 + (i % 3) * 0.002)
    );
    const res = optimizePilgrimageRoute(spots, 36.56, 136.65, null);
    expect(res.algorithmLabel).toContain('2-Opt');
    expect(res.stops).toHaveLength(14);
  });

  it('builds Google Maps multi-stop walking URL skipping permanently closed spots', () => {
    const s1 = makeSpot('s1', 36.575, 136.652);
    const s2 = makeSpot('s2', 36.5718, 136.6565);
    const s3 = makeSpot('s3', 36.5621, 136.6626, { status: 'closed_permanently' });
    const url = buildGoogleMapsMultiStopUrl(36.5781, 136.6482, [s1, s2, s3]);
    expect(url).toContain('travelmode=walking');
    expect(url).toContain('destination=36.5718%2C136.6565');
    expect(url).toContain('waypoints=36.575%2C136.652');
  });
});
