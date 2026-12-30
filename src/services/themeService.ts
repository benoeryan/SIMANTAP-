/**
 * Theme & Branding Service for SIMANTAP IJEF CORP
 * Handles real-time synchronization of brand colors, logos, and hero banner assets via Firebase Firestore & Storage.
 */

import { doc, getDoc, setDoc, onSnapshot, serverTimestamp } from 'firebase/firestore';
import { ref, uploadBytes, getDownloadURL } from 'firebase/storage';
import { db, storage } from '../lib/firebase';

export interface AppThemeConfig {
  primaryColor: string;     // Default: #DC2626 (IJEF Red)
  secondaryColor: string;   // Default: #0F172A (Deep Slate Black)
  surfaceColor: string;     // Default: #FFFFFF
  logoLightUrl: string;
  logoDarkUrl: string;
  heroBannerUrl: string;
  loginBgUrl: string;
  announcementBannerUrl: string;
  cardPlaceholderJobUrl: string;
  updatedAt?: any;
}

export const DEFAULT_APP_THEME: AppThemeConfig = {
  primaryColor: '#DC2626',
  secondaryColor: '#0F172A',
  surfaceColor: '#FFFFFF',
  logoLightUrl: '',
  logoDarkUrl: '',
  heroBannerUrl: 'https://images.unsplash.com/photo-1542051841857-5f90071e7989?q=80&w=1200&auto=format&fit=crop',
  loginBgUrl: 'https://images.unsplash.com/photo-1503899036084-c55cdd92da26?q=80&w=1600&auto=format&fit=crop',
  announcementBannerUrl: '',
  cardPlaceholderJobUrl: 'https://images.unsplash.com/photo-1542051841857-5f90071e7989?q=80&w=800&auto=format&fit=crop'
};

const THEME_CACHE_KEY = 'simantap_app_theme_config_cache';

/**
 * Reads cached theme from localStorage to prevent FOUC (Flash of Unstyled Content) and offline support.
 */
export function getCachedTheme(): AppThemeConfig {
  try {
    const raw = localStorage.getItem(THEME_CACHE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      return { ...DEFAULT_APP_THEME, ...parsed };
    }
  } catch (err) {
    console.warn('[ThemeService] Failed to read theme cache:', err);
  }
  return DEFAULT_APP_THEME;
}

/**
 * Saves theme to localStorage cache.
 */
export function setCachedTheme(config: AppThemeConfig): void {
  try {
    localStorage.setItem(THEME_CACHE_KEY, JSON.stringify(config));
  } catch (err) {
    console.warn('[ThemeService] Failed to save theme cache:', err);
  }
}

/**
 * Fetches theme config once from Firestore (settings/app_theme_config).
 */
export async function fetchAppTheme(): Promise<AppThemeConfig> {
  try {
    const docRef = doc(db, 'settings', 'app_theme_config');
    const snap = await getDoc(docRef);
    if (snap.exists()) {
      const data = snap.data() as AppThemeConfig;
      const merged = { ...DEFAULT_APP_THEME, ...data };
      setCachedTheme(merged);
      return merged;
    } else {
      // Initialize default if not exists
      await setDoc(docRef, { ...DEFAULT_APP_THEME, updatedAt: serverTimestamp() }, { merge: true });
      return DEFAULT_APP_THEME;
    }
  } catch (err) {
    console.warn('[ThemeService] fetchAppTheme error, fallback to cache:', err);
    return getCachedTheme();
  }
}

/**
 * Subscribes to real-time theme changes in Firestore using onSnapshot.
 */
export function subscribeAppTheme(onChange: (theme: AppThemeConfig) => void): () => void {
  const docRef = doc(db, 'settings', 'app_theme_config');
  const unsubscribe = onSnapshot(
    docRef,
    (snap) => {
      if (snap.exists()) {
        const data = snap.data() as AppThemeConfig;
        const merged = { ...DEFAULT_APP_THEME, ...data };
        setCachedTheme(merged);
        onChange(merged);
      }
    },
    (error) => {
      console.warn('[ThemeService] Real-time theme subscription error:', error);
    }
  );
  return unsubscribe;
}

/**
 * Saves partial or full theme config updates to Firestore.
 */
export async function saveAppTheme(partial: Partial<AppThemeConfig>): Promise<{ success: boolean; error?: string }> {
  try {
    const docRef = doc(db, 'settings', 'app_theme_config');
    const payload = {
      ...partial,
      updatedAt: serverTimestamp()
    };
    await setDoc(docRef, payload, { merge: true });

    const updated = { ...getCachedTheme(), ...partial };
    setCachedTheme(updated);
    return { success: true };
  } catch (err: any) {
    console.error('[ThemeService] saveAppTheme error:', err);
    return { success: false, error: err?.message || 'Gagal menyimpan tema' };
  }
}

/**
 * Uploads branding asset file to Firebase Storage and returns public download URL.
 */
export async function uploadThemeAsset(assetKey: string, file: File): Promise<{ success: boolean; url?: string; error?: string }> {
  try {
    if (file.size > 2 * 1024 * 1024) {
      return { success: false, error: 'Ukuran file maksimal 2MB.' };
    }
    const ext = file.name.split('.').pop() || 'jpg';
    const timestamp = Date.now();
    const storagePath = `branding/${assetKey}_${timestamp}.${ext}`;
    const storageRef = ref(storage, storagePath);

    const snapshot = await uploadBytes(storageRef, file);
    const downloadUrl = await getDownloadURL(snapshot.ref);

    // Automatically update theme config in Firestore
    await saveAppTheme({ [assetKey]: downloadUrl });

    return { success: true, url: downloadUrl };
  } catch (err: any) {
    console.error('[ThemeService] uploadThemeAsset error:', err);
    return { success: false, error: err?.message || 'Gagal mengunggah asset branding' };
  }
}
