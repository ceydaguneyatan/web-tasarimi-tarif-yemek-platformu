import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/client';

const MEAL_TYPE_LABELS = {
    KAHVALTI: 'Kahvaltı',
    OGLE: 'Öğle',
    AKSAM: 'Akşam',
    ARA_OGUN: 'Ara Öğün',
};

function getTodayStr() {
    const now = new Date();
    const y = now.getFullYear();
    const m = String(now.getMonth() + 1).padStart(2, '0');
    const d = String(now.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
}

function getWeekDays(startDateStr) {
    if (!startDateStr) return [];
    const [y, m, d] = startDateStr.split('-').map(Number);
    const days = [];
    for (let i = 0; i < 7; i++) {
        const dt = new Date(y, m - 1, d + i);
        const iso = `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}`;
        const label = dt.toLocaleDateString('tr-TR', {
            weekday: 'long',
            day: 'numeric',
            month: 'short',
        });
        days.push({ iso, label });
    }
    return days;
}

export default function MealPlansPage() {
    const navigate = useNavigate();
    const [plans, setPlans] = useState([]);
    const [recipes, setRecipes] = useState([]);
    const [selectedPlanId, setSelectedPlanId] = useState(null);

    // Yeni plan formu
    const [title, setTitle] = useState('');
    const [weekStartDate, setWeekStartDate] = useState(getTodayStr());

    // Plana öğün ekleme formu
    const [recipeId, setRecipeId] = useState('');
    const [plannedDate, setPlannedDate] = useState(getTodayStr());
    const [mealType, setMealType] = useState('AKSAM');

    const [message, setMessage] = useState('');
    const [error, setError] = useState('');

    const loadData = async () => {
        const [plansRes, recipesRes] = await Promise.all([
            api.get('/meal-plans'),
            api.get('/recipes'),
        ]);
        setPlans(plansRes.data);
        setRecipes(recipesRes.data);

        if (plansRes.data.length > 0) {
            setSelectedPlanId((prev) =>
                plansRes.data.some((p) => p.id === prev) ? prev : plansRes.data[0].id
            );
        } else {
            setSelectedPlanId(null);
        }

        if (recipesRes.data.length > 0 && !recipeId) {
            setRecipeId(recipesRes.data[0].id);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    const selectedPlan = plans.find((p) => p.id === selectedPlanId) || null;

    useEffect(() => {
        if (selectedPlan) {
            setPlannedDate(selectedPlan.weekStartDate);
        }
    }, [selectedPlanId]);

    const handleCreatePlan = async (e) => {
        e.preventDefault();
        setError('');
        setMessage('');
        try {
            const res = await api.post('/meal-plans', { title, weekStartDate });
            setTitle('');
            setSelectedPlanId(res.data.id);
            setMessage('Yeni haftalık yemek planı oluşturuldu.');
            await loadData();
        } catch (err) {
            setError(err.response?.data?.message || 'Plan oluşturulamadı.');
        }
    };

    const handleDeletePlan = async (planId) => {
        if (!window.confirm('Bu yemek planını silmek istediğine emin misin?')) return;
        await api.delete(`/meal-plans/${planId}`);
        setMessage('Yemek planı silindi.');
        await loadData();
    };

    const handleAddItem = async (e) => {
        e.preventDefault();
        if (!selectedPlan) return;
        setError('');
        setMessage('');
        try {
            await api.post(`/meal-plans/${selectedPlan.id}/items`, {
                recipeId: Number(recipeId),
                plannedDate,
                mealType,
            });
            setMessage('Tarif plana eklendi.');
            await loadData();
        } catch (err) {
            setError(err.response?.data?.message || 'Öğün eklenemedi.');
        }
    };

    const handleRemoveItem = async (itemId) => {
        await api.delete(`/meal-plans/items/${itemId}`);
        await loadData();
    };

    const handleGenerateShoppingList = async () => {
        if (!selectedPlan) return;
        await api.post(`/shopping-list/generate/${selectedPlan.id}`);
        navigate('/shopping-list');
    };

    const weekDays = selectedPlan ? getWeekDays(selectedPlan.weekStartDate) : [];
    const weekIsoSet = new Set(weekDays.map((d) => d.iso));
    const extraItems = selectedPlan
        ? selectedPlan.items.filter((i) => !weekIsoSet.has(i.plannedDate))
        : [];

    return (
        <div>
            <h2 className="mb-4">Haftalık Yemek Planım</h2>

            {message && <div className="alert alert-success">{message}</div>}
            {error && <div className="alert alert-danger">{error}</div>}

            {/* Yeni Plan Oluşturma Kartı */}
            <div className="card shadow-sm border-0 p-4 mb-4">
                <h5 className="mb-3">Yeni Haftalık Plan Oluştur</h5>
                <form onSubmit={handleCreatePlan} className="row g-2 align-items-end">
                    <div className="col-md-5">
                        <label className="form-label small">Plan Adı</label>
                        <input
                            type="text"
                            className="form-control"
                            placeholder="Örn: Aralık 2. Hafta Planım"
                            value={title}
                            onChange={(e) => setTitle(e.target.value)}
                            required
                        />
                    </div>
                    <div className="col-md-4">
                        <label className="form-label small">Hafta Başlangıç Tarihi</label>
                        <input
                            type="date"
                            className="form-control"
                            value={weekStartDate}
                            onChange={(e) => setWeekStartDate(e.target.value)}
                            required
                        />
                    </div>
                    <div className="col-md-3">
                        <button type="submit" className="btn btn-success w-100">Plan Oluştur</button>
                    </div>
                </form>
            </div>

            {/* Plan Seçim Sekmeleri */}
            {plans.length === 0 ? (
                <div className="alert alert-info">Henüz bir yemek planın yok. Yukarıdan hemen oluşturabilirsin!</div>
            ) : (
                <>
                    <div className="d-flex flex-wrap gap-2 mb-3">
                        {plans.map((p) => (
                            <button
                                key={p.id}
                                className={`btn btn-sm ${p.id === selectedPlan?.id ? 'btn-dark' : 'btn-outline-dark'}`}
                                onClick={() => setSelectedPlanId(p.id)}
                            >
                                {p.title} ({p.weekStartDate})
                            </button>
                        ))}
                    </div>

                    {selectedPlan && (
                        <div className="card shadow-sm border-0 p-4">
                            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                                <div>
                                    <h4 className="mb-1">{selectedPlan.title}</h4>
                                    <span className="badge bg-secondary me-2">Başlangıç: {selectedPlan.weekStartDate}</span>
                                    <span className="badge bg-success">Haftalık Toplam: {selectedPlan.totalWeeklyCalories} kcal</span>
                                </div>
                                <div className="d-flex gap-2">
                                    <button onClick={handleGenerateShoppingList} className="btn btn-primary btn-sm">
                                        Alışveriş Listesi Oluştur
                                    </button>
                                    <button onClick={() => handleDeletePlan(selectedPlan.id)} className="btn btn-outline-danger btn-sm">
                                        Planı Sil
                                    </button>
                                </div>
                            </div>

                            {/* Plana Öğün Ekleme Formu */}
                            {recipes.length === 0 ? (
                                <div className="alert alert-warning">
                                    Plana eklemek için önce <Link to="/recipes/new">bir tarif paylaşmalısın</Link>.
                                </div>
                            ) : (
                                <form onSubmit={handleAddItem} className="row g-2 align-items-end bg-light p-3 rounded mb-4">
                                    <div className="col-md-4">
                                        <label className="form-label small">Tarif</label>
                                        <select className="form-select" value={recipeId} onChange={(e) => setRecipeId(e.target.value)}>
                                            {recipes.map((r) => (
                                                <option key={r.id} value={r.id}>
                                                    {r.title} ({r.totalCalories} kcal)
                                                </option>
                                            ))}
                                        </select>
                                    </div>
                                    <div className="col-md-3">
                                        <label className="form-label small">Tarih</label>
                                        <input
                                            type="date"
                                            className="form-control"
                                            value={plannedDate}
                                            onChange={(e) => setPlannedDate(e.target.value)}
                                            required
                                        />
                                    </div>
                                    <div className="col-md-3">
                                        <label className="form-label small">Öğün</label>
                                        <select className="form-select" value={mealType} onChange={(e) => setMealType(e.target.value)}>
                                            {Object.entries(MEAL_TYPE_LABELS).map(([key, label]) => (
                                                <option key={key} value={key}>{label}</option>
                                            ))}
                                        </select>
                                    </div>
                                    <div className="col-md-2">
                                        <button type="submit" className="btn btn-success w-100">+ Ekle</button>
                                    </div>
                                </form>
                            )}

                            {/* 7 Günlük Takvim Görünümü */}
                            <div className="row g-3">
                                {weekDays.map((day) => {
                                    const dayItems = selectedPlan.items.filter((i) => i.plannedDate === day.iso);
                                    const dayCalories = Math.round(
                                        dayItems.reduce((sum, i) => sum + (i.recipeCalories || 0), 0)
                                    );
                                    return (
                                        <div className="col-md-6 col-lg-4" key={day.iso}>
                                            <div className="border rounded p-3 h-100 bg-white">
                                                <h6 className="border-bottom pb-2 mb-2 d-flex justify-content-between align-items-center">
                                                    <span className="text-capitalize">{day.label}</span>
                                                    {dayCalories > 0 && <small className="text-muted fw-normal">{dayCalories} kcal</small>}
                                                </h6>
                                                {dayItems.length === 0 ? (
                                                    <small className="text-muted">Öğün eklenmemiş.</small>
                                                ) : (
                                                    dayItems.map((item) => (
                                                        <div key={item.id} className="d-flex justify-content-between align-items-center border-bottom py-2">
                                                            <div>
                                <span className="badge bg-light text-dark border me-1">
                                  {MEAL_TYPE_LABELS[item.mealType]}
                                </span>
                                                                <Link to={`/recipes/${item.recipeId}`} className="text-decoration-none fw-semibold">
                                                                    {item.recipeTitle}
                                                                </Link>
                                                                <div className="small text-muted">{item.recipeCalories} kcal</div>
                                                            </div>
                                                            <button
                                                                onClick={() => handleRemoveItem(item.id)}
                                                                className="btn btn-sm btn-outline-danger"
                                                                title="Plandan çıkar"
                                                            >
                                                                &times;
                                                            </button>
                                                        </div>
                                                    ))
                                                )}
                                            </div>
                                        </div>
                                    );
                                })}
                            </div>

                            {extraItems.length > 0 && (
                                <div className="mt-4">
                                    <h6>Diğer Tarihlere Eklenen Öğünler</h6>
                                    {extraItems.map((item) => (
                                        <div key={item.id} className="d-flex justify-content-between align-items-center border-top py-2">
                      <span>
                        {item.plannedDate} · {MEAL_TYPE_LABELS[item.mealType]} —{' '}
                          <Link to={`/recipes/${item.recipeId}`}>{item.recipeTitle}</Link>
                      </span>
                                            <button onClick={() => handleRemoveItem(item.id)} className="btn btn-sm btn-outline-danger">
                                                Sil
                                            </button>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    )}
                </>
            )}
        </div>
    );
}