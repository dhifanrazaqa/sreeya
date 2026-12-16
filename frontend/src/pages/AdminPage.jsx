import { useCallback, useEffect, useState } from 'react';
import api, { getErrorMessage } from '../api/client';
import Modal from '../components/Modal';
import Navbar from '../components/Navbar';
import Pagination from '../components/Pagination';
import { AssetStatusBadge, LoanStatusBadge } from '../components/StatusBadge';

const INITIAL_ASSET_FORM = {
  name: '',
  assetCode: '',
  category: '',
  status: 'AVAILABLE',
};

const PAGE_SIZE = 10;

export default function AdminPage() {
  // Assets state + filters + pagination
  const [assetsPage, setAssetsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [assetsLoading, setAssetsLoading] = useState(true);
  const [assetSearch, setAssetSearch] = useState('');
  const [assetStatusFilter, setAssetStatusFilter] = useState('');
  const [assetPageNum, setAssetPageNum] = useState(0);

  // Loans state + filters + pagination
  const [loansPage, setLoansPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loansLoading, setLoansLoading] = useState(true);
  const [loanSearch, setLoanSearch] = useState('');
  const [loanStatusFilter, setLoanStatusFilter] = useState('');
  const [loanPageNum, setLoanPageNum] = useState(0);

  const [pageError, setPageError] = useState('');
  const [notice, setNotice] = useState('');

  // Asset Add/Edit Modal
  const [assetModalOpen, setAssetModalOpen] = useState(false);
  const [editingAsset, setEditingAsset] = useState(null);
  const [assetForm, setAssetForm] = useState(INITIAL_ASSET_FORM);
  const [assetFormError, setAssetFormError] = useState('');
  const [assetSubmitting, setAssetSubmitting] = useState(false);

  // Asset Delete Modal
  const [deletingAsset, setDeletingAsset] = useState(null);
  const [deleteError, setDeleteError] = useState('');
  const [deleteSubmitting, setDeleteSubmitting] = useState(false);

  // Loan Approve/Reject Modal
  const [reviewTarget, setReviewTarget] = useState(null);
  const [adminNote, setAdminNote] = useState('');
  const [reviewError, setReviewError] = useState('');
  const [reviewSubmitting, setReviewSubmitting] = useState(false);

  const [returningLoanId, setReturningLoanId] = useState(null);

  const showNotice = (msg) => {
    setNotice(msg);
    setTimeout(() => setNotice(''), 3500);
  };

  const fetchAssets = useCallback(async () => {
    setAssetsLoading(true);
    try {
      const params = { page: assetPageNum, size: PAGE_SIZE };
      if (assetSearch.trim()) params.search = assetSearch.trim();
      if (assetStatusFilter) params.status = assetStatusFilter;
      const res = await api.get('/api/admin/assets', { params });
      setAssetsPage(res.data);
    } catch (err) {
      setPageError(getErrorMessage(err, 'Gagal memuat data aset.'));
    } finally {
      setAssetsLoading(false);
    }
  }, [assetPageNum, assetSearch, assetStatusFilter]);

  const fetchLoans = useCallback(async () => {
    setLoansLoading(true);
    try {
      const params = { page: loanPageNum, size: PAGE_SIZE };
      if (loanSearch.trim()) params.search = loanSearch.trim();
      if (loanStatusFilter) params.status = loanStatusFilter;
      const res = await api.get('/api/admin/loans', { params });
      setLoansPage(res.data);
    } catch (err) {
      setPageError(getErrorMessage(err, 'Gagal memuat data pengajuan.'));
    } finally {
      setLoansLoading(false);
    }
  }, [loanPageNum, loanSearch, loanStatusFilter]);

  useEffect(() => {
    const timer = setTimeout(fetchAssets, 200);
    return () => clearTimeout(timer);
  }, [fetchAssets]);

  useEffect(() => {
    const timer = setTimeout(fetchLoans, 200);
    return () => clearTimeout(timer);
  }, [fetchLoans]);

  const openCreateAssetModal = () => {
    setEditingAsset(null);
    setAssetForm(INITIAL_ASSET_FORM);
    setAssetFormError('');
    setAssetModalOpen(true);
  };

  const openEditAssetModal = (asset) => {
    setEditingAsset(asset);
    setAssetForm({
      name: asset.name,
      assetCode: asset.assetCode,
      category: asset.category,
      status: asset.status,
    });
    setAssetFormError('');
    setAssetModalOpen(true);
  };

  const handleSaveAsset = async (e) => {
    e.preventDefault();
    setAssetFormError('');

    if (!assetForm.name.trim() || !assetForm.assetCode.trim() || !assetForm.category.trim()) {
      setAssetFormError('Nama aset, kode aset, dan kategori wajib diisi.');
      return;
    }

    setAssetSubmitting(true);
    try {
      const payload = {
        name: assetForm.name.trim(),
        assetCode: assetForm.assetCode.trim(),
        category: assetForm.category.trim(),
        status: assetForm.status,
      };
      if (editingAsset) {
        await api.put(`/api/admin/assets/${editingAsset.id}`, payload);
        showNotice('Aset berhasil diperbarui.');
      } else {
        await api.post('/api/admin/assets', payload);
        showNotice('Aset berhasil ditambahkan.');
      }
      setAssetModalOpen(false);
      await fetchAssets();
    } catch (err) {
      setAssetFormError(getErrorMessage(err, 'Gagal menyimpan aset.'));
    } finally {
      setAssetSubmitting(false);
    }
  };

  const handleConfirmDeleteAsset = async () => {
    if (!deletingAsset) return;
    setDeleteError('');
    setDeleteSubmitting(true);
    try {
      await api.delete(`/api/admin/assets/${deletingAsset.id}`);
      setDeletingAsset(null);
      showNotice('Aset berhasil dihapus.');
      await fetchAssets();
    } catch (err) {
      setDeleteError(getErrorMessage(err, 'Gagal menghapus aset.'));
    } finally {
      setDeleteSubmitting(false);
    }
  };

  const openReviewModal = (loan, action) => {
    setReviewTarget({ loan, action });
    setAdminNote('');
    setReviewError('');
  };

  const handleSubmitReview = async (e) => {
    e.preventDefault();
    if (!reviewTarget) return;
    setReviewError('');

    if (reviewTarget.action === 'reject' && !adminNote.trim()) {
      setReviewError('Catatan wajib diisi saat menolak pengajuan.');
      return;
    }

    setReviewSubmitting(true);
    try {
      await api.patch(`/api/admin/loans/${reviewTarget.loan.id}/${reviewTarget.action}`, {
        adminNote: adminNote.trim(),
      });
      const label = reviewTarget.action === 'approve' ? 'disetujui' : 'ditolak';
      setReviewTarget(null);
      showNotice(`Pengajuan berhasil ${label}.`);
      await fetchLoans();
    } catch (err) {
      setReviewError(getErrorMessage(err, 'Gagal memproses pengajuan.'));
    } finally {
      setReviewSubmitting(false);
    }
  };

  const handleMarkReturned = async (loan) => {
    setPageError('');
    setReturningLoanId(loan.id);
    try {
      await api.patch(`/api/admin/loans/${loan.id}/return`);
      showNotice(`Aset "${loan.assetName}" ditandai sudah dikembalikan.`);
      await fetchLoans();
    } catch (err) {
      setPageError(getErrorMessage(err, 'Gagal memperbarui status pengembalian.'));
    } finally {
      setReturningLoanId(null);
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

        {/* Tabel Aset */}
        <section>
          <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
            <h2 className="text-base font-semibold text-gray-900">Daftar Aset</h2>
            <div className="flex flex-wrap items-center gap-2">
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
              <select
                value={assetStatusFilter}
                onChange={(e) => {
                  setAssetStatusFilter(e.target.value);
                  setAssetPageNum(0);
                }}
                className="px-3 py-1.5 text-sm bg-white border border-gray-300 rounded focus:outline-none focus:border-gray-900"
              >
                <option value="">Semua Status</option>
                <option value="AVAILABLE">Tersedia</option>
                <option value="UNAVAILABLE">Tidak Tersedia</option>
              </select>
              <button
                type="button"
                onClick={openCreateAssetModal}
                className="px-3 py-1.5 text-sm font-medium text-white bg-gray-900 hover:bg-gray-800 rounded cursor-pointer"
              >
                + Tambah Aset
              </button>
            </div>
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
                        Tidak ada aset ditemukan.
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
                        <td className="px-4 py-3 text-right whitespace-nowrap space-x-3">
                          <button
                            type="button"
                            onClick={() => openEditAssetModal(asset)}
                            className="text-xs font-medium text-gray-700 hover:text-gray-900 underline cursor-pointer"
                          >
                            Ubah
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              setDeletingAsset(asset);
                              setDeleteError('');
                            }}
                            className="text-xs font-medium text-red-600 hover:text-red-800 underline cursor-pointer"
                          >
                            Hapus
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

        {/* Tabel Semua Pengajuan */}
        <section>
          <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
            <h2 className="text-base font-semibold text-gray-900">Pengajuan Peminjaman</h2>
            <div className="flex flex-wrap items-center gap-2">
              <input
                type="text"
                value={loanSearch}
                onChange={(e) => {
                  setLoanSearch(e.target.value);
                  setLoanPageNum(0);
                }}
                placeholder="Cari peminjam atau aset..."
                className="px-3 py-1.5 text-sm bg-white border border-gray-300 rounded focus:outline-none focus:border-gray-900"
              />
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
          </div>

          <div className="bg-white border border-gray-200 rounded-lg overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 text-gray-600 text-xs border-b border-gray-200">
                  <tr>
                    <th className="px-4 py-2.5 font-medium">Peminjam</th>
                    <th className="px-4 py-2.5 font-medium">Aset</th>
                    <th className="px-4 py-2.5 font-medium">Tanggal</th>
                    <th className="px-4 py-2.5 font-medium">Keperluan</th>
                    <th className="px-4 py-2.5 font-medium">Status</th>
                    <th className="px-4 py-2.5 font-medium">Catatan</th>
                    <th className="px-4 py-2.5 font-medium text-right">Aksi</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {loansLoading ? (
                    <tr>
                      <td colSpan={7} className="px-4 py-6 text-center text-gray-400">
                        Memuat...
                      </td>
                    </tr>
                  ) : loansPage.content.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="px-4 py-6 text-center text-gray-400">
                        Tidak ada pengajuan peminjaman.
                      </td>
                    </tr>
                  ) : (
                    loansPage.content.map((loan) => (
                      <tr key={loan.id}>
                        <td className="px-4 py-3 text-gray-900">{loan.borrowerName}</td>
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
                        <td className="px-4 py-3 text-right whitespace-nowrap">
                          {loan.status === 'PENDING' && (
                            <div className="inline-flex gap-2">
                              <button
                                type="button"
                                onClick={() => openReviewModal(loan, 'approve')}
                                className="px-2.5 py-1 text-xs font-medium text-white bg-green-600 hover:bg-green-700 rounded cursor-pointer"
                              >
                                Setujui
                              </button>
                              <button
                                type="button"
                                onClick={() => openReviewModal(loan, 'reject')}
                                className="px-2.5 py-1 text-xs font-medium text-white bg-red-600 hover:bg-red-700 rounded cursor-pointer"
                              >
                                Tolak
                              </button>
                            </div>
                          )}
                          {loan.status === 'APPROVED' && (
                            <button
                              type="button"
                              disabled={returningLoanId === loan.id}
                              onClick={() => handleMarkReturned(loan)}
                              className="px-2.5 py-1 text-xs font-medium text-gray-700 border border-gray-300 hover:bg-gray-100 disabled:opacity-50 rounded cursor-pointer"
                            >
                              {returningLoanId === loan.id ? 'Memproses...' : 'Dikembalikan'}
                            </button>
                          )}
                          {(loan.status === 'REJECTED' || loan.status === 'RETURNED') && (
                            <span className="text-xs text-gray-400">-</span>
                          )}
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

      {/* Modal Tambah / Ubah Aset */}
      <Modal
        isOpen={assetModalOpen}
        onClose={() => setAssetModalOpen(false)}
        title={editingAsset ? 'Ubah Aset' : 'Tambah Aset'}
      >
        {assetFormError && (
          <div className="mb-4 px-3 py-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded">
            {assetFormError}
          </div>
        )}
        <form onSubmit={handleSaveAsset} className="space-y-3.5" noValidate>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Nama Aset</label>
            <input
              type="text"
              value={assetForm.name}
              onChange={(e) => setAssetForm({ ...assetForm, name: e.target.value })}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Kode Aset</label>
            <input
              type="text"
              value={assetForm.assetCode}
              onChange={(e) => setAssetForm({ ...assetForm, assetCode: e.target.value })}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Kategori</label>
            <input
              type="text"
              value={assetForm.category}
              onChange={(e) => setAssetForm({ ...assetForm, category: e.target.value })}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Status Ketersediaan
            </label>
            <select
              value={assetForm.status}
              onChange={(e) => setAssetForm({ ...assetForm, status: e.target.value })}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded bg-white focus:outline-none focus:border-gray-900"
            >
              <option value="AVAILABLE">Tersedia</option>
              <option value="UNAVAILABLE">Tidak Tersedia</option>
            </select>
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={() => setAssetModalOpen(false)}
              className="px-3.5 py-2 text-sm text-gray-700 border border-gray-300 rounded hover:bg-gray-100 cursor-pointer"
            >
              Batal
            </button>
            <button
              type="submit"
              disabled={assetSubmitting}
              className="px-3.5 py-2 text-sm font-medium text-white bg-gray-900 hover:bg-gray-800 disabled:opacity-50 rounded cursor-pointer"
            >
              {assetSubmitting ? 'Menyimpan...' : 'Simpan'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Modal Hapus Aset */}
      <Modal
        isOpen={Boolean(deletingAsset)}
        onClose={() => setDeletingAsset(null)}
        title="Hapus Aset"
      >
        {deleteError && (
          <div className="mb-4 px-3 py-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded">
            {deleteError}
          </div>
        )}
        <p className="text-sm text-gray-600">
          Hapus aset <span className="font-medium text-gray-900">{deletingAsset?.name}</span> (
          {deletingAsset?.assetCode})?
        </p>
        <div className="flex justify-end gap-2 mt-5">
          <button
            type="button"
            onClick={() => setDeletingAsset(null)}
            className="px-3.5 py-2 text-sm text-gray-700 border border-gray-300 rounded hover:bg-gray-100 cursor-pointer"
          >
            Batal
          </button>
          <button
            type="button"
            disabled={deleteSubmitting}
            onClick={handleConfirmDeleteAsset}
            className="px-3.5 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:opacity-50 rounded cursor-pointer"
          >
            {deleteSubmitting ? 'Menghapus...' : 'Hapus'}
          </button>
        </div>
      </Modal>

      {/* Modal Setujui / Tolak */}
      <Modal
        isOpen={Boolean(reviewTarget)}
        onClose={() => setReviewTarget(null)}
        title={reviewTarget?.action === 'approve' ? 'Setujui Pengajuan' : 'Tolak Pengajuan'}
      >
        {reviewError && (
          <div className="mb-4 px-3 py-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded">
            {reviewError}
          </div>
        )}
        {reviewTarget && (
          <div className="mb-4 text-xs text-gray-600 bg-gray-50 border border-gray-200 rounded p-3 space-y-1">
            <div>
              <span className="font-medium text-gray-800">Peminjam:</span>{' '}
              {reviewTarget.loan.borrowerName}
            </div>
            <div>
              <span className="font-medium text-gray-800">Aset:</span> {reviewTarget.loan.assetName}{' '}
              ({reviewTarget.loan.assetCode})
            </div>
            <div>
              <span className="font-medium text-gray-800">Tanggal:</span>{' '}
              {reviewTarget.loan.borrowDate} s/d {reviewTarget.loan.returnDate}
            </div>
          </div>
        )}
        <form onSubmit={handleSubmitReview} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Catatan {reviewTarget?.action === 'reject' ? '(wajib)' : '(opsional)'}
            </label>
            <textarea
              rows={3}
              value={adminNote}
              onChange={(e) => setAdminNote(e.target.value)}
              className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:outline-none focus:border-gray-900"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setReviewTarget(null)}
              className="px-3.5 py-2 text-sm text-gray-700 border border-gray-300 rounded hover:bg-gray-100 cursor-pointer"
            >
              Batal
            </button>
            <button
              type="submit"
              disabled={reviewSubmitting}
              className={`px-3.5 py-2 text-sm font-medium text-white disabled:opacity-50 rounded cursor-pointer ${
                reviewTarget?.action === 'approve'
                  ? 'bg-green-600 hover:bg-green-700'
                  : 'bg-red-600 hover:bg-red-700'
              }`}
            >
              {reviewSubmitting
                ? 'Memproses...'
                : reviewTarget?.action === 'approve'
                ? 'Setujui'
                : 'Tolak'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
