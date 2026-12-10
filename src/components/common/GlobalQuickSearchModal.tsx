import React, { useState, useMemo } from 'react';
import { useApp } from '../../context/AppContext';
import { Search, X, User, Briefcase, FileText, ChevronRight, Sparkles } from 'lucide-react';

interface GlobalQuickSearchModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSelectStudent?: (studentId: string) => void;
  onSelectCandidate?: (candidateId: string) => void;
  onSelectJob?: (jobId: string) => void;
}

export const GlobalQuickSearchModal: React.FC<GlobalQuickSearchModalProps> = ({
  isOpen,
  onClose,
  onSelectStudent,
  onSelectCandidate
}) => {
  const { students, rirekishoRecords, jobPostings, setActiveTab, setSelectedStudentId } = useApp();
  const [query, setQuery] = useState('');

  const candidatesList = useMemo(() => {
    return Object.values(rirekishoRecords || {});
  }, [rirekishoRecords]);

  const searchResults = useMemo(() => {
    if (!query || query.trim().length < 2) return { students: [], candidates: [], jobs: [] };
    const q = query.trim().toLowerCase();

    const matchedStudents = students.filter(
      (s) =>
        s.namaLengkap?.toLowerCase().includes(q) ||
        s.email?.toLowerCase().includes(q) ||
        s.noHp?.toLowerCase().includes(q) ||
        s.noKtp?.toLowerCase().includes(q)
    ).slice(0, 5);

    const matchedCandidates = candidatesList.filter(
      (c) =>
        c.namaLengkap?.toLowerCase().includes(q) ||
        c.email?.toLowerCase().includes(q) ||
        c.noHp?.toLowerCase().includes(q) ||
        (c.bidangKerja && c.bidangKerja.toLowerCase().includes(q))
    ).slice(0, 5);

    const matchedJobs = (jobPostings || []).filter(
      (j) =>
        j.judul?.toLowerCase().includes(q) ||
        j.perusahaan?.toLowerCase().includes(q) ||
        j.lokasi?.toLowerCase().includes(q) ||
        j.kodeJob?.toLowerCase().includes(q)
    ).slice(0, 5);

    return { students: matchedStudents, candidates: matchedCandidates, jobs: matchedJobs };
  }, [query, students, candidatesList, jobPostings]);

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-xs flex items-start justify-center pt-20 px-4">
      <div className="bg-white rounded-2xl max-w-2xl w-full shadow-2xl border border-slate-200 overflow-hidden space-y-4 p-5 animate-in fade-in zoom-in-95 duration-200">
        {/* Search Header Bar */}
        <div className="flex items-center space-x-3 border-b border-slate-200 pb-3">
          <Search className="w-5 h-5 text-purple-600 shrink-0" />
          <input
            type="text"
            autoFocus
            placeholder="Cari cepat nama siswa, NIK, email, bidang kerja, atau lowongan job (ketik minimal 2 karakter)..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="w-full text-sm font-bold text-slate-900 bg-transparent focus:outline-none"
          />
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 text-slate-400 hover:text-slate-600 rounded-lg bg-slate-100 hover:bg-slate-200 transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Results Area */}
        <div className="max-h-[420px] overflow-y-auto space-y-4 pr-1">
          {query.trim().length < 2 ? (
            <div className="p-8 text-center text-slate-400 text-xs font-medium space-y-2">
              <Sparkles className="w-8 h-8 text-purple-400 mx-auto animate-pulse" />
              <p>Mulai ketik untuk melakukan pencarian global secara instan di seluruh database LPK IJEF.</p>
            </div>
          ) : searchResults.students.length === 0 && searchResults.candidates.length === 0 && searchResults.jobs.length === 0 ? (
            <div className="p-8 text-center text-slate-400 text-xs font-medium">
              Tidak ditemukan data yang cocok dengan kata kunci &quot;{query}&quot;.
            </div>
          ) : (
            <>
              {/* Students Results */}
              {searchResults.students.length > 0 && (
                <div className="space-y-1.5">
                  <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider px-2 font-mono">
                    Siswa / Calon Siswa ({searchResults.students.length})
                  </div>
                  {searchResults.students.map((s) => (
                    <div
                      key={s.id}
                      onClick={() => {
                        setSelectedStudentId(s.id);
                        if (onSelectStudent) onSelectStudent(s.id);
                        setActiveTab('master');
                        onClose();
                      }}
                      className="p-3 rounded-xl border border-slate-100 bg-slate-50 hover:bg-purple-50 hover:border-purple-200 transition flex items-center justify-between cursor-pointer group"
                    >
                      <div className="flex items-center space-x-3">
                        <div className="w-8 h-8 rounded-lg bg-emerald-100 text-emerald-800 font-bold flex items-center justify-center shrink-0">
                          <User className="w-4 h-4" />
                        </div>
                        <div>
                          <h4 className="font-extrabold text-slate-900 text-xs">{s.namaLengkap}</h4>
                          <p className="text-[10px] text-slate-500 font-mono">ID: {s.id} • {s.noHp || '-'} • {s.kategoriKandidat || 'Siswa'}</p>
                        </div>
                      </div>
                      <ChevronRight className="w-4 h-4 text-slate-400 group-hover:text-purple-600 group-hover:translate-x-0.5 transition" />
                    </div>
                  ))}
                </div>
              )}

              {/* Candidates Rirekisho Results */}
              {searchResults.candidates.length > 0 && (
                <div className="space-y-1.5">
                  <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider px-2 font-mono">
                    Kandidat CV Rirekisho / Admin Doc ({searchResults.candidates.length})
                  </div>
                  {searchResults.candidates.map((c) => (
                    <div
                      key={c.id || c.siswaId}
                      onClick={() => {
                        if (onSelectCandidate) onSelectCandidate(c.id || c.siswaId);
                        setActiveTab('kandidat');
                        onClose();
                      }}
                      className="p-3 rounded-xl border border-slate-100 bg-slate-50 hover:bg-purple-50 hover:border-purple-200 transition flex items-center justify-between cursor-pointer group"
                    >
                      <div className="flex items-center space-x-3">
                        <div className="w-8 h-8 rounded-lg bg-purple-100 text-purple-800 font-bold flex items-center justify-center shrink-0">
                          <FileText className="w-4 h-4" />
                        </div>
                        <div>
                          <h4 className="font-extrabold text-slate-900 text-xs">{c.namaLengkap}</h4>
                          <p className="text-[10px] text-slate-500 font-mono">{c.bidangKerja || 'Kaigo'} • {c.statusProgres || 'Pending Job'}</p>
                        </div>
                      </div>
                      <ChevronRight className="w-4 h-4 text-slate-400 group-hover:text-purple-600 group-hover:translate-x-0.5 transition" />
                    </div>
                  ))}
                </div>
              )}

              {/* Jobs Results */}
              {searchResults.jobs.length > 0 && (
                <div className="space-y-1.5">
                  <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider px-2 font-mono">
                    Lowongan Kerja Jepang ({searchResults.jobs.length})
                  </div>
                  {searchResults.jobs.map((j) => (
                    <div
                      key={j.id}
                      onClick={() => {
                        setActiveTab('jobs');
                        onClose();
                      }}
                      className="p-3 rounded-xl border border-slate-100 bg-slate-50 hover:bg-purple-50 hover:border-purple-200 transition flex items-center justify-between cursor-pointer group"
                    >
                      <div className="flex items-center space-x-3">
                        <div className="w-8 h-8 rounded-lg bg-amber-100 text-amber-800 font-bold flex items-center justify-center shrink-0">
                          <Briefcase className="w-4 h-4" />
                        </div>
                        <div>
                          <h4 className="font-extrabold text-slate-900 text-xs">{j.judul}</h4>
                          <p className="text-[10px] text-slate-500 font-mono">{j.perusahaan} • {j.lokasi}</p>
                        </div>
                      </div>
                      <ChevronRight className="w-4 h-4 text-slate-400 group-hover:text-purple-600 group-hover:translate-x-0.5 transition" />
                    </div>
                  ))}
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
};
