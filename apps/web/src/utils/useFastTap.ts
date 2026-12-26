import { useRef } from 'react';
import type React from 'react';

/**
 * Reliable first-tap handler for mobile web controls sitting near animated drawers
 * or momentum-scrolling containers.
 *
 * Mobile Chrome frequently suppresses the synthesized `click` event on the first tap
 * right after a touch drag, compositor `transform` transition, or momentum scroll,
 * while still delivering `pointerdown` + `pointerup`. This hook triggers immediately
 * on touch `pointerup` when pointer travel is below `thresholdPx`, and deduplicates
 * the subsequent native `click` (keeping mouse & keyboard accessibility intact).
 */
export function useFastTap<K extends string = string>(thresholdPx = 14) {
  const stateRef = useRef<{ key: K | null; x: number; y: number; firedAt: number }>({
    key: null,
    x: 0,
    y: 0,
    firedAt: 0
  });

  return (key: K, handler: () => void) => ({
    onPointerDown: (e: React.PointerEvent) => {
      if (e.pointerType === 'mouse' && e.button !== 0) return;
      stateRef.current.key = key;
      stateRef.current.x = e.clientX;
      stateRef.current.y = e.clientY;
    },
    onPointerCancel: () => {
      stateRef.current.key = null;
    },
    onPointerUp: (e: React.PointerEvent) => {
      if (e.pointerType === 'mouse') return;
      if (stateRef.current.key !== key) return;
      const dist = Math.hypot(e.clientX - stateRef.current.x, e.clientY - stateRef.current.y);
      stateRef.current.key = null;
      if (dist < thresholdPx) {
        stateRef.current.firedAt = performance.now();
        handler();
      }
    },
    onClick: () => {
      if (performance.now() - stateRef.current.firedAt < 400) return;
      handler();
    }
  });
}
