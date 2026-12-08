import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function RecipesPage() {
    const { user } = useAuth();
    const [recipes, setRecipes] = useState([]);
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState('');
    const [search, setSearch] = useState('');
    const [onlyMine, setOnlyMine] = useState(false);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        api.get('/categories').then((res) => setCategories(res.data));
    }, []);

    useEffect(() => {
        const fetchRecipes = async () => {
            setLoading(true);
            try {
                const params = {};
                if (selectedCategory) params.categoryId = selectedCategory;
                if (search.trim()) params.search = search.trim();
                const res = await api.get('/recipes', { params });
                setRecipes(res.data);
            } finally {
                setLoading(false);
            }
        };
        fetchRecipes();
    }, [selectedCategory, search]);

    const visibleRecipes =
        onlyMine && user
            ? recipes.filter((r) => r.authorUsername === user.username)
            : recipes;

    return (
        <div>
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h2 className="mb-1">Tarifleri Keşfet</h2>
                    <p className="text-muted mb-0">Besin değerleri Spoonacular ile otomatik hesaplanır</p>
                </div>
                <div className="d-flex gap-2">
                    <input
                        type="text"
                        className="form-control"
                        placeholder="Tarif ara..."
                        value={search}
                        onChange={(e) => {
                            setSelectedCategory('');
                            setSearch(e.target.value);
                        }}
                    />
                </div>
            </div>

            <div className="d-flex flex-wrap gap-2 mb-4">
                <button
                    className={`btn btn-sm ${selectedCategory === '' ? 'btn-dark' : 'btn-outline-dark'}`}
                    onClick={() => setSelectedCategory('')}
                >
                    Tümü
                </button>
                {categories.map((cat) => (
                    <button
                        key={cat.id}
                        className={`btn btn-sm ${String(selectedCategory) === String(cat.id) ? 'btn-dark' : 'btn-outline-dark'}`}
                        onClick={() => {
                            setSearch('');
                            setSelectedCategory(cat.id);
                        }}
                    >
                        {cat.name}
                    </button>
                ))}

                {user && (
                    <button
                        className={`btn btn-sm ms-auto ${onlyMine ? 'btn-success' : 'btn-outline-success'}`}
                        onClick={() => setOnlyMine((prev) => !prev)}
                    >
                        Benim Tariflerim
                    </button>
                )}
            </div>

            {loading ? (
                <p>Tarifler yükleniyor...</p>
            ) : visibleRecipes.length === 0 ? (
                <div className="alert alert-info">
                    Henüz tarif bulunamadı. İlk tarifi sen paylaşabilirsin!
                </div>
            ) : (
                <div className="row g-4">
                    {visibleRecipes.map((recipe) => (
                        <div className="col-md-4" key={recipe.id}>
                            <div className="card h-100 shadow-sm border-0">
                                <img
                                    src={recipe.imageUrl || 'https://placehold.co/600x400?text=Tarif+Gorseli'}
                                    className="card-img-top"
                                    alt={recipe.title}
                                    style={{ height: '200px', objectFit: 'cover' }}
                                />
                                <div className="card-body d-flex flex-column">
                                    <div className="d-flex justify-content-between align-items-center mb-2">
                                        <span className="badge bg-success">{recipe.categoryName}</span>
                                        <small className="text-muted">{recipe.prepTimeMinutes} dk</small>
                                    </div>
                                    <h5 className="card-title">{recipe.title}</h5>
                                    <p className="card-text text-muted small flex-grow-1">
                                        {recipe.description || 'Açıklama girilmemiş.'}
                                    </p>
                                    <div className="d-flex justify-content-between align-items-center small text-secondary mb-3">
                                        <span>{recipe.totalCalories} kcal</span>
                                        <span>Puan: {recipe.averageRating || '-'} ({recipe.reviewCount})</span>
                                    </div>
                                    <Link to={`/recipes/${recipe.id}`} className="btn btn-outline-success btn-sm w-100">
                                        Tarifi İncele
                                    </Link>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}