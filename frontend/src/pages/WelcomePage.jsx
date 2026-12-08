import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function WelcomePage() {
    const [isRegisterMode, setIsRegisterMode] = useState(false);
    const [username, setUsername] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const { login, register } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');
        try {
            if (isRegisterMode) {
                await register(username, email, password);
                setSuccess('Kayıt başarılı! Şimdi giriş yapabilirsiniz.');
                setIsRegisterMode(false);
                setPassword('');
            } else {
                await login(username, password);
                navigate('/recipes');
            }
        } catch (err) {
            setError(err.response?.data?.message || 'İşlem başarısız oldu.');
        }
    };

    return (
        <div className="container-fluid p-0 min-vh-100">
            <div className="row g-0 min-vh-100">
                {/* Sol Taraf: Fotoğraf + Platform Tanıtımı */}
                <div
                    className="col-lg-7 position-relative d-flex flex-column justify-content-between p-4 p-md-5 text-white"
                    style={{
                        backgroundImage:
                            "linear-gradient(to right, rgba(20, 16, 12, 0.68), rgba(20, 16, 12, 0.45)), url('https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=1400&q=80')",
                        backgroundSize: 'cover',
                        backgroundPosition: 'center',
                        minHeight: '380px',
                    }}
                >
                    <div>
                        <span className="fs-5 fw-semibold tracking-tight">Tarif &amp; Yemek Planı</span>
                    </div>

                    <div className="my-auto py-4" style={{ maxWidth: '520px' }}>
                        <h1 className="display-5 fw-bold mb-3" style={{ lineHeight: 1.15 }}>
                            Mutfağını planla,
                            <br />
                            tariflerini paylaş.
                        </h1>
                        <p className="lead fs-6 text-white-50 mb-4" style={{ color: 'rgba(255,255,255,0.85)' }}>
                            Sevdiğin tarifleri kaydet, Spoonacular ile besin değerlerini gör ve haftalık
                            yemek planından tek tıkla alışveriş listeni oluştur.
                        </p>
                        <Link
                            to="/recipes"
                            className="text-white text-decoration-none border-bottom border-white pb-1 small fw-medium"
                        >
                            Giriş yapmadan tariflere göz at &rarr;
                        </Link>
                    </div>

                    <div className="small" style={{ color: 'rgba(255,255,255,0.65)' }}>
                        Günlük tarifler · Haftalık planlama · Akıllı alışveriş listesi
                    </div>
                </div>

                {/* Sağ Taraf: Sade Giriş / Kayıt Paneli */}
                <div
                    className="col-lg-5 d-flex align-items-center justify-content-center p-4 p-md-5 text-white"
                    style={{ backgroundColor: '#261e19' }}
                >
                    <div className="w-100" style={{ maxWidth: '360px' }}>
                        <h2 className="fw-normal mb-4">
                            {isRegisterMode ? 'Hesap oluştur' : 'Giriş yap'}
                        </h2>

                        {error && <div className="alert alert-danger py-2 small">{error}</div>}
                        {success && <div className="alert alert-success py-2 small">{success}</div>}

                        <form onSubmit={handleSubmit}>
                            <div className="mb-4">
                                <input
                                    type="text"
                                    className="form-control minimal-input"
                                    placeholder={isRegisterMode ? 'Kullanıcı adı' : 'Kullanıcı adı veya e-posta'}
                                    value={username}
                                    onChange={(e) => setUsername(e.target.value)}
                                    required
                                />
                            </div>

                            {isRegisterMode && (
                                <div className="mb-4">
                                    <input
                                        type="email"
                                        className="form-control minimal-input"
                                        placeholder="E-posta"
                                        value={email}
                                        onChange={(e) => setEmail(e.target.value)}
                                        required
                                    />
                                </div>
                            )}

                            <div className="mb-4">
                                <input
                                    type="password"
                                    className="form-control minimal-input"
                                    placeholder={isRegisterMode ? 'Şifre (en az 6 karakter)' : 'Şifre'}
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    required
                                />
                            </div>

                            <div className="d-flex align-items-center justify-content-between gap-3 mt-4">
                                <button
                                    type="submit"
                                    className="btn btn-outline-light rounded-pill px-4 py-2 small"
                                >
                                    {isRegisterMode ? 'Kayıt ol' : 'Giriş yap'} &rsaquo;
                                </button>

                                <button
                                    type="button"
                                    onClick={() => {
                                        setIsRegisterMode(!isRegisterMode);
                                        setError('');
                                        setSuccess('');
                                    }}
                                    className="btn btn-link text-white-50 text-decoration-underline small p-0"
                                >
                                    {isRegisterMode ? 'Zaten hesabın var mı?' : 'Hesabın yok mu?'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    );
}