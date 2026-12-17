import React from 'react';
import { AlertTriangle, User, Phone, MapPin, FileText, CheckCircle2, X, ExternalLink } from 'lucide-react';
import { CalonSiswa } from '../../types';

interface IncompleteDataMonitorModalProps {
  isOpen: boolean;
  onClose: () => void;
  students: CalonSiswa[];
  onSelectStudent?: (studentId: string) => void;
  portalName: 'Admin Siswa' | 'Admin Doc';
}

export const IncompleteDataMonitorModal: React.FC<IncompleteDataMonitorModalProps> = ({
  isOpen,
  onClose,
  students,
  onSelectStudent,
  portalName
}) => {
  if (!isOpen) return null;

  // Identify students with incomplete data
  const incompleteStudents = students.filter((s) => {
    const missingNik = !s.noKtp || s.noKtp.trim() === '';
    const missingPhone = !s.noHp || s.noHp.trim() === '';
    const missingAddress = !s.alamatDomisili || s.alamatDomisili.trim() === '';
    const missingPhoto = !s.pasFotoUrl && !s.pasPhoto;
    const missingBirth = !s.tanggalLahir || s.tanggalLahir.trim() === '';
    const isDraft = s.statusPendaftaran === 'Draft';

    return missingNik || missingPhone || missingAddress || missingPhoto || missingBirth || isDraft;
  });

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-xs flex items-center justify-center p-4 overflow-y-auto">
      <div className="bg-white border border-slate-200 rounded-3xl shadow-2xl max-w-3xl w-full p-6 sm:p-8 space-y-6 relative animate-in fade-in zoom-in duration-200 text-slate-900">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-slate-200 pb-4">
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center font-bold">
              <AlertTriangle className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-lg font-black text-slate-900">
                Monitor Data Siswa Belum Lengkap ({portalName})
              </h2>
              <p className="text-xs text-slate-500 font-medium">
                Daftar siswa & kandidat yang memerlukan kelengkapan biodata, kontak, atau dokumen.
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 text-slate-400 hover:text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-full transition cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Stats summary */}
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <div className="p-3 bg-slate-50 rounded-2xl border border-slate-200 text-center">
            <p className="text-[10px] font-bold text-slate-400 uppercase">Total Siswa Terdaftar</p>
            <p className="text-lg font-black text-slate-900 mt-0.5">{students.length}</p>
          </div>
          <div className="p-3 bg-amber-50 rounded-2xl border border-amber-200 text-center">
            <p className="text-[10px] font-bold text-amber-700 uppercase">Data Belum Lengkap</p>
            <p className="text-lg font-black text-amber-800 mt-0.5">{incompleteStudents.length}</p>
          </div>
          <div className="p-3 bg-emerald-50 rounded-2xl border border-emerald-200 text-center">
            <p className="text-[10px] font-bold text-emerald-700 uppercase">Data Sudah Lengkap</p>
            <p className="text-lg font-black text-emerald-800 mt-0.5">{students.length - incompleteStudents.length}</p>
          </div>
        </div>

        {/* List of incomplete students */}
        <div className="max-h-[380px] overflow-y-auto space-y-2 pr-1">
          {incompleteStudents.length === 0 ? (
            <div className="p-8 text-center space-y-2 text-slate-500">
              <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto" />
              <p className="text-sm font-bold text-slate-800">Luar Biasa! Semua data siswa sudah lengkap.</p>
              <p className="text-xs">Tidak ada data siswa yang memerlukan kelengkapan saat ini.</p>
            </div>
          ) : (
            incompleteStudents.map((s) => {
              const missingFields: string[] = [];
              if (!s.noKtp) missingFields.push('NIK / KTP');
              if (!s.noHp) missingFields.push('No. HP / WhatsApp');
              if (!s.alamatDomisili) missingFields.push('Alamat Domisili');
              if (!s.pasFotoUrl && !s.pasPhoto) missingFields.push('Pas Foto');
              if (s.statusPendaftaran === 'Draft') missingFields.push('Status Draft');

              return (
                <div
                  key={s.id}
                  className="p-3.5 bg-slate-50 hover:bg-slate-100 border border-slate-200 rounded-2xl flex flex-col sm:flex-row sm:items-center justify-between gap-3 transition"
                >
                  <div className="space-y-1">
                    <div className="flex items-center gap-2">
                      <span className="font-bold text-slate-900 text-xs">{s.namaLengkap || 'Tanpa Nama'}</span>
                      <span className="px-2 py-0.5 rounded text-[9px] font-bold bg-amber-100 text-amber-800">
                        {s.kategoriKandidat || 'Siswa'}
                      </span>
                    </div>
                    <div className="text-[11px] text-slate-500 flex flex-wrap gap-x-4 gap-y-1">
                      <span>Email: <strong>{s.email || '-'}</strong></span>
                      <span>No HP: <strong>{s.noHp || '-'}</strong></span>
                    </div>
                    <div className="flex flex-wrap gap-1 pt-1">
                      <span className="text-[10px] text-slate-400">Belum lengkap:</span>
                      {missingFields.map((f, i) => (
                        <span key={i} className="px-1.5 py-0.5 bg-rose-100 text-rose-800 rounded text-[9px] font-bold">
                          {f}
                        </span>
                      ))}
                    </div>
                  </div>

                  {onSelectStudent && (
                    <button
                      type="button"
                      onClick={() => {
                        onSelectStudent(s.id);
                        onClose();
                      }}
                      className="px-3 py-1.5 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition flex items-center justify-center gap-1 shrink-0 cursor-pointer"
                    >
                      <span>Kelola & Lengkapi</span>
                      <ExternalLink className="w-3.5 h-3.5" />
                    </button>
                  )}
                </div>
              );
            })
          )}
        </div>

        {/* Footer */}
        <div className="flex justify-end pt-2 border-t border-slate-200">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 bg-slate-200 hover:bg-slate-300 text-slate-700 rounded-xl text-xs font-bold transition cursor-pointer"
          >
            Tutup Monitor
          </button>
        </div>
      </div>
    </div>
  );
};
