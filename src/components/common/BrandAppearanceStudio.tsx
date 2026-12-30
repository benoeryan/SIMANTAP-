/**
 * Brand & Appearance Studio (CMS for SuperAdmin)
 * Allows customizing primary colors, branding logos, hero banners, and live multi-device preview.
 */

import React, { useState } from 'react';
import { useAppTheme } from '../../context/ThemeProvider';
import { useApp } from '../../context/AppContext';
import {
  Palette,
  Image as ImageIcon,
  Smartphone,
  Tablet,
  Monitor,
  RotateCcw,
  Save,
  Upload,
  CheckCircle2,
  AlertCircle,
  Sparkles,
  Layers,
  Globe
} from 'lucide-react';

export const BrandAppearanceStudio: React.FC = () => {
  const { theme, updateTheme, uploadAsset } = useAppTheme();
  const { lang } = useApp();
  const isJa = lang === 'ja';

  // Form state
  const [primary, setPrimary] = useState(theme.primaryColor || '#DC2626');
  const [secondary, setSecondary] = useState(theme.secondaryColor || '#0F172A');
  const [surface, setSurface] = useState(theme.surfaceColor || '#FFFFFF');

  // Asset URLs state
  const [heroBanner, setHeroBanner] = useState(theme.heroBannerUrl || '');
  const [loginBg, setLoginBg] = useState(theme.loginBgUrl || '');
  const [logoLight, setLogoLight] = useState(theme.logoLightUrl || '');
  const [placeholderJob, setPlaceholderJob] = useState(theme.cardPlaceholderJobUrl || '');

  // Preview device mode
  const [previewDevice, setPreviewDevice] = useState<'mobile' | 'tablet' | 'desktop'>('mobile');

  // Upload progress / status
  const [uploadingKey, setUploadingKey] = useState<string | null>(null);
  const [toastMsg, setToastMsg] = useState<{ text: string; type: 'success' | 'error' } | null>(null);

  const showToast = (text: string, type: 'success' | 'error' = 'success') => {
    setToastMsg({ text, type });
    setTimeout(() => setToastMsg(null), 4000);
  };

  const handleResetDefault = () => {
    setPrimary('#DC2626');
    setSecondary('#0F172A');
    setSurface('#FFFFFF');
    setHeroBanner('https://images.unsplash.com/photo-1542051841857-5f90071e7989?q=80&w=1200&auto=format&fit=crop');
    setLoginBg('https://images.unsplash.com/photo-1503899036084-c55cdd92da26?q=80&w=1600&auto=format&fit=crop');
    setPlaceholderJob('https://images.unsplash.com/photo-1542051841857-5f90071e7989?q=80&w=800&auto=format&fit=crop');
    showToast('Form direset ke setelan default IJEF CORP.');
  };

  const handleSaveAll = async () => {
    const res = await updateTheme({
      primaryColor: primary,
      secondaryColor: secondary,
      surfaceColor: surface,
      heroBannerUrl: heroBanner,
      loginBgUrl: loginBg,
      logoLightUrl: logoLight,
      cardPlaceholderJobUrl: placeholderJob
    });

    if (res.success) {
      showToast('Perubahan Brand & Appearance Studio berhasil dipublish real-time!');
    } else {
      showToast(res.error || 'Gagal menyimpan perubahan tema.', 'error');
    }
  };

  const handleFileUpload = async (assetKey: string, e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    if (file.size > 2 * 1024 * 1024) {
      showToast('Ukuran file maksimal 2MB.', 'error');
      return;
    }

    setUploadingKey(assetKey);
    const res = await uploadAsset(assetKey, file);
    setUploadingKey(null);

    if (res.success && res.url) {
      showToast('Asset berhasil diunggah ke Firebase Storage & disinkronkan!');
      if (assetKey === 'heroBannerUrl') setHeroBanner(res.url);
      if (assetKey === 'loginBgUrl') setLoginBg(res.url);
      if (assetKey === 'logoLightUrl') setLogoLight(res.url);
      if (assetKey === 'cardPlaceholderJobUrl') setPlaceholderJob(res.url);
    } else {
      showToast(res.error || 'Gagal mengunggah file.', 'error');
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-6 space-y-6 font-sans">
      {/* Toast Notification */}
      {toastMsg && (
        <div className="fixed top-4 right-4 z-50 bg-slate-900 border border-emerald-500 text-white px-5 py-3 rounded-2xl shadow-2xl flex items-center space-x-3 animate-bounce">
          {toastMsg.type === 'success' ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <AlertCircle className="w-5 h-5 text-rose-400" />}
          <span className="text-xs font-bold">{toastMsg.text}</span>
        </div>
      )}

      {/* Header Banner */}
      <div className="bg-gradient-to-r from-slate-900 via-slate-800 to-zinc-900 text-white rounded-3xl p-6 sm:p-8 shadow-xl border border-slate-700 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="inline-flex items-center space-x-2 bg-red-600/30 text-red-300 border border-red-500/40 px-3 py-1 rounded-full text-xs font-black tracking-wide">
            <Sparkles className="w-3.5 h-3.5 text-red-400 animate-pulse" />
            <span>SUPERADMIN EXCLUSIVE STUDIO</span>
          </div>
          <h1 className="text-xl sm:text-2xl font-black tracking-tight text-white mt-1">
            {isJa ? 'ブランド＆外観スタジオ (Brand Studio)' : 'Brand & Appearance Studio'}
          </h1>
          <p className="text-xs text-zinc-300 mt-1 max-w-2xl leading-relaxed">
            {isJa
              ? 'IJEF CORPのブランドカラー、ロゴ、ヒーローバナー、およびプレビュー設定を一元管理し、すべてのデバイスへリアルタイム反映します。'
              : 'Kelola warna palet dinamis, logo instansi, banner utama, dan aset visual dengan sinkronisasi instan ke Web, Tablet, dan Android.'}
          </p>
        </div>

        <div className="flex items-center gap-3 shrink-0">
          <button
            type="button"
            onClick={handleResetDefault}
            className="px-4 py-2.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 border border-zinc-600 rounded-xl text-xs font-bold transition flex items-center gap-1.5 cursor-pointer"
          >
            <RotateCcw className="w-4 h-4" />
            <span>Reset Default</span>
          </button>

          <button
            type="button"
            onClick={handleSaveAll}
            className="px-5 py-2.5 bg-red-600 hover:bg-red-700 text-white rounded-xl text-xs font-black shadow-lg shadow-red-900/40 transition flex items-center gap-2 cursor-pointer"
          >
            <Save className="w-4 h-4" />
            <span>Publish Changes</span>
          </button>
        </div>
      </div>

      {/* Main Grid: Editors (Left) + Live Multi-Device Preview (Right) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* LEFT COLUMN: EDITORS (7 Cols) */}
        <div className="lg:col-span-7 space-y-6">
          {/* 1. COLOR PALETTE EDITOR */}
          <div className="bg-white border border-slate-200 rounded-3xl p-6 shadow-sm space-y-5">
            <div className="flex items-center space-x-3 border-b border-slate-100 pb-4">
              <div className="p-2.5 bg-red-50 text-red-600 rounded-2xl border border-red-100">
                <Palette className="w-5 h-5" />
              </div>
              <div>
                <h3 className="text-sm font-black text-slate-900">Color Palette Editor (60-30-10 Rule)</h3>
                <p className="text-xs text-slate-500">Sesuaikan warna primer, sekunder, dan surface sesuai identitas baru.</p>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              {/* Primary Color */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Primary Color (10% Aksen)</label>
                <div className="flex items-center gap-2">
                  <input
                    type="color"
                    value={primary}
                    onChange={(e) => setPrimary(e.target.value)}
                    className="w-10 h-10 rounded-xl border border-slate-300 cursor-pointer p-0.5 bg-white"
                  />
                  <input
                    type="text"
                    value={primary}
                    onChange={(e) => setPrimary(e.target.value)}
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono font-bold text-slate-900 uppercase"
                  />
                </div>
              </div>

              {/* Secondary Color */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Secondary Color (30% Struktur)</label>
                <div className="flex items-center gap-2">
                  <input
                    type="color"
                    value={secondary}
                    onChange={(e) => setSecondary(e.target.value)}
                    className="w-10 h-10 rounded-xl border border-slate-300 cursor-pointer p-0.5 bg-white"
                  />
                  <input
                    type="text"
                    value={secondary}
                    onChange={(e) => setSecondary(e.target.value)}
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono font-bold text-slate-900 uppercase"
                  />
                </div>
              </div>

              {/* Surface Color */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Surface Color (60% Netral)</label>
                <div className="flex items-center gap-2">
                  <input
                    type="color"
                    value={surface}
                    onChange={(e) => setSurface(e.target.value)}
                    className="w-10 h-10 rounded-xl border border-slate-300 cursor-pointer p-0.5 bg-white"
                  />
                  <input
                    type="text"
                    value={surface}
                    onChange={(e) => setSurface(e.target.value)}
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono font-bold text-slate-900 uppercase"
                  />
                </div>
              </div>
            </div>
          </div>

          {/* 2. ASSET & IMAGE MANAGER */}
          <div className="bg-white border border-slate-200 rounded-3xl p-6 shadow-sm space-y-5">
            <div className="flex items-center space-x-3 border-b border-slate-100 pb-4">
              <div className="p-2.5 bg-indigo-50 text-indigo-600 rounded-2xl border border-indigo-100">
                <ImageIcon className="w-5 h-5" />
              </div>
              <div>
                <h3 className="text-sm font-black text-slate-900">Asset & Image Manager</h3>
                <p className="text-xs text-slate-500">Upload banner utama, latar belakang login, dan placeholder lowongan.</p>
              </div>
            </div>

            <div className="space-y-4">
              {/* Hero Banner URL */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Hero Banner URL (Pre-Login & Home)</label>
                <div className="flex gap-2">
                  <input
                    type="text"
                    value={heroBanner}
                    onChange={(e) => setHeroBanner(e.target.value)}
                    placeholder="https://images.unsplash.com/..."
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono text-slate-800"
                  />
                  <label className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition flex items-center gap-1.5 cursor-pointer shrink-0">
                    <Upload className="w-3.5 h-3.5" />
                    <span>{uploadingKey === 'heroBannerUrl' ? 'Uploading...' : 'Upload'}</span>
                    <input type="file" accept="image/*" className="hidden" onChange={(e) => handleFileUpload('heroBannerUrl', e)} />
                  </label>
                </div>
              </div>

              {/* Login Background URL */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Login Background URL</label>
                <div className="flex gap-2">
                  <input
                    type="text"
                    value={loginBg}
                    onChange={(e) => setLoginBg(e.target.value)}
                    placeholder="https://images.unsplash.com/..."
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono text-slate-800"
                  />
                  <label className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition flex items-center gap-1.5 cursor-pointer shrink-0">
                    <Upload className="w-3.5 h-3.5" />
                    <span>{uploadingKey === 'loginBgUrl' ? 'Uploading...' : 'Upload'}</span>
                    <input type="file" accept="image/*" className="hidden" onChange={(e) => handleFileUpload('loginBgUrl', e)} />
                  </label>
                </div>
              </div>

              {/* Card Placeholder Job URL */}
              <div className="space-y-2">
                <label className="block text-xs font-bold text-slate-700">Card Placeholder Job URL (Default 16:9 Cover)</label>
                <div className="flex gap-2">
                  <input
                    type="text"
                    value={placeholderJob}
                    onChange={(e) => setPlaceholderJob(e.target.value)}
                    placeholder="https://images.unsplash.com/..."
                    className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono text-slate-800"
                  />
                  <label className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition flex items-center gap-1.5 cursor-pointer shrink-0">
                    <Upload className="w-3.5 h-3.5" />
                    <span>{uploadingKey === 'cardPlaceholderJobUrl' ? 'Uploading...' : 'Upload'}</span>
                    <input type="file" accept="image/*" className="hidden" onChange={(e) => handleFileUpload('cardPlaceholderJobUrl', e)} />
                  </label>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* RIGHT COLUMN: LIVE MULTI-DEVICE PREVIEW (5 Cols) */}
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-white border border-slate-200 rounded-3xl p-5 shadow-sm space-y-4 sticky top-20">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div className="flex items-center space-x-2">
                <Globe className="w-4 h-4 text-slate-700" />
                <h4 className="text-xs font-black uppercase tracking-wider text-slate-900">Live Multi-Device Preview</h4>
              </div>

              {/* Device Mode Switcher */}
              <div className="flex items-center gap-1 bg-slate-100 p-1 rounded-xl border border-slate-200">
                <button
                  type="button"
                  onClick={() => setPreviewDevice('mobile')}
                  className={`p-1.5 rounded-lg transition cursor-pointer ${previewDevice === 'mobile' ? 'bg-white text-red-600 shadow-xs' : 'text-slate-500 hover:text-slate-800'}`}
                  title="Mobile View (< 768px)"
                >
                  <Smartphone className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => setPreviewDevice('tablet')}
                  className={`p-1.5 rounded-lg transition cursor-pointer ${previewDevice === 'tablet' ? 'bg-white text-red-600 shadow-xs' : 'text-slate-500 hover:text-slate-800'}`}
                  title="Tablet View (768px - 1024px)"
                >
                  <Tablet className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => setPreviewDevice('desktop')}
                  className={`p-1.5 rounded-lg transition cursor-pointer ${previewDevice === 'desktop' ? 'bg-white text-red-600 shadow-xs' : 'text-slate-500 hover:text-slate-800'}`}
                  title="Desktop View (> 1024px)"
                >
                  <Monitor className="w-4 h-4" />
                </button>
              </div>
            </div>

            {/* Preview Frame Container */}
            <div className={`mx-auto bg-slate-950 rounded-2xl overflow-hidden border-4 border-slate-800 shadow-xl transition-all duration-300 ${
              previewDevice === 'mobile' ? 'max-w-[280px] h-[480px]' :
              previewDevice === 'tablet' ? 'max-w-[420px] h-[480px]' :
              'w-full h-[480px]'
            }`}>
              <div className="w-full h-full bg-slate-900 text-white flex flex-col justify-between overflow-y-auto relative">
                {/* Mockup Header */}
                <div className="p-3 bg-zinc-950 border-b border-zinc-800 flex items-center justify-between">
                  <div className="flex items-center space-x-2">
                    <div className="w-6 h-6 rounded-lg flex items-center justify-center font-black text-white text-[9px]" style={{ backgroundColor: primary }}>
                      IJEF
                    </div>
                    <span className="font-extrabold text-xs">SIMANTAP Preview</span>
                  </div>
                  <span className="text-[9px] px-2 py-0.5 rounded-full font-mono font-bold bg-emerald-500/20 text-emerald-300">Live Sync</span>
                </div>

                {/* Mockup Hero Banner Preview */}
                <div className="relative h-32 bg-slate-800 overflow-hidden">
                  <img src={heroBanner || DEFAULT_APP_THEME.heroBannerUrl} alt="Hero Preview" className="w-full h-full object-cover" />
                  <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/30 to-transparent flex items-end p-3">
                    <div>
                      <span className="text-[9px] font-black uppercase tracking-wider px-2 py-0.5 rounded text-white" style={{ backgroundColor: primary }}>
                        IJEF CORP
                      </span>
                      <h5 className="text-xs font-bold text-white mt-1 leading-tight">Pusat Job Matching Jepang</h5>
                    </div>
                  </div>
                </div>

                {/* Mockup Job Card Preview */}
                <div className="p-3 space-y-2">
                  <div className="bg-white text-slate-900 rounded-xl overflow-hidden border border-slate-200 shadow-sm">
                    <div className="h-20 relative overflow-hidden bg-slate-100">
                      <img src={placeholderJob || DEFAULT_APP_THEME.cardPlaceholderJobUrl} alt="Job" className="w-full h-full object-cover" />
                      <span className="absolute top-1 right-1 px-1.5 py-0.5 rounded text-[8px] font-black text-white bg-emerald-600">Buka</span>
                    </div>
                    <div className="p-2.5 space-y-1">
                      <div className="text-[10px] font-bold text-slate-900 truncate">Perawat Lansia Kaigo (SSW)</div>
                      <div className="flex items-center justify-between text-[10px] pt-1 border-t border-slate-100">
                        <span className="font-black text-emerald-700">¥225,000 / Bln</span>
                        <span className="px-2 py-0.5 rounded text-white text-[9px] font-bold" style={{ backgroundColor: primary }}>Apply</span>
                      </div>
                    </div>
                  </div>
                </div>

                {/* Mockup Bottom Bar */}
                <div className="p-2.5 bg-zinc-950 border-t border-zinc-800 text-center text-[10px] text-zinc-400">
                  <span>Dynamic Primary Accent Applied</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
