/**
 * ThemeProvider & Hook for SIMANTAP IJEF CORP
 * Automatically injects CSS variables and meta theme-color across Web, Tablet, and Android WebView.
 */

import React, { createContext, useContext, useEffect, useState } from 'react';
import { AppThemeConfig, DEFAULT_APP_THEME, getCachedTheme, subscribeAppTheme, saveAppTheme, uploadThemeAsset } from '../services/themeService';

interface ThemeContextType {
  theme: AppThemeConfig;
  updateTheme: (partial: Partial<AppThemeConfig>) => Promise<{ success: boolean; error?: string }>;
  uploadAsset: (assetKey: string, file: File) => Promise<{ success: boolean; url?: string; error?: string }>;
}

const ThemeContext = createContext<ThemeContextType | undefined>(undefined);

export const ThemeProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [theme, setTheme] = useState<AppThemeConfig>(() => getCachedTheme());

  useEffect(() => {
    // Apply CSS variables to :root
    applyThemeToDom(theme);

    // Subscribe to real-time Firestore theme updates
    const unsubscribe = subscribeAppTheme((newTheme) => {
      setTheme(newTheme);
      applyThemeToDom(newTheme);
    });

    return () => {
      if (unsubscribe) unsubscribe();
    };
  }, []);

  const applyThemeToDom = (config: AppThemeConfig) => {
    const root = document.documentElement;
    root.style.setProperty('--color-primary', config.primaryColor);
    root.style.setProperty('--color-secondary', config.secondaryColor);
    root.style.setProperty('--color-surface', config.surfaceColor);

    // Update meta theme-color for mobile status bar / browser address bar
    let metaThemeColor = document.querySelector('meta[name="theme-color"]');
    if (!metaThemeColor) {
      metaThemeColor = document.createElement('meta');
      metaThemeColor.setAttribute('name', 'theme-color');
      document.head.appendChild(metaThemeColor);
    }
    metaThemeColor.setAttribute('content', config.secondaryColor || '#0F172A');
  };

  const updateTheme = async (partial: Partial<AppThemeConfig>) => {
    const res = await saveAppTheme(partial);
    if (res.success) {
      setTheme((prev) => {
        const next = { ...prev, ...partial };
        applyThemeToDom(next);
        return next;
      });
    }
    return res;
  };

  const uploadAsset = async (assetKey: string, file: File) => {
    const res = await uploadThemeAsset(assetKey, file);
    if (res.success && res.url) {
      setTheme((prev) => {
        const next = { ...prev, [assetKey]: res.url };
        applyThemeToDom(next);
        return next;
      });
    }
    return res;
  };

  return (
    <ThemeContext.Provider value={{ theme, updateTheme, uploadAsset }}>
      {children}
    </ThemeContext.Provider>
  );
};

export const useAppTheme = () => {
  const context = useContext(ThemeContext);
  if (!context) {
    throw new Error('useAppTheme must be used within a ThemeProvider');
  }
  return context;
};
