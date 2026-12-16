import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useApp } from '../../context/AppContext';
import { Building2, Lock, Mail, ArrowRight, AlertCircle, ChevronLeft } from 'lucide-react';
import { LanguageSwitcher } from '../common/LanguageSwitcher';

export const AdminSiswaLogin: React.FC = () => {
  const { user, logout, loginWithEmail } = useAuth();
  const { setAdminPortalCategoryMode, setActiveTab, lang } = useApp();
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
      localStorage.setItem('ijef_last_login_portal', 'admin-siswa');
      setAdminPortalCategoryMode('ADMIN_1_IJEF');
      setActiveTab('master');
      navigate('/admin/dashboard');
    } else {
      setErrorMsg(res.error || (isJa ? 'ログインに失敗しました。' : 'Autentikasi gagal. Pastikan email dan password Admin Siswa benar.'));
    }
    setLoading(false);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-emerald-950 to-slate-900 flex flex-col items-center justify-center p-4 font-sans text-slate-100">
      <div className="w-full max-w-md bg-white text-slate-900 rounded-3xl shadow-2xl border border-emerald-200/50 p-6 sm:p-8 space-y-6">
        <div className="flex items-center justify-between">
          <Link
            to="/login"
            className="inline-flex items-center space-x-1 text-xs font-bold text-slate-500 hover:text-emerald-700 transition"
          >
            <ChevronLeft className="w-4 h-4" />
            <span>{isJa ? 'ホームに戻る' : 'Kembali ke Beranda'}</span>
          </Link>
          <LanguageSwitcher variant="pill" />
        </div>

        <div className="text-center space-y-2">
          <div className="w-14 h-14 bg-gradient-to-br from-emerald-600 to-teal-700 text-white rounded-2xl mx-auto flex items-center justify-center shadow-lg border border-emerald-300">
            <Building2 className="w-7 h-7" />
          </div>
          <h1 className="text-xl font-black tracking-tight text-slate-900">
            {isJa ? '生徒管理者 (Admin Siswa) ログイン' : 'Login Admin Siswa (SIM-SB IJEF)'}
          </h1>
          <p className="text-xs text-slate-500">
            {isJa ? '生徒台帳・健康診断(MCU)・契約管理専用アクセス' : 'Akses khusus pengelolaan master siswa, MCU, DISC & kontrak LPK'}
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
            <label className="block text-xs font-bold text-slate-700">Email Admin Siswa</label>
            <div className="relative">
              <Mail className="w-4 h-4 absolute left-3.5 top-3 text-slate-400" />
              <input
                type="email"
                required
                placeholder="admin1@ijefcorp.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-slate-50 text-xs text-slate-900 pl-10 pr-3 py-2.5 rounded-xl border border-slate-300 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 font-medium"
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
                className="w-full bg-slate-50 text-xs text-slate-900 pl-10 pr-3 py-2.5 rounded-xl border border-slate-300 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 font-medium"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white font-black py-3 px-4 rounded-xl shadow-lg transition flex items-center justify-center space-x-2 cursor-pointer disabled:opacity-50 text-xs uppercase tracking-wider"
          >
            <span>{loading ? 'Memuat...' : (isJa ? 'ログイン →' : 'Masuk ke Admin Siswa →')}</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
};
