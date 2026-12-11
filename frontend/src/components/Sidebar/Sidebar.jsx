
import {
  LayoutDashboard,
  Dumbbell,
  CalendarDays,
  ClipboardList,
  Library,
  UserRound,
  Settings,
  Zap
} from "lucide-react";

import { NavLink } from "react-router-dom";

import "./Sidebar.css";

const menuItems = [
  { name: "Dashboard", path: "/", icon: LayoutDashboard },
  { name: "Meus Treinos", path: "/treinos", icon: Dumbbell },
  { name: "Periodizações", path: "/periodizacoes", icon: CalendarDays },
  { name: "Programação", path: "/programacao", icon: ClipboardList },
  { name: "Exercícios", path: "/exercicios", icon: Library },
  { name: "Perfil", path: "/perfil", icon: UserRound }
];

export default function Sidebar() {
  return (
    <aside className="sidebar">

      <div className="sidebar-logo">
        <div className="logo-icon">
          <Zap size={25} />
        </div>

        <div>
          <h2>TRAINING</h2>
          <span>SYSTEM</span>
        </div>
      </div>

      <div className="sidebar-section">
        <span className="section-label">MENU PRINCIPAL</span>

        <nav className="sidebar-nav">
          {menuItems.map((item) => {
            const Icon = item.icon;

            return (
              <NavLink
                key={item.path}
                to={item.path}
                end={item.path === "/"}
                className={({ isActive }) =>
                  isActive ? "nav-item active" : "nav-item"
                }
              >
                <Icon size={19} />
                <span>{item.name}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>

      <div className="sidebar-bottom">
        <div className="system-status">
          <span className="status-dot"></span>
          <span>SISTEMA OPERACIONAL</span>
        </div>

        <p>TRAINING SYSTEM v1.0</p>
      </div>

    </aside>
  );
}
