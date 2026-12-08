import { BrowserRouter, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import Navbar from './components/Navbar';
import { AuthProvider, useAuth } from './context/AuthContext';
import FavoritesPage from './pages/FavoritesPage';
import LoginPage from './pages/LoginPage';
import MealPlansPage from './pages/MealPlansPage';
import RecipeDetailPage from './pages/RecipeDetailPage';
import RecipeFormPage from './pages/RecipeFormPage';
import RecipesPage from './pages/RecipesPage';
import RegisterPage from './pages/RegisterPage';
import ShoppingListPage from './pages/ShoppingListPage';
import WelcomePage from './pages/WelcomePage';

function PrivateRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <div className="container py-5">Yükleniyor...</div>;
  return user ? children : <Navigate to="/" />;
}

function HomeRoute() {
  const { user, loading } = useAuth();
  if (loading) return <div className="container py-5">Yükleniyor...</div>;
  return user ? <Navigate to="/recipes" /> : <WelcomePage />;
}

function Layout() {
  const { user, loading } = useAuth();
  const location = useLocation();
  const hideNavbar = !loading && !user && location.pathname === '/';

  return (
      <>
        {!hideNavbar && <Navbar />}
        <Routes>
          <Route path="/" element={<HomeRoute />} />
          <Route path="/recipes" element={<div className="container pb-5"><RecipesPage /></div>} />
          <Route path="/login" element={<div className="container pb-5"><LoginPage /></div>} />
          <Route path="/register" element={<div className="container pb-5"><RegisterPage /></div>} />
          <Route path="/recipes/:id" element={<div className="container pb-5"><RecipeDetailPage /></div>} />
          <Route path="/recipes/new" element={<PrivateRoute><div className="container pb-5"><RecipeFormPage /></div></PrivateRoute>} />
          <Route path="/recipes/:id/edit" element={<PrivateRoute><div className="container pb-5"><RecipeFormPage /></div></PrivateRoute>} />
          <Route path="/favorites" element={<PrivateRoute><div className="container pb-5"><FavoritesPage /></div></PrivateRoute>} />
          <Route path="/meal-plans" element={<PrivateRoute><div className="container pb-5"><MealPlansPage /></div></PrivateRoute>} />
          <Route path="/shopping-list" element={<PrivateRoute><div className="container pb-5"><ShoppingListPage /></div></PrivateRoute>} />
        </Routes>
      </>
  );
}

export default function App() {
  return (
      <AuthProvider>
        <BrowserRouter>
          <Layout />
        </BrowserRouter>
      </AuthProvider>
  );
}