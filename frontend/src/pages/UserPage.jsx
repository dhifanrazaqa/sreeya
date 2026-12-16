import { useCallback, useEffect, useState } from 'react';
import api, { getErrorMessage } from '../api/client';
import Modal from '../components/Modal';
import Navbar from '../components/Navbar';
import Pagination from '../components/Pagination';
import { AssetStatusBadge, LoanStatusBadge } from '../components/StatusBadge';

const PAGE_SIZE = 10;

export default function UserPage() {
  // Available assets + search + pagination
  const [assetsPage, setAssetsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [assetsLoading, setAssetsLoading] = useState(true);
  const [assetSearch, setAssetSearch] = useState('');
  const [assetPageNum, setAssetPageNum] = useState(0);

  // User loans + status filter + pagination
  const [loansPage, setLoansPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loansLoading, setLoansLoading] = useState(true);
  const [loanStatusFilter, setLoanStatusFilter] = useState('');
  const [loanPageNum, setLoanPageNum] = useState(0);

  const [pageError, setPageError] = useState('');
  const [notice, setNotice] = useState('');

  const [selectedAsset, setSelectedAsset] = useState(null);
  const [borrowDate, setBorrowDate] = useState('');
  const [returnDate, setReturnDate] = useState('');
  const [purpose, setPurpose] = useState('');
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const showNotice = (msg) => {
    setNotice(msg);
    setTimeout(() => setNotice(''), 3500);
  };

  const fetchAssets = useCallback(async () => {
    setAssetsLoading(true);
    try {
      const params = { page: assetPageNum, size: PAGE_SIZE };
      if (assetSearch.trim()) params.search = assetSearch.trim();
      const res = await api.get('/api/user/assets', { params });
      setAssetsPage(res.data);
    } catch (err) {
      setPageError(getErrorMessage(err, 'Gagal memuat daftar aset.'));
    } finally {
      setAssetsLoading(false);
    }
  }, [assetPageNum, assetSearch]);

  const fetchLoans = useCallback(async () => {
    setLoansLoading(true);
    try {
      const params = { page: loanPageNum, size: PAGE_SIZE };
      if (loanStatusFilter) params.status = loanStatusFilter;
      const res = await api.get('/api/user/loans', { params });
      setLoansPage(res.data);
    } catch (err) {
      setPageError(getErrorMessage(err, 'Gagal memuat riwayat pengajuan.'));
    } finally {
      setLoansLoading(false);
    }
  }, [loanPageNum, loanStatusFilter]);

  useEffect(() => {
    const timer = setTimeout(fetchAssets, 200);
    return () => clearTimeout(timer);
  }, [fetchAssets]);

  useEffect(() => {
    fetchLoans();
  }, [fetchLoans]);

  const openLoanModal = (asset) => {
    const today = new Date().toISOString().split('T')[0];
    setSelectedAsset(asset);
    setBorrowDate(today);
    setReturnDate(today);
    setPurpose('');
    setFormError('');
  };

  const handleSubmitLoan = async (e) => {
    e.preventDefault();
    setFormError('');

    if (!borrowDate || !returnDate || !purpose.trim()) {
      setFormError('Tanggal pinjam, tanggal kembali, dan keperluan wajib diisi.');
      return;
    }

    if (returnDate < borrowDate) {
      setFormError('Tanggal kembali tidak boleh lebih awal dari tanggal pinjam.');
      return;
    }

    setSubmitting(true);
    try {
      await api.post('/api/user/loans', {
        assetId: selectedAsset.id,
        borrowDate,
        returnDate,
        purpose: purpose.trim(),
      });
      setSelectedAsset(null);
      showNotice('Pengajuan peminjaman berhasil dikirim.');
      await fetchLoans();
    } catch (err) {
      setFormError(getErrorMessage(err, 'Gagal mengajukan peminjaman.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />

      <main className="max-w-6xl mx-auto px-4 sm:px-6 py-6 space-y-8">
        {pageError && (
          <div className="px-4 py-2.5 text-sm text-red-700 bg-red-50 border border-red-200 rounded">
            {pageError}
          </div>
        )}
        {notice && (
          <div className="px-4 py-2.5 text-sm text-green-700 bg-green-50 border border-green-200 rounded">
            {notice}
          </div>
        )}

        {/* Daftar Aset Tersedia */}
        <section>
          <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
            <h2 className="text-base font-semibold text-gray-900">Aset Tersedia</h2>
            <input
              type="text"
              value={assetSearch}
              onChange={(e) => {
                setAssetSearch(e.target.value);
                setAssetPageNum(0);
              }}
              placeholder="Cari nama, kode, kategori..."
              className="px-3 py-1.5 text-sm bg-white border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>

          <div className="bg-white border border-gray-200 rounded-lg overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 text-gray-600 text-xs border-b border-gray-200">
                  <tr>
                    <th className="px-4 py-2.5 font-medium">Kode Aset</th>
                    <th className="px-4 py-2.5 font-medium">Nama</th>
                    <th className="px-4 py-2.5 font-medium">Kategori</th>
                    <th className="px-4 py-2.5 font-medium">Status</th>
                    <th className="px-4 py-2.5 font-medium text-right">Aksi</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {assetsLoading ? (
                    <tr>
                      <td colSpan={5} className="px-4 py-6 text-center text-gray-400">
                        Memuat...
                      </td>
                    </tr>
                  ) : assetsPage.content.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="px-4 py-6 text-center text-gray-400">
                        Tidak ada aset tersedia.
                      </td>
                    </tr>
                  ) : (
                    assetsPage.content.map((asset) => (
                      <tr key={asset.id}>
                        <td className="px-4 py-3 font-mono text-xs text-gray-700">
                          {asset.assetCode}
                        </td>
                        <td className="px-4 py-3 font-medium text-gray-900">{asset.name}</td>
                        <td className="px-4 py-3 text-gray-600">{asset.category}</td>
                        <td className="px-4 py-3">
                          <AssetStatusBadge status={asset.status} />
                        </td>
                        <td className="px-4 py-3 text-right">
                          <button
                            type="button"
                            onClick={() => openLoanModal(asset)}
                            className="px-3 py-1 text-xs font-medium text-white bg-gray-900 hover:bg-gray-800 rounded cursor-pointer"
                          >
                            Ajukan
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
            <Pagination
              page={assetsPage.page}
              totalPages={assetsPage.totalPages}
              totalElements={assetsPage.totalElements}
              onPageChange={setAssetPageNum}
            />
          </div>
        </section>

        {/* Riwayat Pengajuan */}
        <section>
          <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
            <h2 className="text-base font-semibold text-gray-900">Riwayat Pengajuan Saya</h2>
            <select
              value={loanStatusFilter}
              onChange={(e) => {
                setLoanStatusFilter(e.target.value);
                setLoanPageNum(0);
              }}
              className="px-3 py-1.5 text-sm bg-white border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            >
              <option value="">Semua Status</option>
              <option value="PENDING">Menunggu</option>
              <option value="APPROVED">Disetujui</option>
              <option value="REJECTED">Ditolak</option>
              <option value="RETURNED">Dikembalikan</option>
            </select>
          </div>

          <div className="bg-white border border-gray-200 rounded-lg overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 text-gray-600 text-xs border-b border-gray-200">
                  <tr>
                    <th className="px-4 py-2.5 font-medium">Aset</th>
                    <th className="px-4 py-2.5 font-medium">Tanggal</th>
                    <th className="px-4 py-2.5 font-medium">Keperluan</th>
                    <th className="px-4 py-2.5 font-medium">Status</th>
                    <th className="px-4 py-2.5 font-medium">Catatan Admin</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {loansLoading ? (
                    <tr>
                      <td colSpan={5} className="px-4 py-6 text-center text-gray-400">
                        Memuat...
                      </td>
                    </tr>
                  ) : loansPage.content.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="px-4 py-6 text-center text-gray-400">
                        Belum ada riwayat pengajuan.
                      </td>
                    </tr>
                  ) : (
                    loansPage.content.map((loan) => (
                      <tr key={loan.id}>
                        <td className="px-4 py-3">
                          <div className="text-gray-900">{loan.assetName}</div>
                          <div className="text-xs font-mono text-gray-500">{loan.assetCode}</div>
                        </td>
                        <td className="px-4 py-3 whitespace-nowrap text-gray-700">
                          {loan.borrowDate} s/d {loan.returnDate}
                        </td>
                        <td className="px-4 py-3 text-gray-600 max-w-xs">{loan.purpose}</td>
                        <td className="px-4 py-3">
                          <LoanStatusBadge status={loan.status} />
                        </td>
                        <td className="px-4 py-3 text-gray-600 max-w-xs">
                          {loan.adminNote || '-'}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
            <Pagination
              page={loansPage.page}
              totalPages={loansPage.totalPages}
              totalElements={loansPage.totalElements}
              onPageChange={setLoanPageNum}
            />
          </div>
        </section>
      </main>

      {/* Modal Ajukan Peminjaman */}
      <Modal
        isOpen={Boolean(selectedAsset)}
        onClose={() => setSelectedAsset(null)}
        title="Ajukan Peminjaman"
      >
        {formError && (
          <div className="mb-4 px-3 py-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded">
            {formError}
          </div>
        )}

        {selectedAsset && (
          <div className="mb-4 text-xs text-gray-600 bg-gray-50 border border-gray-200 rounded p-3">
            <div className="font-medium text-gray-900 text-sm">{selectedAsset.name}</div>
            <div>
              {selectedAsset.assetCode} — {selectedAsset.category}
            </div>
          </div>
        )}

        <form onSubmit={handleSubmitLoan} className="space-y-3.5" noValidate>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Tanggal Pinjam
              </label>
              <input
                type="date"
                value={borrowDate}
                onChange={(e) => {
                  const nextBorrow = e.target.value;
                  setBorrowDate(nextBorrow);
                  if (returnDate && returnDate < nextBorrow) {
                    setReturnDate(nextBorrow);
                  }
                }}
                className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Tanggal Kembali
              </label>
              <input
                type="date"
                min={borrowDate || undefined}
                value={returnDate}
                onChange={(e) => setReturnDate(e.target.value)}
                className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Keperluan</label>
            <textarea
              rows={3}
              value={purpose}
              onChange={(e) => setPurpose(e.target.value)}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>

          <div className="flex justify-end gap-2 pt-1">
            <button
              type="button"
              onClick={() => setSelectedAsset(null)}
              className="px-3.5 py-2 text-sm text-gray-700 border border-gray-300 rounded hover:bg-gray-100 cursor-pointer"
            >
              Batal
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="px-3.5 py-2 text-sm font-medium text-white bg-gray-900 hover:bg-gray-800 disabled:opacity-50 rounded cursor-pointer"
            >
              {submitting ? 'Mengirim...' : 'Ajukan'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
