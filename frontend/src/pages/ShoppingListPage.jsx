import { useEffect, useState } from 'react';
import api from '../api/client';

export default function ShoppingListPage() {
    const [items, setItems] = useState([]);
    const [plans, setPlans] = useState([]);
    const [selectedPlanId, setSelectedPlanId] = useState('');

    // Manuel ürün ekleme formu
    const [itemName, setItemName] = useState('');
    const [amount, setAmount] = useState(1);
    const [unit, setUnit] = useState('adet');
    const [message, setMessage] = useState('');

    const loadData = async () => {
        const [listRes, planRes] = await Promise.all([
            api.get('/shopping-list'),
            api.get('/meal-plans'),
        ]);
        setItems(listRes.data);
        setPlans(planRes.data);
        if (planRes.data.length > 0 && !selectedPlanId) {
            setSelectedPlanId(planRes.data[0].id);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleGenerate = async () => {
        if (!selectedPlanId) return;
        const res = await api.post(`/shopping-list/generate/${selectedPlanId}`);
        setItems(res.data);
        setMessage('Seçili haftalık plandaki malzemeler alışveriş listesine aktarıldı!');
    };

    const handleAddManual = async (e) => {
        e.preventDefault();
        await api.post('/shopping-list', {
            itemName,
            amount: Number(amount),
            unit,
        });
        setItemName('');
        setAmount(1);
        await loadData();
    };

    const handleToggle = async (id) => {
        await api.patch(`/shopping-list/${id}/toggle`);
        await loadData();
    };

    const handleDelete = async (id) => {
        await api.delete(`/shopping-list/${id}`);
        await loadData();
    };

    const handleClearPurchased = async () => {
        await api.delete('/shopping-list/purchased');
        await loadData();
    };

    const handleClearAll = async () => {
        if (!window.confirm('Alışveriş listendeki tüm ürünleri silmek istediğine emin misin?')) return;
        await api.delete('/shopping-list/all');
        await loadData();
    };

    const purchasedCount = items.filter((i) => i.purchased).length;

    return (
        <div>
            <div className="d-flex flex-wrap justify-content-between align-items-center mb-4">
                <div>
                    <h2 className="mb-1">Alışveriş Listem</h2>
                    <p className="text-muted mb-0">
                        Toplam {items.length} ürün · Alınan: {purchasedCount} · Kalan: {items.length - purchasedCount}
                    </p>
                </div>
            </div>

            {message && <div className="alert alert-success">{message}</div>}

            <div className="row g-4 mb-4">
                {/* Plandan Otomatik Oluşturma */}
                <div className="col-md-6">
                    <div className="card shadow-sm border-0 p-4 h-100">
                        <h5>Haftalık Plandan Otomatik Üret</h5>
                        <p className="text-muted small">Plandaki tüm tariflerin malzemelerini otomatik toplar.</p>
                        {plans.length === 0 ? (
                            <small className="text-muted">Önce bir haftalık yemek planı oluşturmalısın.</small>
                        ) : (
                            <div className="d-flex gap-2 mt-auto">
                                <select
                                    className="form-select"
                                    value={selectedPlanId}
                                    onChange={(e) => setSelectedPlanId(e.target.value)}
                                >
                                    {plans.map((p) => (
                                        <option key={p.id} value={p.id}>{p.title}</option>
                                    ))}
                                </select>
                                <button onClick={handleGenerate} className="btn btn-primary text-nowrap">
                                    Oluştur / Yenile
                                </button>
                            </div>
                        )}
                    </div>
                </div>

                {/* Manuel Ürün Ekleme */}
                <div className="col-md-6">
                    <div className="card shadow-sm border-0 p-4 h-100">
                        <h5>Listeye Manuel Ürün Ekle</h5>
                        <form onSubmit={handleAddManual} className="row g-2 mt-2">
                            <div className="col-5">
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="Örn: Tuz, Peçete"
                                    value={itemName}
                                    onChange={(e) => setItemName(e.target.value)}
                                    required
                                />
                            </div>
                            <div className="col-3">
                                <input
                                    type="number"
                                    step="0.1"
                                    className="form-control"
                                    value={amount}
                                    onChange={(e) => setAmount(e.target.value)}
                                    required
                                />
                            </div>
                            <div className="col-2">
                                <input
                                    type="text"
                                    className="form-control"
                                    value={unit}
                                    onChange={(e) => setUnit(e.target.value)}
                                    required
                                />
                            </div>
                            <div className="col-2">
                                <button type="submit" className="btn btn-success w-100">+</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            {/* Alışveriş Listesi Öğeleri */}
            <div className="card shadow-sm border-0 p-4">
                {items.length === 0 ? (
                    <div className="alert alert-info mb-0">Alışveriş listen şu an boş.</div>
                ) : (
                    <>
                        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 pb-3 mb-2 border-bottom">
                            <span className="fw-semibold">Ürünler ({items.length})</span>
                            <div className="d-flex gap-2">
                                {purchasedCount > 0 && (
                                    <button onClick={handleClearPurchased} className="btn btn-sm btn-outline-dark">
                                        Alınanları Temizle ({purchasedCount})
                                    </button>
                                )}
                                <button onClick={handleClearAll} className="btn btn-sm btn-outline-danger">
                                    Tümünü Sil
                                </button>
                            </div>
                        </div>

                        <ul className="list-group list-group-flush">
                            {items.map((item) => (
                                <li
                                    key={item.id}
                                    className="list-group-item d-flex justify-content-between align-items-center py-3"
                                >
                                    <div className="form-check d-flex align-items-center gap-3 m-0">
                                        <input
                                            className="form-check-input"
                                            type="checkbox"
                                            checked={Boolean(item.purchased)}
                                            onChange={() => handleToggle(item.id)}
                                            style={{ width: '1.25rem', height: '1.25rem', cursor: 'pointer' }}
                                        />
                                        <span
                                            className={item.purchased ? 'text-decoration-line-through text-muted' : 'fw-semibold'}
                                            style={{ cursor: 'pointer' }}
                                            onClick={() => handleToggle(item.id)}
                                        >
                                            {item.amount} {item.unit} {item.itemName}
                                        </span>
                                        <span className={`badge ${item.mealPlanId ? 'bg-info text-dark' : 'bg-secondary'}`}>
                                            {item.mealPlanId ? 'Plandan' : 'Manuel'}
                                        </span>
                                    </div>
                                    <button onClick={() => handleDelete(item.id)} className="btn btn-sm btn-outline-danger">
                                        Sil
                                    </button>
                                </li>
                            ))}
                        </ul>
                    </>
                )}
            </div>
        </div>
    );
}