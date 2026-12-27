import { useEffect, useRef, useImperativeHandle, forwardRef } from 'react';
import maplibregl from 'maplibre-gl';
import type { CategoryConfig, MapBounds, Spot, WeekdayCode } from '../types';
import { BASEMAPS, type BasemapId } from '../constants/basemaps';
import { useI18n } from '../i18n/LocaleContext';
import { getSpotTitle } from '../i18n/translations';
import { buildGoogleMapsSpotUrl } from '../utils/googleMaps';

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
  coordPickMode?: boolean;
  draftCoord?: { lat: number; lng: number } | null;
  checkedIds: Set<string>;
  selectedWeekday: WeekdayCode | null;
  basemapId: BasemapId;
  initialCenter: { lat: number; lng: number; zoom: number };
  onSelectSpot: (spot: Spot | null) => void;
  onMapBlankClick: (point: { lat: number; lng: number }) => void;
  onPickCoord?: (point: { lat: number; lng: number }) => void;
  onHoverSpot: (spotId: string | null) => void;
  onPreviewSpotImage: (spot: Spot) => void;
  onBoundsChange: (bounds: MapBounds) => void;
  onBearingChange?: (bearing: number) => void;
  onUserLocationChange?: (loc: { lat: number; lng: number }) => void;
}

export const MapCanvas = forwardRef<MapCanvasHandle, MapCanvasProps>(function MapCanvas(
  {
    spots,
    categories,
    selectedSpotId,
    hoveredSpotId,
    pickedPoint,
    coordPickMode = false,
    draftCoord = null,
    checkedIds,
    selectedWeekday,
    basemapId,
    initialCenter,
    onSelectSpot,
    onMapBlankClick,
    onPickCoord,
    onHoverSpot,
    onPreviewSpotImage,
    onBoundsChange,
    onBearingChange,
    onUserLocationChange
  },
  ref
) {
  const { locale, t } = useI18n();
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const popupRef = useRef<maplibregl.Popup | null>(null);
  const selectedPopupRef = useRef<maplibregl.Popup | null>(null);
  const userMarkerRef = useRef<maplibregl.Marker | null>(null);
  const pickedMarkerRef = useRef<maplibregl.Marker | null>(null);
  const draftCoordMarkerRef = useRef<maplibregl.Marker | null>(null);
  const coordPickModeRef = useRef<boolean>(coordPickMode);
  const onPickCoordRef = useRef(onPickCoord);
  const spotsRef = useRef<Spot[]>(spots);
  const categoriesRef = useRef<CategoryConfig[]>(categories);
  const checkedRef = useRef<Set<string>>(checkedIds);
  const weekdayRef = useRef<WeekdayCode | null>(selectedWeekday);
  const selectedRef = useRef<string | null>(selectedSpotId);
  const hoveredRef = useRef<string | null>(hoveredSpotId);

  coordPickModeRef.current = coordPickMode;
  onPickCoordRef.current = onPickCoord;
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
    // Flatten any 3D building extrusion layers so the map stays 100% crisp 2D like Anitabi
    const styleLayers = map.getStyle()?.layers ?? [];
    for (const layer of styleLayers) {
      if (layer.type === 'fill-extrusion') {
        try {
          map.setLayoutProperty(layer.id, 'visibility', 'none');
        } catch {
          // ignore if style is mid-transition
        }
      }
    }

    if (!map.getSource('spots')) {
      map.addSource('spots', {
        type: 'geojson',
        data: buildGeoJson()
      });
    }

    if (!map.getLayer('spots-halo')) {
      map.addLayer({
        id: 'spots-halo',
        type: 'circle',
        source: 'spots',
        paint: {
          'circle-radius': [
            'case',
            ['==', ['get', 'isSelected'], 1],
            12,
            ['==', ['get', 'isHovered'], 1],
            9.5,
            0
          ],
          'circle-color': ['get', 'color'],
          'circle-opacity': 0.24
        }
      });
    }

    if (!map.getLayer('spots-circles')) {
      map.addLayer({
        id: 'spots-circles',
        type: 'circle',
        source: 'spots',
        paint: {
          // Delicate Anitabi-style pins (clean even in dense Kanazawa streets without clustering)
          'circle-radius': [
            'interpolate',
            ['linear'],
            ['zoom'],
            8,
            ['case', ['==', ['get', 'isSelected'], 1], 6, 3.2],
            13,
            ['case', ['==', ['get', 'isSelected'], 1], 7, ['==', ['get', 'isHovered'], 1], 5.8, 4.0],
            16,
            ['case', ['==', ['get', 'isSelected'], 1], 8, ['==', ['get', 'isHovered'], 1], 6.8, 5.0]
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
            0.38,
            0.94
          ],
          'circle-stroke-width': [
            'case',
            ['==', ['get', 'isSelected'], 1],
            2.2,
            1.2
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

          onUserLocationChange?.({ lat: latitude, lng: longitude });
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

    const isMobileViewport = window.innerWidth < 640;
    const rawDpr = window.devicePixelRatio || 1;
    const map = new maplibregl.Map({
      container: containerRef.current,
      style: basemap.style,
      center: [initialCenter.lng, initialCenter.lat],
      zoom: initialCenter.zoom,
      minZoom: 4.5,
      maxZoom: 18.8,
      maxPitch: 0,
      pitchWithRotate: false,
      pixelRatio: isMobileViewport ? Math.min(rawDpr, 1.75) : Math.min(rawDpr, 2),
      fadeDuration: isMobileViewport ? 120 : 240,
      maxTileCacheSize: isMobileViewport ? 48 : 96,
      attributionControl: { compact: true }
    });

    map.addControl(
      new maplibregl.ScaleControl({ maxWidth: 90, unit: 'metric' }),
      'bottom-left'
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

    let bearingRaf = 0;
    let lastEmittedBearing = 0;
    map.on('moveend', () => {
      emitBounds(map);
      const b = map.getBearing();
      lastEmittedBearing = b;
      onBearingChange?.(b);
    });
    map.on('rotate', () => {
      if (bearingRaf) return;
      bearingRaf = requestAnimationFrame(() => {
        bearingRaf = 0;
        const b = map.getBearing();
        if (Math.abs(b - lastEmittedBearing) >= 1.5 || Math.abs(b) < 1) {
          lastEmittedBearing = b;
          onBearingChange?.(b);
        }
      });
    });

    map.on('mouseenter', 'spots-circles', (e) => {
      if (coordPickModeRef.current) return;
      map.getCanvas().style.cursor = 'pointer';
      const feat = e.features?.[0];
      if (!feat || feat.geometry.type !== 'Point') return;
      const props = feat.properties as { id: string; nameJa: string; nameZh: string };
      onHoverSpot(props.id);
      const coords = feat.geometry.coordinates as [number, number];
      const hoverWrap = document.createElement('div');
      const titleEl = document.createElement('div');
      titleEl.style.cssText = 'font-size:12px;font-weight:600;color:#1e293b;line-height:1.3;';
      titleEl.textContent = props.nameZh || props.nameJa || '';
      const subEl = document.createElement('div');
      subEl.style.cssText = 'font-size:10px;color:#64748b;margin-top:1px;';
      subEl.textContent = props.nameJa || '';
      hoverWrap.appendChild(titleEl);
      hoverWrap.appendChild(subEl);
      popup.setLngLat(coords).setDOMContent(hoverWrap).addTo(map);
    });

    map.on('mouseleave', 'spots-circles', () => {
      map.getCanvas().style.cursor = coordPickModeRef.current ? 'crosshair' : '';
      onHoverSpot(null);
      popup.remove();
    });

    map.on('click', 'spots-circles', (e) => {
      if (coordPickModeRef.current) return;
      const feat = e.features?.[0];
      if (!feat) return;
      const id = (feat.properties as { id: string }).id;
      const spot = spotsRef.current.find((s) => s.id === id) ?? null;
      if (spot) {
        onSelectSpot(spot);
      }
    });

    map.on('click', (e) => {
      if (coordPickModeRef.current) {
        onPickCoordRef.current?.({
          lat: Number(e.lngLat.lat.toFixed(6)),
          lng: Number(e.lngLat.lng.toFixed(6))
        });
        return;
      }
      const features = map.queryRenderedFeatures(e.point, {
        layers: ['spots-circles']
      });
      if (features.length === 0) {
        onSelectSpot(null);
        onMapBlankClick({ lat: e.lngLat.lat, lng: e.lngLat.lng });
      }
    });

    return () => {
      if (bearingRaf) cancelAnimationFrame(bearingRaf);
      popup.remove();
      selectedPopupRef.current?.remove();
      pickedMarkerRef.current?.remove();
      draftCoordMarkerRef.current?.remove();
      userMarkerRef.current?.remove();
      userMarkerRef.current = null;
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

  // Anchored 16:9 Thumbnail Popup right above the selected pin (Anitabi signature card)
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    if (!selectedSpotId) {
      selectedPopupRef.current?.remove();
      selectedPopupRef.current = null;
      return;
    }

    const spot = spots.find((s) => s.id === selectedSpotId);
    if (!spot) {
      selectedPopupRef.current?.remove();
      selectedPopupRef.current = null;
      return;
    }

    const cat = categories.find((c) => c.id === spot.sourceTag);
    const catLabel = cat ? t.categories[cat.id].label : '';
    const isLightBadge = spot.sourceTag === 'activity' || spot.sourceTag === 'other';
    const badgeTextColor = isLightBadge ? '#291C07' : '#ffffff';
    const displayTitle = getSpotTitle(spot, locale);
    const shortDesc = spot.description.length > 36 ? `${spot.description.slice(0, 36)}…` : spot.description;
    const gmapsUrl = buildGoogleMapsSpotUrl(spot);

    const focusPos = spot.imageFocus || '50% 50%';
    const isSafeUrl = (url?: string): boolean => {
      if (!url) return false;
      const trimmed = url.trim();
      return (
        trimmed.startsWith('https://') ||
        trimmed.startsWith('http://') ||
        trimmed.startsWith('/') ||
        trimmed.startsWith('./')
      );
    };

    const card = document.createElement('div');
    card.style.cssText = 'width:248px;overflow:hidden;border-radius:10px;background:#fff;font-family:inherit;';

    const mediaWrap = document.createElement('div');
    mediaWrap.style.position = 'relative';

    if (spot.image && isSafeUrl(spot.image)) {
      const img = document.createElement('img');
      img.setAttribute('data-preview-spot', '1');
      img.src = spot.image;
      img.alt = '';
      img.referrerPolicy = 'no-referrer';
      img.style.cssText = 'width:100%;height:132px;object-fit:cover;display:block;cursor:zoom-in;';
      img.style.objectPosition = focusPos;
      img.style.background = cat?.placeholderColor ?? '#8C706B';
      img.onerror = () => {
        img.style.display = 'none';
      };
      img.addEventListener('click', (ev) => {
        ev.stopPropagation();
        onPreviewSpotImage(spot);
      });
      mediaWrap.appendChild(img);
    } else {
      const placeholder = document.createElement('div');
      placeholder.style.cssText =
        'width:100%;height:84px;display:flex;align-items:center;justify-content:center;color:#fff;font-size:12px;font-weight:600;letter-spacing:0.5px;';
      placeholder.style.background = cat?.placeholderColor ?? '#8C706B';
      placeholder.textContent = catLabel || 'Hasunosora';
      mediaWrap.appendChild(placeholder);
    }

    const catBadge = document.createElement('span');
    catBadge.style.cssText =
      'pointer-events:none;position:absolute;top:6px;left:6px;font-size:10px;font-weight:700;padding:2px 7px;border-radius:999px;';
    catBadge.style.background = cat?.color ?? '#E11D48';
    catBadge.style.color = badgeTextColor;
    catBadge.textContent = catLabel;
    mediaWrap.appendChild(catBadge);

    if (spot.gallery && spot.gallery.length > 1) {
      const countBadge = document.createElement('span');
      countBadge.style.cssText =
        'pointer-events:none;position:absolute;bottom:6px;right:6px;background:rgba(15,23,42,0.68);color:#fff;font-size:9px;font-weight:600;padding:1px 6px;border-radius:6px;';
      countBadge.textContent = `1/${spot.gallery.length}`;
      mediaWrap.appendChild(countBadge);
    }

    const body = document.createElement('div');
    body.style.padding = '8px 10px';

    const headerRow = document.createElement('div');
    headerRow.style.cssText = 'display:flex;align-items:center;justify-content:space-between;gap:6px;';

    const titleEl = document.createElement('div');
    titleEl.style.cssText =
      'font-size:13px;font-weight:700;color:#0f172a;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;';
    titleEl.textContent = displayTitle;

    const mapLink = document.createElement('a');
    mapLink.href = gmapsUrl;
    mapLink.target = '_blank';
    mapLink.rel = 'noopener noreferrer';
    mapLink.style.cssText =
      'flex-shrink:0;color:#e11d48;font-size:11px;font-weight:600;text-decoration:none;';
    mapLink.textContent = 'Map↗';

    headerRow.appendChild(titleEl);
    headerRow.appendChild(mapLink);

    const descEl = document.createElement('div');
    descEl.style.cssText = 'font-size:11px;color:#64748b;margin-top:2px;line-height:1.35;';
    descEl.textContent = shortDesc;

    body.appendChild(headerRow);
    body.appendChild(descEl);
    card.appendChild(mediaWrap);
    card.appendChild(body);

    if (!selectedPopupRef.current) {
      selectedPopupRef.current = new maplibregl.Popup({
        closeButton: false,
        closeOnClick: false,
        offset: 14,
        maxWidth: '264px',
        className: 'spot-selected-popup'
      });
    }

    selectedPopupRef.current.setLngLat([spot.lng, spot.lat]).setDOMContent(card).addTo(map);
  }, [selectedSpotId, spots, categories, onPreviewSpotImage, locale, t]);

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

  // Crosshair cursor during coordinate calibration pick mode
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    map.getCanvas().style.cursor = coordPickMode ? 'crosshair' : '';
  }, [coordPickMode]);

  // Render live draft coordinate marker while admin is fine-tuning a spot's position
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    if (!draftCoord) {
      draftCoordMarkerRef.current?.remove();
      draftCoordMarkerRef.current = null;
      return;
    }

    if (!draftCoordMarkerRef.current) {
      const el = document.createElement('div');
      el.className =
        'w-5 h-5 rounded-full bg-emerald-500 border-2 border-white shadow-xl ring-4 ring-emerald-500/35';
      draftCoordMarkerRef.current = new maplibregl.Marker({ element: el })
        .setLngLat([draftCoord.lng, draftCoord.lat])
        .addTo(map);
    } else {
      draftCoordMarkerRef.current.setLngLat([draftCoord.lng, draftCoord.lat]);
    }
  }, [draftCoord]);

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
