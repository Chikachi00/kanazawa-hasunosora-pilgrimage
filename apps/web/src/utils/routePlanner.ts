import type { Spot, WeekdayCode } from '../types';
import { haversineMeters } from './geo';

export interface PlannedRouteStop {
  order: number;
  spot: Spot;
  legDistanceMeters: number;
  estimatedWalkMinutes: number;
  isClosedOnDay: boolean;
  isPermanentlyClosed: boolean;
}

export interface PlannedRouteResult {
  stops: PlannedRouteStop[];
  totalDistanceMeters: number;
  totalWalkMinutes: number;
  algorithmLabel: string;
}

const ROAD_DETOUR_FACTOR = 1.32;
const WALK_METERS_PER_MIN = 75.0;

/**
 * Local open-TSP pilgrimage route optimizer (fixed start, no forced return):
 * - N <= 12: Exact Held-Karp dynamic programming O(N^2 * 2^N), < 1ms.
 * - N > 12: Nearest-Neighbor construction + 2-Opt crossing elimination O(N^2).
 * Permanently closed spots are appended at the bottom so active spots stay optimal.
 */
export function optimizePilgrimageRoute(
  spots: Spot[],
  startLat: number,
  startLng: number,
  weekdayCode: WeekdayCode | null
): PlannedRouteResult {
  if (spots.length === 0) {
    return {
      stops: [],
      totalDistanceMeters: 0,
      totalWalkMinutes: 0,
      algorithmLabel: 'Empty'
    };
  }

  const active = spots.filter((s) => s.status !== 'closed_permanently');
  const permClosed = spots.filter((s) => s.status === 'closed_permanently');

  let orderedActive: Spot[];
  let algoLabel: string;
  if (active.length <= 1) {
    orderedActive = active;
    algoLabel = '直达';
  } else if (active.length <= 12) {
    orderedActive = solveHeldKarp(active, startLat, startLng);
    algoLabel = '精确最优 (Held-Karp)';
  } else {
    orderedActive = solveNearestNeighbor2Opt(active, startLat, startLng);
    algoLabel = '2-Opt 局部最优';
  }

  const resultStops: PlannedRouteStop[] = [];
  let prevLat = startLat;
  let prevLng = startLng;
  let totalDist = 0;
  let totalWalkMin = 0;

  orderedActive.forEach((spot, idx) => {
    const legMeters = haversineMeters(prevLat, prevLng, spot.lat, spot.lng);
    const roadMeters = legMeters * ROAD_DETOUR_FACTOR;
    const walkMin = Math.max(1, Math.round(roadMeters / WALK_METERS_PER_MIN));
    totalDist += legMeters;
    totalWalkMin += walkMin;
    resultStops.push({
      order: idx + 1,
      spot,
      legDistanceMeters: legMeters,
      estimatedWalkMinutes: walkMin,
      isClosedOnDay: Boolean(weekdayCode && spot.closedDays?.includes(weekdayCode)),
      isPermanentlyClosed: false
    });
    prevLat = spot.lat;
    prevLng = spot.lng;
  });

  permClosed.forEach((spot, idx) => {
    const legMeters = haversineMeters(prevLat, prevLng, spot.lat, spot.lng);
    resultStops.push({
      order: orderedActive.length + idx + 1,
      spot,
      legDistanceMeters: legMeters,
      estimatedWalkMinutes: Math.max(
        1,
        Math.round((legMeters * ROAD_DETOUR_FACTOR) / WALK_METERS_PER_MIN)
      ),
      isClosedOnDay: false,
      isPermanentlyClosed: true
    });
  });

  return {
    stops: resultStops,
    totalDistanceMeters: totalDist,
    totalWalkMinutes: totalWalkMin,
    algorithmLabel: algoLabel
  };
}

function solveHeldKarp(spots: Spot[], startLat: number, startLng: number): Spot[] {
  const n = spots.length;
  const startDist = spots.map((s) => haversineMeters(startLat, startLng, s.lat, s.lng));
  const dist: number[][] = Array.from({ length: n }, (_, i) =>
    Array.from({ length: n }, (_, j) =>
      i === j ? 0 : haversineMeters(spots[i].lat, spots[i].lng, spots[j].lat, spots[j].lng)
    )
  );

  const states = 1 << n;
  const fullMask = states - 1;
  const dp: Float64Array[] = Array.from({ length: states }, () =>
    new Float64Array(n).fill(Number.POSITIVE_INFINITY)
  );
  const parent: Int8Array[] = Array.from({ length: states }, () =>
    new Int8Array(n).fill(-1)
  );

  for (let i = 0; i < n; i++) {
    dp[1 << i][i] = startDist[i];
  }

  for (let mask = 1; mask <= fullMask; mask++) {
    for (let last = 0; last < n; last++) {
      if ((mask & (1 << last)) === 0) continue;
      const curCost = dp[mask][last];
      if (!Number.isFinite(curCost)) continue;
      for (let next = 0; next < n; next++) {
        if ((mask & (1 << next)) !== 0) continue;
        const nextMask = mask | (1 << next);
        const cand = curCost + dist[last][next];
        if (cand < dp[nextMask][next]) {
          dp[nextMask][next] = cand;
          parent[nextMask][next] = last;
        }
      }
    }
  }

  let bestLast = 0;
  let bestCost = Number.POSITIVE_INFINITY;
  for (let i = 0; i < n; i++) {
    if (dp[fullMask][i] < bestCost) {
      bestCost = dp[fullMask][i];
      bestLast = i;
    }
  }

  const order = new Array<number>(n);
  let curMask = fullMask;
  let cur = bestLast;
  for (let idx = n - 1; idx >= 0; idx--) {
    order[idx] = cur;
    const prev = parent[curMask][cur];
    curMask = curMask ^ (1 << cur);
    cur = prev;
  }

  return order.map((idx) => spots[idx]);
}

function solveNearestNeighbor2Opt(spots: Spot[], startLat: number, startLng: number): Spot[] {
  const n = spots.length;
  const visited = new Array<boolean>(n).fill(false);
  const path = new Array<number>(n);
  let curLat = startLat;
  let curLng = startLng;

  for (let step = 0; step < n; step++) {
    let bestIdx = -1;
    let bestDist = Number.POSITIVE_INFINITY;
    for (let i = 0; i < n; i++) {
      if (visited[i]) continue;
      const d = haversineMeters(curLat, curLng, spots[i].lat, spots[i].lng);
      if (d < bestDist) {
        bestDist = d;
        bestIdx = i;
      }
    }
    visited[bestIdx] = true;
    path[step] = bestIdx;
    curLat = spots[bestIdx].lat;
    curLng = spots[bestIdx].lng;
  }

  const pathCost = (p: number[]) => {
    let sum = haversineMeters(startLat, startLng, spots[p[0]].lat, spots[p[0]].lng);
    for (let i = 0; i < p.length - 1; i++) {
      sum += haversineMeters(
        spots[p[i]].lat,
        spots[p[i]].lng,
        spots[p[i + 1]].lat,
        spots[p[i + 1]].lng
      );
    }
    return sum;
  };

  let improved = true;
  let iterations = 0;
  while (improved && iterations < 40) {
    improved = false;
    iterations++;
    const baseCost = pathCost(path);
    outer: for (let i = 0; i < n - 1; i++) {
      for (let j = i + 1; j < n; j++) {
        const cand = path.slice();
        let l = i;
        let r = j;
        while (l < r) {
          const tmp = cand[l];
          cand[l] = cand[r];
          cand[r] = tmp;
          l++;
          r--;
        }
        if (pathCost(cand) + 1.0 < baseCost) {
          for (let k = 0; k < n; k++) path[k] = cand[k];
          improved = true;
          break outer;
        }
      }
    }
  }

  return path.map((idx) => spots[idx]);
}

export function buildGoogleMapsMultiStopUrl(
  startLat: number,
  startLng: number,
  orderedSpots: Spot[]
): string | null {
  const active = orderedSpots.filter((s) => s.status !== 'closed_permanently').slice(0, 9);
  if (active.length === 0) return null;
  const origin = `${startLat},${startLng}`;
  const dest = `${active[active.length - 1].lat},${active[active.length - 1].lng}`;
  const waypoints =
    active.length > 1
      ? active
          .slice(0, -1)
          .map((s) => `${s.lat},${s.lng}`)
          .join('|')
      : null;

  const params = new URLSearchParams({
    api: '1',
    origin,
    destination: dest,
    travelmode: 'walking'
  });
  if (waypoints) params.set('waypoints', waypoints);
  return `https://www.google.com/maps/dir/?${params.toString()}`;
}

export function formatDistanceShort(meters: number): string {
  if (meters < 1000) return `${Math.round(meters)}m`;
  return `${(meters / 1000).toFixed(1)}km`;
}
