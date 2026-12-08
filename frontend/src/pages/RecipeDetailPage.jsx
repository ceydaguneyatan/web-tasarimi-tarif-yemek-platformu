import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function RecipeDetailPage() {
    const { id } = useParams();
    const { user } = useAuth();
    const navigate = useNavigate();

    const [recipe, setRecipe] = useState(null);
    const [targetServings, setTargetServings] = useState(1);
    const [reviews, setReviews] = useState([]);
    const [isFavorited, setIsFavorited] = useState(false);
    const [rating, setRating] = useState(5);
    const [comment, setComment] = useState('');
    const [error, setError] = useState('');

    const loadData = async () => {
        try {
            const [recRes, revRes] = await Promise.all([
                api.get(`/recipes/${id}`),
                api.get(`/recipes/${id}/reviews`),
            ]);
            setRecipe(recRes.data);
            setTargetServings(recRes.data.servings || 1);
            setReviews(revRes.data);

            if (user) {
                const favRes = await api.get('/favorites');
                setIsFavorited(favRes.data.some((f) => String(f.id) === String(id)));
            }
        } catch {
            setError('Tarif yüklenemedi.');
        }
    };

    useEffect(() => {
        loadData();
    }, [id, user]);

    const handleToggleFavorite = async () => {
        const res = await api.post(`/favorites/${id}`);
        setIsFavorited(res.data.favorited);
        loadData();
    };

    const handleDeleteRecipe = async () => {
        if (!window.confirm('Bu tarifi silmek istediğine emin misin?')) return;
        await api.delete(`/recipes/${id}`);
        navigate('/recipes');
    };

    const handleAddReview = async (e) => {
        e.preventDefault();
        await api.post(`/recipes/${id}/reviews`, { rating: Number(rating), comment });
        setComment('');
        loadData();
    };

    const handleDeleteReview = async (reviewId) => {
        await api.delete(`/recipes/reviews/${reviewId}`);
        loadData();
    };

    if (error) return <div className="alert alert-danger">{error}</div>;
    if (!recipe) return <p>Yükleniyor...</p>;

    const canEditOrDelete = user && (user.username === recipe.authorUsername || user.role === 'ADMIN');
    const baseServings = recipe.servings || 1;
    const scale = targetServings / baseServings;
    const round1 = (val) => Math.round((val || 0) * scale * 10) / 10;
    const perServingCalories = Math.round(((recipe.totalCalories || 0) / baseServings) * 10) / 10;

    return (
        <div className="row g-4">
            <div className="col-lg-8">
                <div className="card shadow-sm border-0 p-4 mb-4">
                    <img
                        src={recipe.imageUrl || 'https://placehold.co/800x400?text=Tarif+Gorseli'}
                        alt={recipe.title}
                        className="img-fluid rounded mb-3"
                        style={{ maxHeight: '360px', objectFit: 'cover' }}
                    />
                    <div className="d-flex justify-content-between align-items-start flex-wrap gap-2">
                        <div>
                            <span className="badge bg-success mb-2">{recipe.categoryName}</span>
                            <h2>{recipe.title}</h2>
                            <p className="text-muted small">
                                Yazar: <strong>{recipe.authorUsername}</strong> · {recipe.prepTimeMinutes} dk · {baseServings} kişilik
                            </p>
                        </div>
                        <div className="d-flex gap-2">
                            {user && (
                                <button
                                    onClick={handleToggleFavorite}
                                    className={`btn btn-sm ${isFavorited ? 'btn-danger' : 'btn-outline-danger'}`}
                                >
                                    {isFavorited ? 'Favorilerde' : 'Favorile'} ({recipe.favoriteCount})
                                </button>
                            )}
                            {canEditOrDelete && (
                                <>
                                    <Link to={`/recipes/${id}/edit`} className="btn btn-outline-primary btn-sm">Düzenle</Link>
                                    <button onClick={handleDeleteRecipe} className="btn btn-outline-dark btn-sm">Sil</button>
                                </>
                            )}
                        </div>
                    </div>

                    <p className="mt-3">{recipe.description}</p>
                    <hr />
                    <h5>Hazırlanışı</h5>
                    <p style={{ whiteSpace: 'pre-line' }}>{recipe.instructions}</p>
                </div>

                <div className="card shadow-sm border-0 p-4">
                    <h5>Yorumlar ve Puanlar ({reviews.length})</h5>
                    {user && (
                        <form onSubmit={handleAddReview} className="my-3">
                            <div className="row g-2">
                                <div className="col-md-3">
                                    <select className="form-select" value={rating} onChange={(e) => setRating(e.target.value)}>
                                        <option value="5">5 Yıldız</option>
                                        <option value="4">4 Yıldız</option>
                                        <option value="3">3 Yıldız</option>
                                        <option value="2">2 Yıldız</option>
                                        <option value="1">1 Yıldız</option>
                                    </select>
                                </div>
                                <div className="col-md-7">
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="Yorumunuzu yazın..."
                                        value={comment}
                                        onChange={(e) => setComment(e.target.value)}
                                        required
                                    />
                                </div>
                                <div className="col-md-2">
                                    <button type="submit" className="btn btn-success w-100">Gönder</button>
                                </div>
                            </div>
                        </form>
                    )}

                    {reviews.map((rev) => (
                        <div key={rev.id} className="border-top py-3 d-flex justify-content-between align-items-start">
                            <div>
                                <strong>{rev.username}</strong> · <span className="text-warning">{rev.rating}/5</span>
                                <p className="mb-0 mt-1">{rev.comment}</p>
                            </div>
                            {user && (user.username === rev.username || user.role === 'ADMIN') && (
                                <button onClick={() => handleDeleteReview(rev.id)} className="btn btn-sm btn-outline-danger">
                                    Sil
                                </button>
                            )}
                        </div>
                    ))}
                </div>
            </div>

            <div className="col-lg-4">
                <div className="card shadow-sm border-0 p-4 mb-4">
                    <div className="d-flex justify-content-between align-items-center">
                        <h5 className="mb-0">Besin Değerleri</h5>
                        <span className="badge bg-info">1 porsiyon: {perServingCalories} kcal</span>
                    </div>
                    <p className="text-muted small mt-1">
                        {targetServings} kişilik toplam (Spoonacular API)
                    </p>
                    <ul className="list-group list-group-flush">
                        <li className="list-group-item d-flex justify-content-between">
                            <span>Kalori</span><strong>{round1(recipe.totalCalories)} kcal</strong>
                        </li>
                        <li className="list-group-item d-flex justify-content-between">
                            <span>Protein</span><strong>{round1(recipe.totalProtein)} g</strong>
                        </li>
                        <li className="list-group-item d-flex justify-content-between">
                            <span>Karbonhidrat</span><strong>{round1(recipe.totalCarbs)} g</strong>
                        </li>
                        <li className="list-group-item d-flex justify-content-between">
                            <span>Yağ</span><strong>{round1(recipe.totalFat)} g</strong>
                        </li>
                    </ul>
                </div>

                <div className="card shadow-sm border-0 p-4">
                    <div className="d-flex justify-content-between align-items-center mb-2">
                        <h5 className="mb-0">Malzemeler</h5>
                        <div className="d-flex align-items-center gap-2">
                            <button
                                type="button"
                                className="btn btn-sm btn-outline-dark px-2 py-0"
                                onClick={() => setTargetServings((s) => Math.max(1, s - 1))}
                            >
                                -
                            </button>
                            <span className="small fw-semibold">{targetServings} kişilik</span>
                            <button
                                type="button"
                                className="btn btn-sm btn-outline-dark px-2 py-0"
                                onClick={() => setTargetServings((s) => s + 1)}
                            >
                                +
                            </button>
                        </div>
                    </div>

                    <ul className="list-group list-group-flush mt-2">
                        {recipe.ingredients.map((ing) => (
                            <li key={ing.id} className="list-group-item d-flex justify-content-between align-items-center">
                                <span>{round1(ing.amount)} {ing.unit} {ing.ingredientName}</span>
                                <small className="text-muted">
                                    {round1(ing.estimateCalories ?? ing.estimatedCalories)} kcal
                                </small>
                            </li>
                        ))}
                    </ul>
                </div>
            </div>
        </div>
    );
}