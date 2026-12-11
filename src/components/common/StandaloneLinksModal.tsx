import React, { useState } from 'react';
import { useApp } from '../../context/AppContext';
import {
  Link2,
  Copy,
  Check,
  X,
  GraduationCap,
  Building2,
  Sparkles,
  Megaphone,
  Handshake,
  ExternalLink
} from 'lucide-react';

interface StandaloneLinksModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const StandaloneLinksModal: React.FC<StandaloneLinksModalProps> = ({ isOpen, onClose }) => {
  const { lang } = useApp();
  const isJa = lang === 'ja';
  const [copiedKey, setCopiedKey] = useState<string | null>(null);

  if (!isOpen) return null;

  const baseUrl = window.location.origin;

  const portalLinks = [
    {
      id: 'siswa',
      label: isJa ? '🎓 生徒・候補者ポータル' : '🎓 Portal Siswa / Kandidat',
      url: `${baseUrl}/login`,
      color: 'bg-amber-500/10 border-amber-500/30 text-amber-400',
      btnColor: 'bg-amber-500 hover:bg-amber-600 text-slate-950',
      icon: GraduationCap,
      desc: isJa ? '生徒の自己申告・学習進捗確認用' : 'Untuk login calon siswa & pemantauan berkas mandiri'
    },
    {
      id: 'admin-1',
      label: isJa ? '🏛️ 生徒管理者 (SIM-SB IJEF)' : '🏛️ Admin Siswa (SIM-SB LPK)',
      url: `${baseUrl}/admin/login`,
      color: 'bg-emerald-500/10 border-emerald-500/30 text-emerald-400',
      btnColor: 'bg-emerald-500 hover:bg-emerald-600 text-slate-950',
      icon: Building2,
      desc: isJa ? '生徒台帳・健康診断・DISC・契約管理' : 'Untuk login staf Admin Siswa, MCU, DISC, & Kontrak'
    },
    {
      id: 'admin-2',
      label: isJa ? '⚡ 書類管理者 (CV-Portal Japan)' : '⚡ Admin Doc (CV-Portal Japan)',
      url: `${baseUrl}/admin/login`,
      color: 'bg-purple-500/10 border-purple-500/30 text-purple-400',
      btnColor: 'bg-purple-600 hover:bg-purple-700 text-white',
      icon: Sparkles,
      desc: isJa ? '日本求人マッチング・JIS履歴書審査' : 'Untuk login Admin Doc, Job Matching & CV JIS'
    },
    {
      id: 'marketing',
      label: isJa ? '📢 マーケティング & Intake CRM' : '📢 Portal Marketing & Intake CRM',
      url: `${baseUrl}/admin/login`,
      color: 'bg-orange-500/10 border-orange-500/30 text-orange-400',
      btnColor: 'bg-orange-500 hover:bg-orange-600 text-slate-950',
      icon: Megaphone,
      desc: isJa ? '見込み生徒プロスペクト・インテーク管理' : 'Untuk tim Marketing memantau leads & intake calon siswa'
    },
    {
      id: 'mitra',
      label: isJa ? '🤝 提携機関ポータル (Mitra LPK)' : '🤝 Portal Mitra LPK & Kumiai',
      url: `${baseUrl}/mitra/login`,
      color: 'bg-teal-500/10 border-teal-500/30 text-teal-400',
      btnColor: 'bg-teal-500 hover:bg-teal-600 text-slate-950',
      icon: Handshake,
      desc: isJa ? '提携先LPK・監理団体の独自求人＆推薦' : 'Untuk mitra LPK daerah & Kumiai menominasikan siswa'
    }
  ];

  const handleCopy = (url: string, id: string) => {
    navigator.clipboard.writeText(url);
    setCopiedKey(id);
    setTimeout(() => setCopiedKey(null), 2500);
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-4 overflow-y-auto animate-in fade-in duration-200">
      <div className="bg-slate-900 border border-slate-700 rounded-3xl max-w-lg w-full p-6 space-y-5 text-white shadow-2xl relative my-8">
        <button
          onClick={onClose}
          className="absolute top-4 right-4 p-2 text-slate-400 hover:text-white bg-slate-800 hover:bg-slate-700 rounded-full transition cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        <div className="space-y-1">
          <div className="inline-flex items-center space-x-2 text-amber-400 font-bold text-xs">
            <Link2 className="w-4 h-4" />
            <span>{isJa ? '公式ログインURL一覧' : 'Link Login Khusus Masing-masing Portal'}</span>
          </div>
          <h3 className="text-lg font-black text-white">
            {isJa ? 'ポータル別 独立ログインリンク' : 'Bagikan Link Standalone Portal'}
          </h3>
          <p className="text-xs text-slate-400 font-medium leading-relaxed">
            {isJa
              ? 'ユーザー、提携先、生徒へ直接共有できる独立ログインURL（管理メニューなし）。'
              : 'Salin tautan di bawah ini untuk dibagikan langsung kepada pengguna/mitra/siswa yang bersangkutan (hanya menampilkan form login portal tersebut).'}
          </p>
        </div>

        <div className="space-y-3 max-h-[60vh] overflow-y-auto pr-1">
          {portalLinks.map((item) => {
            const Icon = item.icon;
            const isCopied = copiedKey === item.id;

            return (
              <div
                key={item.id}
                className="p-3.5 bg-slate-950 border border-slate-800 rounded-2xl space-y-2 hover:border-slate-700 transition"
              >
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-2">
                    <div className={`p-1.5 rounded-lg border ${item.color}`}>
                      <Icon className="w-4 h-4" />
                    </div>
                    <div>
                      <h4 className="text-xs font-extrabold text-white">{item.label}</h4>
                      <p className="text-[10px] text-slate-400">{item.desc}</p>
                    </div>
                  </div>
                  <span className="text-[9px] font-mono font-bold text-slate-500 uppercase">
                    Standalone Login
                  </span>
                </div>

                <div className="flex items-center gap-2 pt-1">
                  <input
                    type="text"
                    readOnly
                    value={item.url}
                    className="flex-1 bg-slate-900 border border-slate-800 rounded-xl px-3 py-1.5 text-[11px] font-mono text-amber-300 focus:outline-none"
                  />
                  <button
                    type="button"
                    onClick={() => handleCopy(item.url, item.id)}
                    className={`px-3 py-1.5 rounded-xl text-xs font-extrabold transition flex items-center gap-1.5 cursor-pointer shrink-0 ${item.btnColor}`}
                  >
                    {isCopied ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-emerald-950 font-black" />
                        <span>Tersalin!</span>
                      </>
                    ) : (
                      <>
                        <Copy className="w-3.5 h-3.5" />
                        <span>Salin Link</span>
                      </>
                    )}
                  </button>
                </div>
              </div>
            );
          })}
        </div>

        <div className="pt-2 border-t border-slate-800 text-center">
          <p className="text-[10px] text-slate-500 font-medium">
            SIMANTAP LPK IJEF CORP • Otorisasi Keamanan Multi-Portal Terenkripsi
          </p>
        </div>
      </div>
    </div>
  );
};
