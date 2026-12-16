import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useApp } from '../../context/AppContext';
import { Sparkles, Lock, Mail, ArrowRight, AlertCircle, ChevronLeft } from 'lucide-react';
import { LanguageSwitcher } from '../common/LanguageSwitcher';

export const AdminDocLogin: React.FC = () => {
  const { user, logout, loginWithEmail } = useAuth();
  const { setAdminPortalCategoryMode, lang } = useApp();
  const isJa = lang === 'ja';
  const navigate = useNavigate();

  useEffect(() => {
    if (user) {
      logout().catch(() => {});
    }
  }, []);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    setLoading(true);

    const res = await loginWithEmail(email, password, 'admin');
    if (res.success && res.role === 'admin') {
      localStorage.setItem('ijef_last_login_portal', 'admin-doc');
      setAdminPortalCategoryMode('ADMIN_2_CV_PORTAL');
      navigate('/admin/dashboard');
    } else {
      setErrorMsg(res.error || (isJa ? 'ログインに失敗しました。' : 'Autentikasi gagal. Pastikan email dan password Admin Doc benar.'));
    }
    setLoading(false);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-purple-950 to-slate-900 flex flex-col items-center justify-center p-4 font-sans text-slate-100">
      <div className="w-full max-w-md bg-white text-slate-900 rounded-3xl shadow-2xl border border-purple-200/50 p-6 sm:p-8 space-y-6">
        <div className="flex items-center justify-between">
          <Link
            to="/login"
            className="inline-flex items-center space-x-1 text-xs font-bold text-slate-500 hover:text-purple-700 transition"
          >
            <ChevronLeft className="w-4 h-4" />
            <span>{isJa ? 'ホームに戻る' : 'Kembali ke Beranda'}</span>
          </Link>
          <LanguageSwitcher variant="pill" />
        </div>

        <div className="text-center space-y-2">
          <div className="w-14 h-14 bg-gradient-to-br from-purple-600 to-indigo-700 text-white rounded-2xl mx-auto flex items-center justify-center shadow-lg border border-purple-300">
            <Sparkles className="w-7 h-7" />
          </div>
          <h1 className="text-xl font-black tracking-tight text-slate-900">
            {isJa ? '書類管理者 (Admin Doc) ログイン' : 'Login Admin Doc (CV-Portal)'}
          </h1>
          <p className="text-xs text-slate-500">
            {isJa ? '日本企業マッチング・JIS履歴書審査・渡航管理専用アクセス' : 'Akses khusus katalog job Jepang, verifikasi Rirekisho JIS & matching'}
          </p>
        </div>

        {errorMsg && (
          <div className="p-3 bg-rose-50 border border-rose-200 text-rose-800 text-xs rounded-xl flex items-center space-x-2">
            <AlertCircle className="w-4 h-4 text-rose-600 shrink-0" />
            <span>{errorMsg}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-1">
            <label className="block text-xs font-bold text-slate-700">Email Admin Doc</label>
            <div className="relative">
              <Mail className="w-4 h-4 absolute left-3.5 top-3 text-slate-400" />
              <input
                type="email"
                required
                placeholder="admindoc@ijefcorp.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-slate-50 text-xs text-slate-900 pl-10 pr-3 py-2.5 rounded-xl border border-slate-300 focus:outline-none focus:border-purple-500 focus:ring-1 focus:ring-purple-500 font-medium"
              />
            </div>
          </div>

          <div className="space-y-1">
            <label className="block text-xs font-bold text-slate-700">Kata Sandi</label>
            <div className="relative">
              <Lock className="w-4 h-4 absolute left-3.5 top-3 text-slate-400" />
              <input
                type="password"
                required
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full bg-slate-50 text-xs text-slate-900 pl-10 pr-3 py-2.5 rounded-xl border border-slate-300 focus:outline-none focus:border-purple-500 focus:ring-1 focus:ring-purple-500 font-medium"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 text-white font-black py-3 px-4 rounded-xl shadow-lg transition flex items-center justify-center space-x-2 cursor-pointer disabled:opacity-50 text-xs uppercase tracking-wider"
          >
            <span>{loading ? 'Memuat...' : (isJa ? 'ログイン →' : 'Masuk ke Admin Doc →')}</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
};
