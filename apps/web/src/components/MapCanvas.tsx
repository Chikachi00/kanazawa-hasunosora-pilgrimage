import { useEffect, useRef, useImperativeHandle, forwardRef } from 'react';
import maplibregl from 'maplibre-gl';
import type { CategoryConfig, MapBounds, Spot, WeekdayCode } from '../types';
import { BASEMAPS, type BasemapId } from '../constants/basemaps';

export interface MapCanvasHandle {
  flyTo: (lat: number, lng: number, zoom?: number) => void;
  zoomIn: () => void;
  zoomOut: () => void;
  resetNorth: () => void;
  locateUser: () => void;
}

interface MapCanvasProps {
  spots: Spot[];
  categories: CategoryConfig[];
  selectedSpotId: string | null;
  hoveredSpotId: string | null;
  pickedPoint: { lat: number; lng: number } | null;
  checkedIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  basemapId: BasemapId;
  initialCenter: { lat: number; lng: number; zoom: number };
  onSelectSpot: (spot: Spot | null) => void;
  onMapBlankClick: (point: { lat: number; lng: number }) => void;
  onHoverSpot: (spotId: string | null) => void;
  onBoundsChange: (bounds: MapBounds) => void;
}

export const MapCanvas = forwardRef<MapCanvasHandle, MapCanvasProps>(function MapCanvas(
  {
    spots,
    categories,
    selectedSpotId,
    hoveredSpotId,
    pickedPoint,
    checkedIds,
    selectedWeekday,
    basemapId,
    initialCenter,
    onSelectSpot,
    onMapBlankClick,
    onHoverSpot,
    onBoundsChange
  },
  ref
) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const popupRef = useRef<maplibregl.Popup | null>(null);
  const userMarkerRef = useRef<maplibregl.Marker | null>(null);
  const pickedMarkerRef = useRef<maplibregl.Marker | null>(null);
  const spotsRef = useRef<Spot[]>(spots);
  const categoriesRef = useRef<CategoryConfig[]>(categories);
  const checkedRef = useRef<Set<string>>(checkedIds);
  const weekdayRef = useRef<WeekdayCode | null>(selectedWeekday);
  const selectedRef = useRef<string | null>(selectedSpotId);
  const hoveredRef = useRef<string | null>(hoveredSpotId);

  spotsRef.current = spots;
  categoriesRef.current = categories;
  checkedRef.current = checkedIds;
  weekdayRef.current = selectedWeekday;
  selectedRef.current = selectedSpotId;
  hoveredRef.current = hoveredSpotId;

  const buildGeoJson = () => {
    const colorMap = new Map(categoriesRef.current.map((c) => [c.id, c.color]));
    return {
      type: 'FeatureCollection' as const,
      features: spotsRef.current.map((spot) => {
        const isClosedToday = Boolean(
          weekdayRef.current && spot.closedDays?.includes(weekdayRef.current)
        );
        const isChecked = checkedRef.current.has(spot.id);
        const isSelected = selectedRef.current === spot.id;
        const isHovered = hoveredRef.current === spot.id;

        return {
          type: 'Feature' as const,
          geometry: {
            type: 'Point' as const,
            coordinates: [spot.lng, spot.lat]
          },
          properties: {
            id: spot.id,
            nameJa: spot.nameJa,
            nameZh: spot.nameZh,
            color: colorMap.get(spot.sourceTag) ?? '#E11D48',
            isChecked: isChecked ? 1 : 0,
            isClosedToday: isClosedToday ? 1 : 0,
            isSelected: isSelected ? 1 : 0,
            isHovered: isHovered ? 1 : 0
          }
        };
      })
    };
  };

  const syncSourceData = (map: maplibregl.Map) => {
    const src = map.getSource('spots') as maplibregl.GeoJSONSource | undefined;
    if (src) {
      src.setData(buildGeoJson());
    }
  };

  const ensureLayers = (map: maplibregl.Map) => {
    if (!map.getSource('spots')) {
      map.addSource('spots', {
        type: 'geojson',
        data: buildGeoJson(),
        cluster: true,
        clusterMaxZoom: 15,
        clusterRadius: 34
      });
    }

    // Clustered bubble layer (keeps dense areas like Omicho / Higashi Chaya super clean)
    if (!map.getLayer('spots-clusters')) {
      map.addLayer({
        id: 'spots-clusters',
        type: 'circle',
        source: 'spots',
        filter: ['has', 'point_count'],
        paint: {
          'circle-color': [
            'step',
            ['get', 'point_count'],
            '#E11D48',
            6,
            '#EA580C',
            15,
            '#7C3AED'
          ],
          'circle-radius': [
            'step',
            ['get', 'point_count'],
            13,
            6,
            16,
            15,
            19
          ],
          'circle-opacity': 0.92,
          'circle-stroke-width': 2.5,
          'circle-stroke-color': '#FFFFFF'
        }
      });
    }

    if (!map.getLayer('spots-cluster-count')) {
      map.addLayer({
        id: 'spots-cluster-count',
        type: 'symbol',
        source: 'spots',
        filter: ['has', 'point_count'],
        layout: {
          'text-field': ['get', 'point_count_abbreviated'],
          'text-size': 11,
          'text-font': ['Noto Sans Regular', 'Open Sans Bold', 'Arial Unicode MS Bold']
        },
        paint: {
          'text-color': '#FFFFFF'
        }
      });
    }

    if (!map.getLayer('spots-halo')) {
      map.addLayer({
        id: 'spots-halo',
        type: 'circle',
        source: 'spots',
        filter: ['!', ['has', 'point_count']],
        paint: {
          'circle-radius': [
            'case',
            ['==', ['get', 'isSelected'], 1],
            15,
            ['==', ['get', 'isHovered'], 1],
            12,
            0
          ],
          'circle-color': ['get', 'color'],
          'circle-opacity': 0.25
        }
      });
    }

    if (!map.getLayer('spots-circles')) {
      map.addLayer({
        id: 'spots-circles',
        type: 'circle',
        source: 'spots',
        filter: ['!', ['has', 'point_count']],
        paint: {
          'circle-radius': [
            'interpolate',
            ['linear'],
            ['zoom'],
            8,
            ['case', ['==', ['get', 'isSelected'], 1], 7.5, 4.5],
            13,
            ['case', ['==', ['get', 'isSelected'], 1], 9, ['==', ['get', 'isHovered'], 1], 7.5, 5.5],
            16,
            ['case', ['==', ['get', 'isSelected'], 1], 10, ['==', ['get', 'isHovered'], 1], 8.5, 6.5]
          ],
          'circle-color': [
            'case',
            ['==', ['get', 'isChecked'], 1],
            '#10B981',
            ['get', 'color']
          ],
          'circle-opacity': [
            'case',
            ['==', ['get', 'isClosedToday'], 1],
            0.42,
            0.95
          ],
          'circle-stroke-width': [
            'case',
            ['==', ['get', 'isSelected'], 1],
            3,
            1.8
          ],
          'circle-stroke-color': '#FFFFFF'
        }
      });
    }
  };

  const emitBounds = (map: maplibregl.Map) => {
    const b = map.getBounds();
    const center = map.getCenter();
    const zoom = map.getZoom();
    const params = new URLSearchParams(window.location.search);
    params.set('c', `${center.lng.toFixed(4)},${center.lat.toFixed(4)}`);
    params.set('z', zoom.toFixed(1));
    window.history.replaceState(null, '', `?${params.toString()}`);

    onBoundsChange({
      north: b.getNorth(),
      south: b.getSouth(),
      east: b.getEast(),
      west: b.getWest()
    });
  };

  useImperativeHandle(ref, () => ({
    flyTo(lat: number, lng: number, zoom = 16.2) {
      mapRef.current?.flyTo({
        center: [lng, lat],
        zoom,
        duration: 750,
        essential: true
      });
    },
    zoomIn() {
      mapRef.current?.zoomIn({ duration: 250 });
    },
    zoomOut() {
      mapRef.current?.zoomOut({ duration: 250 });
    },
    resetNorth() {
      mapRef.current?.easeTo({ bearing: 0, pitch: 0, duration: 300 });
    },
    locateUser() {
      if (!navigator.geolocation || !mapRef.current) return;
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const { latitude, longitude } = pos.coords;
          const map = mapRef.current;
          if (!map) return;

          if (!userMarkerRef.current) {
            const el = document.createElement('div');
            el.className =
              'w-4 h-4 rounded-full bg-blue-500 border-2 border-white shadow-md ring-4 ring-blue-500/25';
            userMarkerRef.current = new maplibregl.Marker({ element: el })
              .setLngLat([longitude, latitude])
              .addTo(map);
          } else {
            userMarkerRef.current.setLngLat([longitude, latitude]);
          }

          map.flyTo({ center: [longitude, latitude], zoom: 15.5, duration: 750 });
        },
        () => {
          // Silently ignore if user declines geolocation
        },
        { enableHighAccuracy: true, timeout: 8000 }
      );
    }
  }));

  useEffect(() => {
    if (!containerRef.current) return;
    const basemap = BASEMAPS.find((b) => b.id === basemapId) ?? BASEMAPS[0];

    const map = new maplibregl.Map({
      container: containerRef.current,
      style: basemap.style,
      center: [initialCenter.lng, initialCenter.lat],
      zoom: initialCenter.zoom,
      minZoom: 4.5,
      maxZoom: 18.8,
      attributionControl: { compact: true }
    });

    map.addControl(
      new maplibregl.ScaleControl({ maxWidth: 90, unit: 'metric' }),
      'bottom-right'
    );

    const popup = new maplibregl.Popup({
      closeButton: false,
      closeOnClick: false,
      offset: 12,
      className: 'spot-hover-popup'
    });
    popupRef.current = popup;
    mapRef.current = map;

    map.on('load', () => {
      ensureLayers(map);
      emitBounds(map);
    });

    map.on('style.load', () => {
      ensureLayers(map);
      syncSourceData(map);
    });

    map.on('moveend', () => emitBounds(map));

    map.on('mouseenter', 'spots-circles', (e) => {
      map.getCanvas().style.cursor = 'pointer';
      const feat = e.features?.[0];
      if (!feat || feat.geometry.type !== 'Point') return;
      const props = feat.properties as { id: string; nameJa: string; nameZh: string };
      onHoverSpot(props.id);
      const coords = feat.geometry.coordinates as [number, number];
      popup
        .setLngLat(coords)
        .setHTML(
          `<div style="font-size:12px;font-weight:600;color:#1e293b;line-height:1.3;">${props.nameZh || props.nameJa}</div>` +
            `<div style="font-size:10px;color:#64748b;margin-top:1px;">${props.nameJa}</div>`
        )
        .addTo(map);
    });

    map.on('mouseleave', 'spots-circles', () => {
      map.getCanvas().style.cursor = '';
      onHoverSpot(null);
      popup.remove();
    });

    map.on('mouseenter', 'spots-clusters', () => {
      map.getCanvas().style.cursor = 'pointer';
    });

    map.on('mouseleave', 'spots-clusters', () => {
      map.getCanvas().style.cursor = '';
    });

    map.on('click', 'spots-clusters', async (e) => {
      const feat = e.features?.[0];
      if (!feat || feat.geometry.type !== 'Point') return;
      const clusterId = (feat.properties as { cluster_id: number }).cluster_id;
      const src = map.getSource('spots') as maplibregl.GeoJSONSource | undefined;
      if (!src) return;
      try {
        const zoom = await src.getClusterExpansionZoom(clusterId);
        const coords = feat.geometry.coordinates as [number, number];
        map.easeTo({ center: coords, zoom: Math.min(zoom + 0.6, 17.2), duration: 480 });
      } catch {
        // ignore cluster expansion errors
      }
    });

    map.on('click', 'spots-circles', (e) => {
      const feat = e.features?.[0];
      if (!feat) return;
      const id = (feat.properties as { id: string }).id;
      const spot = spotsRef.current.find((s) => s.id === id) ?? null;
      if (spot) {
        onSelectSpot(spot);
      }
    });

    map.on('click', (e) => {
      const features = map.queryRenderedFeatures(e.point, {
        layers: ['spots-circles', 'spots-clusters']
      });
      if (features.length === 0) {
        onSelectSpot(null);
        onMapBlankClick({ lat: e.lngLat.lat, lng: e.lngLat.lng });
      }
    });

    return () => {
      popup.remove();
      pickedMarkerRef.current?.remove();
      map.remove();
      mapRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Switch basemap dynamically without losing camera position
  const prevBasemapRef = useRef<BasemapId>(basemapId);
  useEffect(() => {
    if (prevBasemapRef.current === basemapId) return;
    prevBasemapRef.current = basemapId;
    const map = mapRef.current;
    if (!map) return;
    const basemap = BASEMAPS.find((b) => b.id === basemapId);
    if (basemap) {
      map.setStyle(basemap.style);
    }
  }, [basemapId]);

  // Render or clear the arbitrary picked coordinate marker
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    if (!pickedPoint) {
      pickedMarkerRef.current?.remove();
      pickedMarkerRef.current = null;
      return;
    }

    if (!pickedMarkerRef.current) {
      const el = document.createElement('div');
      el.className =
        'w-4 h-4 rounded-full bg-sky-500 border-2 border-white shadow-lg ring-4 ring-sky-500/30';
      pickedMarkerRef.current = new maplibregl.Marker({ element: el })
        .setLngLat([pickedPoint.lng, pickedPoint.lat])
        .addTo(map);
    } else {
      pickedMarkerRef.current.setLngLat([pickedPoint.lng, pickedPoint.lat]);
    }
  }, [pickedPoint]);

  // Re-sync GeoJSON whenever filters, selection, hover, weekday, or check-ins change
  useEffect(() => {
    const map = mapRef.current;
    if (!map || !map.isStyleLoaded()) return;
    ensureLayers(map);
    syncSourceData(map);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [spots, categories, selectedSpotId, hoveredSpotId, checkedIds, selectedWeekday]);

  return <div ref={containerRef} className="w-full h-full" />;
});
