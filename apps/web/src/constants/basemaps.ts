import type { StyleSpecification } from 'maplibre-gl';

export type BasemapId = 'pastel' | 'gsi' | 'satellite';

export interface BasemapOption {
  id: BasemapId;
  label: string;
  shortLabel: string;
  style: string | StyleSpecification;
}

export const BASEMAPS: BasemapOption[] = [
  {
    id: 'pastel',
    label: '粉彩街道（推荐）',
    shortLabel: '街道',
    // Clean pastel vector style very close to Anitabi's crisp aesthetic
    style: 'https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json'
  },
  {
    id: 'gsi',
    label: '日本国土地理院',
    shortLabel: '日本详图',
    style: {
      version: 8,
      sources: {
        gsi: {
          type: 'raster',
          tiles: ['https://cyberjapandata.gsi.go.jp/xyz/std/{z}/{x}/{y}.png'],
          tileSize: 256,
          attribution: '© 国土地理院'
        }
      },
      layers: [
        {
          id: 'gsi-layer',
          type: 'raster',
          source: 'gsi',
          minzoom: 2,
          maxzoom: 18
        }
      ]
    }
  },
  {
    id: 'satellite',
    label: '高清卫星图',
    shortLabel: '卫星',
    style: {
      version: 8,
      sources: {
        esri: {
          type: 'raster',
          tiles: [
            'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}'
          ],
          tileSize: 256,
          attribution: '© Esri World Imagery'
        }
      },
      layers: [
        {
          id: 'esri-layer',
          type: 'raster',
          source: 'esri',
          minzoom: 2,
          maxzoom: 19
        }
      ]
    }
  }
];

export const PLACE_TYPE_META: Record<string, { label: string; emoji: string }> = {
  station: { label: '车站/机场', emoji: '🚄' },
  dessert: { label: '甜品', emoji: '🍨' },
  drink: { label: '饮料', emoji: '🧃' },
  meal: { label: '正餐', emoji: '🍽️' },
  cafe: { label: '咖啡厅', emoji: '☕' },
  snack: { label: '小吃', emoji: '🍢' },
  shop: { label: '商店', emoji: '🛍️' },
  experience: { label: '体验', emoji: '🎨' },
  game: { label: '游戏/游乐', emoji: '🎮' },
  spot: { label: '景点', emoji: '📍' },
  passby: { label: '路过/机位', emoji: '👣' }
};

export const WEEKDAYS: { code: 'Mon' | 'Tue' | 'Wed' | 'Thu' | 'Fri' | 'Sat' | 'Sun'; label: string }[] = [
  { code: 'Mon', label: '周一' },
  { code: 'Tue', label: '周二' },
  { code: 'Wed', label: '周三' },
  { code: 'Thu', label: '周四' },
  { code: 'Fri', label: '周五' },
  { code: 'Sat', label: '周六' },
  { code: 'Sun', label: '周日' }
];
