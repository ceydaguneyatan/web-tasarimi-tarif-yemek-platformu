import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = async () => {
        await logout();
        navigate('/');
    };

    return (
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm mb-4">
            <div className="container">
                <Link className="navbar-brand fw-bold" to="/recipes">
                    Tarif &amp; Yemek Planı
                </Link>

                <button
                    className="navbar-toggler"
                    type="button"
                    data-bs-toggle="collapse"
                    data-bs-target="#mainNav"
                >
                    <span className="navbar-toggler-icon"></span>
                </button>

                <div className="collapse navbar-collapse" id="mainNav">
                    <ul className="navbar-nav me-auto">
                        <li className="nav-item">
                            <NavLink className="nav-link" to="/recipes">Tarifler</NavLink>
                        </li>
                        {user && (
                            <>
                                <li className="nav-item">
                                    <NavLink className="nav-link" to="/recipes/new">Tarif Paylaş</NavLink>
                                </li>
                                <li className="nav-item">
                                    <NavLink className="nav-link" to="/favorites">Favorilerim</NavLink>
                                </li>
                                <li className="nav-item">
                                    <NavLink className="nav-link" to="/meal-plans">Haftalık Plan</NavLink>
                                </li>
                                <li className="nav-item">
                                    <NavLink className="nav-link" to="/shopping-list">Alışveriş Listesi</NavLink>
                                </li>
                            </>
                        )}
                    </ul>

                    <div className="d-flex align-items-center gap-2">
                        {user ? (
                            <>
                <span className="text-light small me-2">
                  Merhaba, <strong>{user.username}</strong>
                </span>
                                {user.role === 'ADMIN' && (
                                    <a
                                        href={window.location.hostname === 'localhost' ? 'http://localhost:8080/admin' : '/admin'}
                                        className="btn btn-warning btn-sm"
                                    >
                                        Admin Paneli
                                    </a>
                                )}
                                <button onClick={handleLogout} className="btn btn-outline-light btn-sm">
                                    Çıkış
                                </button>
                            </>
                        ) : (
                            <>
                                <Link to="/" className="btn btn-outline-light btn-sm">Giriş Yap</Link>
                                <Link to="/register" className="btn btn-success btn-sm">Kayıt Ol</Link>
                            </>
                        )}
                    </div>
                </div>
            </div>
        </nav>
    );
}