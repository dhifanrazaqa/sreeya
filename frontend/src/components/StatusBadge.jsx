const ASSET_STATUS = {
  AVAILABLE: { label: 'Tersedia', cls: 'bg-green-50 text-green-700' },
  UNAVAILABLE: { label: 'Tidak Tersedia', cls: 'bg-gray-100 text-gray-600' },
};

export function AssetStatusBadge({ status }) {
  const item = ASSET_STATUS[status] || { label: status, cls: 'bg-gray-100 text-gray-600' };
  return (
    <span className={`inline-block px-2 py-0.5 text-xs font-medium rounded ${item.cls}`}>
      {item.label}
    </span>
  );
}
