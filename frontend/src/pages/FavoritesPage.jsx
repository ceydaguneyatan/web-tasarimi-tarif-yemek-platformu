import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';

export default function FavoritesPage() {
    const [favorites, setFavorites] = useState([]);

    useEffect(() => {
        api.get('/favorites').then((res) => setFavorites(res.data));
    }, []);

    return (
        <div>
            <h2 className="mb-4">Favori Tariflerim</h2>
            {favorites.length === 0 ? (
                <div className="alert alert-info">Henüz favori tarifin yok.</div>
            ) : (
                <div className="row g-4">
                    {favorites.map((r) => (
                        <div className="col-md-4" key={r.id}>
                            <div className="card h-100 shadow-sm border-0 p-3">
                                <h5>{r.title}</h5>
                                <p className="text-muted small">{r.categoryName} · {r.totalCalories} kcal</p>
                                <Link to={`/recipes/${r.id}`} className="btn btn-outline-success btn-sm mt-auto">
                                    Tarife Git
                                </Link>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}