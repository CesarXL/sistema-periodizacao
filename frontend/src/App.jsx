
import { Routes, Route, Navigate } from "react-router-dom";

import Sidebar from "./components/Sidebar/Sidebar";
import Header from "./components/Header/Header";

import Dashboard from "./pages/Dashboard/Dashboard";
import Login from "./pages/Login/Login";
import Cadastro from "./pages/Cadastro/Cadastro";

import ProtectedRoute from "./routes/ProtectedRoute";
import { useAuth } from "./context/AuthContext";

import Treinos from "./pages/Treinos/Treinos";
import Periodizacoes from "./pages/Periodizacoes/Periodizacoes";
import Programacao from "./pages/Programacao/Programacao";
import Exercicios from "./pages/Exercicios/Exercicios";
import Perfil from "./pages/Perfil/Perfil";

function MainLayout() {
  return (
    <div className="app-layout">
      <Sidebar />

      <main className="main-content">
        <Header />

        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/treinos" element={<Treinos />} />
          <Route path="/periodizacoes" element={<Periodizacoes />} />
          <Route path="/programacao" element={<Programacao />} />
          <Route path="/exercicios" element={<Exercicios />} />
          <Route path="/perfil" element={<Perfil />} />
        </Routes>
      </main>
    </div>
  );
}

export default function App() {
  const { autenticado } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={
          autenticado
            ? <Navigate to="/" replace />
            : <Login />
        }
      />

      <Route
        path="/cadastro"
        element={
          autenticado
            ? <Navigate to="/" replace />
            : <Cadastro />
        }
      />

      <Route element={<ProtectedRoute />}>
        <Route path="/*" element={<MainLayout />} />
      </Route>
    </Routes>
  );
}
