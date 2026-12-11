
import { Bell, Search, UserRound } from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import "./Header.css";

export default function Header() {
  const { usuario, logout } = useAuth();

  return (
    <header className="header">
      <div className="header-breadcrumb">
        <span>TRAINING SYSTEM</span>
        <span className="breadcrumb-separator">/</span>
        <strong>PAINEL PRINCIPAL</strong>
      </div>

      <div className="header-actions">
        <button className="header-icon" aria-label="Pesquisar">
          <Search size={19} />
        </button>

        <button className="header-icon" aria-label="Notificações">
          <Bell size={19} />
        </button>

        <div className="header-user">
          <div className="user-avatar">
            <UserRound size={19} />
          </div>

          <div className="user-info">
            <strong>{usuario?.nome || "CARREGANDO..."}</strong>
            <span>{usuario?.email || " "}</span>
          </div>

          <button
            className="header-logout"
            onClick={logout}
            title="Sair do sistema"
          >
            SAIR
          </button>
        </div>
      </div>
    </header>
  );
}
