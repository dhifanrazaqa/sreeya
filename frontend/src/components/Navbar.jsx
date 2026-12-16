import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="bg-white border-b border-gray-200">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between">
        <span className="font-semibold text-gray-900">Peminjaman Aset Kantor</span>

        <div className="flex items-center gap-4 text-sm">
          <span className="text-gray-600 hidden sm:inline">
            {user?.fullName}{' '}
            <span className="text-gray-400">({user?.role === 'ADMIN' ? 'Admin' : 'User'})</span>
          </span>
          <button
            type="button"
            onClick={handleLogout}
            className="px-3 py-1.5 text-sm text-gray-700 border border-gray-300 rounded hover:bg-gray-100 cursor-pointer"
          >
            Logout
          </button>
        </div>
      </div>
    </header>
  );
}
