import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { useAuthStore } from './store/authStore.ts';

// Pages
import LoginPage from './pages/Auth/LoginPage.tsx';
import RegisterPage from './pages/Auth/RegisterPage.tsx';
import ForgotPasswordPage from './pages/Auth/ForgotPasswordPage.tsx';
import ResetPasswordPage from './pages/Auth/ResetPasswordPage.tsx';
import HomePage from './pages/Home/HomePage.tsx';
import SearchPage from './pages/Search/SearchPage.tsx';
import ContentDetailPage from './pages/ContentDetail/ContentDetailPage.tsx';
import ProfilePage from './pages/Profile/ProfilePage.tsx';
import NotificationsPage from './pages/Notifications/NotificationsPage.tsx';
import FollowersPage from './pages/Followers/FollowersPage.tsx';

// Layout
import Layout from './components/layout/Layout.tsx';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated } = useAuthStore();
  return isAuthenticated ? <>{children}</> : <Navigate to="/login" />;
}

function App() {
  return (
    <BrowserRouter>
      <Toaster position="top-right" />
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        
        <Route path="/" element={<Layout />}>
          <Route index element={<PrivateRoute><HomePage /></PrivateRoute>} />
          <Route path="search" element={<PrivateRoute><SearchPage /></PrivateRoute>} />
          <Route path="book/:id" element={<PrivateRoute><ContentDetailPage type="book" /></PrivateRoute>} />
          <Route path="movie/:id" element={<PrivateRoute><ContentDetailPage type="movie" /></PrivateRoute>} />
          <Route path="profile/:userId?" element={<PrivateRoute><ProfilePage /></PrivateRoute>} />
          <Route path="notifications" element={<PrivateRoute><NotificationsPage /></PrivateRoute>} />
          <Route path="followers/:userId" element={<PrivateRoute><FollowersPage /></PrivateRoute>} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;