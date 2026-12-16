const ASSET_STATUS = {
  AVAILABLE: { label: 'Tersedia', cls: 'bg-green-50 text-green-700' },
  UNAVAILABLE: { label: 'Tidak Tersedia', cls: 'bg-gray-100 text-gray-600' },
};

const LOAN_STATUS = {
  PENDING: { label: 'Menunggu', cls: 'bg-yellow-50 text-yellow-800' },
  APPROVED: { label: 'Disetujui', cls: 'bg-green-50 text-green-700' },
  REJECTED: { label: 'Ditolak', cls: 'bg-red-50 text-red-700' },
  RETURNED: { label: 'Dikembalikan', cls: 'bg-blue-50 text-blue-700' },
};

export function AssetStatusBadge({ status }) {
  const item = ASSET_STATUS[status] || { label: status, cls: 'bg-gray-100 text-gray-600' };
  return (
    <span className={`inline-block px-2 py-0.5 text-xs font-medium rounded ${item.cls}`}>
      {item.label}
    </span>
  );
}

export function LoanStatusBadge({ status }) {
  const item = LOAN_STATUS[status] || { label: status, cls: 'bg-gray-100 text-gray-600' };
  return (
    <span className={`inline-block px-2 py-0.5 text-xs font-medium rounded ${item.cls}`}>
      {item.label}
    </span>
  );
}
