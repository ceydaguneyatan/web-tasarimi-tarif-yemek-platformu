import { useEffect, useRef, useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const [menuOpen, setMenuOpen] = useState(false);
    const menuRef = useRef(null);

    useEffect(() => {
        const handleClickOutside = (e) => {
            if (menuRef.current && !menuRef.current.contains(e.target)) {
                setMenuOpen(false);
            }
        };
        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, []);

    const handleLogout = async () => {
        setMenuOpen(false);
        await logout();
        navigate('/');
    };

    const adminUrl =
        window.location.hostname === 'localhost' ? 'http://localhost:8080/admin' : '/admin';

    const navLinkClass = ({ isActive }) =>
        `nav-link px-3 ${isActive ? 'text-white fw-semibold' : 'text-white-50'}`;

    return (
        <nav
            className="navbar navbar-expand-lg navbar-dark py-3 mb-4 border-bottom"
            style={{ backgroundColor: '#261e19', borderColor: 'rgba(255,255,255,0.08)' }}
        >
            <div className="container-fluid px-4 px-lg-5">
                {/* En Sol: Büyük Karşılama veya Marka */}
                <Link className="navbar-brand fs-5 fw-semibold m-0" to="/recipes">
                    {user ? `Merhaba, ${user.username}` : 'Tarif & Yemek Planı'}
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
                    {/* Orta: Çizgiyle Ayrılmış Menü */}
                    <ul className="navbar-nav mx-auto align-items-lg-center my-2 my-lg-0">
                        <li className="nav-item">
                            <NavLink className={navLinkClass} to="/recipes">
                                Tarifler
                            </NavLink>
                        </li>

                        {user && (
                            <>
                                <li className="d-none d-lg-block text-white-50 opacity-25">|</li>
                                <li className="nav-item">
                                    <NavLink className={navLinkClass} to="/recipes/new">
                                        Tarif Paylaş
                                    </NavLink>
                                </li>
                                <li className="d-none d-lg-block text-white-50 opacity-25">|</li>
                                <li className="nav-item">
                                    <NavLink className={navLinkClass} to="/favorites">
                                        Favorilerim
                                    </NavLink>
                                </li>
                                <li className="d-none d-lg-block text-white-50 opacity-25">|</li>
                                <li className="nav-item">
                                    <NavLink className={navLinkClass} to="/meal-plans">
                                        Haftalık Plan
                                    </NavLink>
                                </li>
                                <li className="d-none d-lg-block text-white-50 opacity-25">|</li>
                                <li className="nav-item">
                                    <NavLink className={navLinkClass} to="/shopping-list">
                                        Alışveriş Listesi
                                    </NavLink>
                                </li>
                            </>
                        )}
                    </ul>

                    {/* En Sağ: Profil İkonu ve Açılır Kart */}
                    <div className="position-relative" ref={menuRef}>
                        {user ? (
                            <>
                                <button
                                    type="button"
                                    onClick={() => setMenuOpen((prev) => !prev)}
                                    aria-label="Profil Menüsü"
                                    className="btn rounded-circle d-flex align-items-center justify-content-center p-0"
                                    style={{
                                        width: '40px',
                                        height: '40px',
                                        border: '1.5px solid #d4b886',
                                        color: '#f6f3ee',
                                        backgroundColor: 'transparent',
                                    }}
                                >
                                    <svg
                                        xmlns="http://www.w3.org/2000/svg"
                                        width="20"
                                        height="20"
                                        fill="none"
                                        viewBox="0 0 24 24"
                                        stroke="currentColor"
                                        strokeWidth="1.8"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            d="M15.75 6a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0ZM4.501 20.118a7.5 7.5 0 0 1 14.998 0A17.933 17.933 0 0 1 12 21.75c-2.676 0-5.216-.584-7.499-1.632Z"
                                        />
                                    </svg>
                                </button>

                                {menuOpen && (
                                    <div
                                        className="position-absolute end-0 mt-2 bg-white shadow-sm rounded-3 p-3"
                                        style={{
                                            width: '230px',
                                            zIndex: 1050,
                                            border: '1px solid #e6dfd5',
                                            color: '#261e19',
                                        }}
                                    >
                                        <div className="pb-2 mb-2 border-bottom" style={{ borderColor: '#eee8df' }}>
                                            <div className="fw-semibold">{user.username}</div>
                                            <div className="small text-muted text-break">{user.email}</div>
                                        </div>

                                        {user.role === 'ADMIN' && (
                                            <a
                                                href={adminUrl}
                                                className="d-block text-decoration-none py-1 small fw-medium mb-1"
                                                style={{ color: '#6b4c3b' }}
                                            >
                                                Admin Paneli (Thymeleaf)
                                            </a>
                                        )}

                                        <button
                                            type="button"
                                            onClick={handleLogout}
                                            className="btn btn-link p-0 text-decoration-none small fw-medium"
                                            style={{ color: '#b53b2e' }}
                                        >
                                            Çıkış yap
                                        </button>
                                    </div>
                                )}
                            </>
                        ) : (
                            <div className="d-flex gap-2">
                                <Link to="/" className="btn btn-outline-light btn-sm rounded-pill px-3">
                                    Giriş Yap
                                </Link>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </nav>
    );
}