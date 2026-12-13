import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import {
  detectSystemLocale,
  resolveLocale,
  TRANSLATIONS,
  type Locale,
  type LocalePref,
  type TranslationBundle
} from './translations';

const LOCALE_STORAGE_KEY = 'hasunosora_locale_pref_v1';

interface LocaleContextValue {
  pref: LocalePref;
  locale: Locale;
  systemLocale: Locale;
  t: TranslationBundle;
  switching: boolean;
  setPref: (next: LocalePref) => void;
}

const LocaleContext = createContext<LocaleContextValue | null>(null);

export function LocaleProvider({ children }: { children: ReactNode }) {
  const [systemLocale] = useState<Locale>(() => detectSystemLocale());
  const [pref, setPrefState] = useState<LocalePref>(() => {
    try {
      const saved = localStorage.getItem(LOCALE_STORAGE_KEY);
      if (saved === 'auto' || saved === 'zh' || saved === 'ja' || saved === 'en' || saved === 'ko') {
        return saved;
      }
    } catch {
      // ignore storage errors
    }
    return 'auto';
  });
  const [switching, setSwitching] = useState(false);

  const locale = resolveLocale(pref);
  const t = TRANSLATIONS[locale];

  useEffect(() => {
    document.documentElement.lang = t.htmlLang;
    document.title = t.pageTitle;
  }, [t.htmlLang, t.pageTitle]);

  const setPref = (next: LocalePref) => {
    if (next === pref) return;
    setSwitching(true);
    setPrefState(next);
    try {
      localStorage.setItem(LOCALE_STORAGE_KEY, next);
    } catch {
      // ignore
    }
    window.setTimeout(() => setSwitching(false), 180);
  };

  const value = useMemo(
    () => ({ pref, locale, systemLocale, t, switching, setPref }),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [pref, locale, systemLocale, t, switching]
  );

  return <LocaleContext.Provider value={value}>{children}</LocaleContext.Provider>;
}

export function useI18n() {
  const ctx = useContext(LocaleContext);
  if (!ctx) throw new Error('useI18n must be used within LocaleProvider');
  return ctx;
}
