
import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { Zap, LockKeyhole, Mail, ArrowRight } from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import "./Login.css";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();

    setErro("");
    setCarregando(true);

    try {
      await login(email, senha);
      navigate("/");
    } catch (error) {
      if (error.response?.status === 401) {
        setErro("Email ou senha incorretos.");
      } else {
        setErro("Não foi possível conectar ao servidor.");
      }
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-background"></div>

      <div className="login-container">
        <div className="login-brand">
          <div className="login-logo">
            <Zap size={30} />
          </div>

          <h1>TRAINING <span>SYSTEM</span></h1>
          <p>SISTEMA DE GERENCIAMENTO DE TREINOS</p>
        </div>

        <div className="login-panel">
          <div className="login-heading">
            <span className="login-tag">ACESSO AO SISTEMA</span>
            <h2>Bem-vindo de volta</h2>
            <p>Entre com suas credenciais para continuar.</p>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="login-field">
              <label htmlFor="email">EMAIL</label>

              <div className="login-input-wrapper">
                <Mail size={18} />
                <input
                  id="email"
                  type="email"
                  placeholder="seu@email.com"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  required
                />
              </div>
            </div>

            <div className="login-field">
              <label htmlFor="senha">SENHA</label>

              <div className="login-input-wrapper">
                <LockKeyhole size={18} />
                <input
                  id="senha"
                  type="password"
                  placeholder="Digite sua senha"
                  value={senha}
                  onChange={(event) => setSenha(event.target.value)}
                  required
                />
              </div>
            </div>

            {erro && (
              <div className="login-error">
                {erro}
              </div>
            )}

            <button
              type="submit"
              className="login-button"
              disabled={carregando}
            >
              {carregando ? "ENTRANDO..." : "ENTRAR NO SISTEMA"}
              {!carregando && <ArrowRight size={18} />}
            </button>
          </form>

          <div className="login-register-link">
            Não tem uma conta? <Link to="/cadastro">Cadastre-se</Link>
          </div>

          <div className="login-footer">
            <span className="login-status-dot"></span>
            CONEXÃO SEGURA
          </div>
        </div>

        <p className="login-copyright">
          TRAINING SYSTEM © 2026
        </p>
      </div>
    </div>
  );
}
