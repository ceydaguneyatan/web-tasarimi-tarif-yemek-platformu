import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import { AuthProvider, useAuth } from './context/AuthContext';
import FavoritesPage from './pages/FavoritesPage';
import LoginPage from './pages/LoginPage';
import RecipeDetailPage from './pages/RecipeDetailPage';
import RecipeFormPage from './pages/RecipeFormPage';
import RecipesPage from './pages/RecipesPage';
import RegisterPage from './pages/RegisterPage';
import MealPlansPage from './pages/MealPlansPage';
import ShoppingListPage from './pages/ShoppingListPage';

function PrivateRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <div className="container">Yükleniyor...</div>;
  return user ? children : <Navigate to="/login" />;
}

export default function App() {
  return (
      <AuthProvider>
        <BrowserRouter>
          <Navbar />
          <div className="container pb-5">
            <Routes>
              <Route path="/" element={<RecipesPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route path="/recipes/:id" element={<RecipeDetailPage />} />
              <Route path="/recipes/new" element={<PrivateRoute><RecipeFormPage /></PrivateRoute>} />
              <Route path="/recipes/:id/edit" element={<PrivateRoute><RecipeFormPage /></PrivateRoute>} />
              <Route path="/favorites" element={<PrivateRoute><FavoritesPage /></PrivateRoute>} />
              <Route path="/meal-plans" element={<PrivateRoute><MealPlansPage /></PrivateRoute>} />
              <Route path="/shopping-list" element={<PrivateRoute><ShoppingListPage /></PrivateRoute>} />
            </Routes>
          </div>
        </BrowserRouter>
      </AuthProvider>
  );
}