import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../api/client';

export default function RecipeFormPage() {
    const { id } = useParams();
    const isEdit = Boolean(id);
    const navigate = useNavigate();

    const [categories, setCategories] = useState([]);
    const [title, setTitle] = useState('');
    const [description, setDescription] = useState('');
    const [instructions, setInstructions] = useState('');
    const [prepTimeMinutes, setPrepTimeMinutes] = useState(20);
    const [servings, setServings] = useState(2);
    const [categoryId, setCategoryId] = useState('');
    const [imageUrl, setImageUrl] = useState('');
    const [ingredients, setIngredients] = useState([
        { ingredientName: '', amount: 100, unit: 'gram' },
    ]);
    const [lookupInfo, setLookupInfo] = useState(null);
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        api.get('/categories').then((res) => {
            setCategories(res.data);
            if (!isEdit && res.data.length > 0) {
                setCategoryId(res.data[0].id);
            }
        });

        if (isEdit) {
            api.get(`/recipes/${id}`).then((res) => {
                const r = res.data;
                setTitle(r.title);
                setDescription(r.description || '');
                setInstructions(r.instructions);
                setPrepTimeMinutes(r.prepTimeMinutes);
                setServings(r.servings);
                setCategoryId(r.categoryId);
                setImageUrl(r.imageUrl || '');
                setIngredients(
                    r.ingredients.map((i) => ({
                        ingredientName: i.ingredientName,
                        amount: i.amount,
                        unit: i.unit,
                    }))
                );
            });
        }
    }, [id, isEdit]);

    const handleIngredientChange = (index, field, value) => {
        const updated = [...ingredients];
        updated[index][field] = value;
        setIngredients(updated);
    };

    const addIngredientRow = () => {
        setIngredients([...ingredients, { ingredientName: '', amount: 100, unit: 'gram' }]);
    };

    const removeIngredientRow = (index) => {
        setIngredients(ingredients.filter((_, i) => i !== index));
    };

    const handleLookup = async (name) => {
        if (!name.trim()) return;
        const res = await api.get('/ingredients/lookup', { params: { query: name } });
        setLookupInfo(res.data);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSaving(true);
        try {
            const payload = {
                title,
                description,
                instructions,
                prepTimeMinutes: Number(prepTimeMinutes),
                servings: Number(servings),
                categoryId: Number(categoryId),
                imageUrl,
                ingredients: ingredients.map((i) => ({
                    ingredientName: i.ingredientName,
                    amount: Number(i.amount),
                    unit: i.unit,
                })),
            };

            if (isEdit) {
                await api.put(`/recipes/${id}`, payload);
                navigate(`/recipes/${id}`);
            } else {
                const res = await api.post('/recipes', payload);
                navigate(`/recipes/${res.data.id}`);
            }
        } catch (err) {
            setError(err.response?.data?.message || 'Tarif kaydedilemedi.');
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="card shadow-sm border-0 p-4">
            <h3 className="mb-3">{isEdit ? 'Tarifi Düzenle' : 'Yeni Tarif Paylaş'}</h3>
            {error && <div className="alert alert-danger">{error}</div>}

            <form onSubmit={handleSubmit}>
                <div className="row g-3">
                    <div className="col-md-8">
                        <label className="form-label">Tarif Başlığı</label>
                        <input type="text" className="form-control" value={title} onChange={(e) => setTitle(e.target.value)} required />
                    </div>
                    <div className="col-md-4">
                        <label className="form-label">Kategori</label>
                        <select className="form-select" value={categoryId} onChange={(e) => setCategoryId(e.target.value)} required>
                            {categories.map((c) => (
                                <option key={c.id} value={c.id}>{c.name}</option>
                            ))}
                        </select>
                    </div>
                    <div className="col-md-4">
                        <label className="form-label">Hazırlık Süresi (dk)</label>
                        <input type="number" className="form-control" value={prepTimeMinutes} onChange={(e) => setPrepTimeMinutes(e.target.value)} required />
                    </div>
                    <div className="col-md-4">
                        <label className="form-label">Porsiyon</label>
                        <input type="number" className="form-control" value={servings} onChange={(e) => setServings(e.target.value)} required />
                    </div>
                    <div className="col-md-4">
                        <label className="form-label">Görsel URL (opsiyonel)</label>
                        <input type="url" className="form-control" value={imageUrl} onChange={(e) => setImageUrl(e.target.value)} />
                    </div>
                    <div className="col-12">
                        <label className="form-label">Kısa Açıklama</label>
                        <input type="text" className="form-control" value={description} onChange={(e) => setDescription(e.target.value)} />
                    </div>
                    <div className="col-12">
                        <label className="form-label">Hazırlanış Adımları</label>
                        <textarea rows="4" className="form-control" value={instructions} onChange={(e) => setInstructions(e.target.value)} required />
                    </div>
                </div>

                <hr className="my-4" />
                <div className="d-flex justify-content-between align-items-center mb-2">
                    <h5>Malzemeler</h5>
                    <button type="button" onClick={addIngredientRow} className="btn btn-outline-primary btn-sm">
                        + Malzeme Ekle
                    </button>
                </div>

                {lookupInfo && (
                    <div className="alert alert-info py-2 small">
                        <strong>{lookupInfo.name}</strong> (100g Spoonacular): {lookupInfo.caloriesPer100g} kcal · Protein: {lookupInfo.proteinPer100g}g · Karb: {lookupInfo.carbsPer100g}g · Yağ: {lookupInfo.fatPer100g}g
                    </div>
                )}

                {ingredients.map((ing, idx) => (
                    <div className="row g-2 mb-2 align-items-center" key={idx}>
                        <div className="col-md-4">
                            <input
                                type="text"
                                className="form-control"
                                placeholder="Örn: domates, yumurta"
                                value={ing.ingredientName}
                                onChange={(e) => handleIngredientChange(idx, 'ingredientName', e.target.value)}
                                required
                            />
                        </div>
                        <div className="col-md-2">
                            <input
                                type="number"
                                step="0.1"
                                className="form-control"
                                value={ing.amount}
                                onChange={(e) => handleIngredientChange(idx, 'amount', e.target.value)}
                                required
                            />
                        </div>
                        <div className="col-md-3">
                            <select className="form-select" value={ing.unit} onChange={(e) => handleIngredientChange(idx, 'unit', e.target.value)}>
                                <option value="gram">gram</option>
                                <option value="kg">kg</option>
                                <option value="adet">adet</option>
                                <option value="ml">ml</option>
                                <option value="litre">litre</option>
                                <option value="su bardağı">su bardağı</option>
                                <option value="yemek kaşığı">yemek kaşığı</option>
                                <option value="çay kaşığı">çay kaşığı</option>
                            </select>
                        </div>
                        <div className="col-md-3 d-flex gap-1">
                            <button type="button" onClick={() => handleLookup(ing.ingredientName)} className="btn btn-outline-secondary btn-sm">
                                Besin Sorgula
                            </button>
                            {ingredients.length > 1 && (
                                <button type="button" onClick={() => removeIngredientRow(idx)} className="btn btn-outline-danger btn-sm">
                                    Sil
                                </button>
                            )}
                        </div>
                    </div>
                ))}

                <button type="submit" disabled={saving} className="btn btn-success mt-3">
                    {saving ? 'Kaydediliyor (Spoonacular hesaplıyor)...' : 'Tarifi Kaydet'}
                </button>
            </form>
        </div>
    );
}