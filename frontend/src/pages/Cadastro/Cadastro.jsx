
import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { Zap, User, Mail, LockKeyhole, ArrowRight } from "lucide-react";
import api from "../../services/api";
import "./Cadastro.css";

export default function Cadastro() {
  const navigate = useNavigate();

  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [confirmarSenha, setConfirmarSenha] = useState("");

  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);
  const [sucesso, setSucesso] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();

    setErro("");

    if (senha.length < 6) {
      setErro("A senha deve possuir pelo menos 6 caracteres.");
      return;
    }

    if (senha !== confirmarSenha) {
      setErro("As senhas não coincidem.");
      return;
    }

    setCarregando(true);

    try {
      await api.post("/usuarios", {
        nome,
        email,
        senha,
      });

      setSucesso(true);
    } catch (error) {
      if (error.response?.status === 409) {
        setErro("Este email já está cadastrado.");
      } else if (error.response?.status === 400) {
        setErro("Verifique os dados informados.");
      } else {
        setErro("Não foi possível realizar o cadastro. Tente novamente.");
      }
    } finally {
      setCarregando(false);
    }
  }

  if (sucesso) {
    return (
      <div className="cadastro-page">
        <div className="cadastro-background"></div>

        <div className="cadastro-container">
          <div className="cadastro-brand">
            <div className="cadastro-logo">
              <Zap size={30} />
            </div>

            <h1>TRAINING <span>SYSTEM</span></h1>
            <p>SISTEMA DE GERENCIAMENTO DE TREINOS</p>
          </div>

          <div className="cadastro-panel cadastro-success">
            <span className="cadastro-tag">CADASTRO CONCLUÍDO</span>
            <h2>Conta criada!</h2>
            <p>
              Seu cadastro foi realizado com sucesso.
              Agora você já pode acessar o sistema.
            </p>

            <button
              className="cadastro-button"
              onClick={() => navigate("/login")}
            >
              IR PARA O LOGIN
              <ArrowRight size={18} />
            </button>
          </div>

          <p className="cadastro-copyright">
            TRAINING SYSTEM © 2026
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="cadastro-page">
      <div className="cadastro-background"></div>

      <div className="cadastro-container">
        <div className="cadastro-brand">
          <div className="cadastro-logo">
            <Zap size={30} />
          </div>

          <h1>TRAINING <span>SYSTEM</span></h1>
          <p>SISTEMA DE GERENCIAMENTO DE TREINOS</p>
        </div>

        <div className="cadastro-panel">
          <div className="cadastro-heading">
            <span className="cadastro-tag">NOVO ACESSO</span>
            <h2>Criar conta</h2>
            <p>Preencha seus dados para começar.</p>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="cadastro-field">
              <label htmlFor="nome">NOME</label>

              <div className="cadastro-input-wrapper">
                <User size={18} />
                <input
                  id="nome"
                  type="text"
                  placeholder="Seu nome"
                  value={nome}
                  onChange={(event) => setNome(event.target.value)}
                  required
                />
              </div>
            </div>

            <div className="cadastro-field">
              <label htmlFor="email">EMAIL</label>

              <div className="cadastro-input-wrapper">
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

            <div className="cadastro-field">
              <label htmlFor="senha">SENHA</label>

              <div className="cadastro-input-wrapper">
                <LockKeyhole size={18} />
                <input
                  id="senha"
                  type="password"
                  placeholder="Mínimo de 6 caracteres"
                  value={senha}
                  onChange={(event) => setSenha(event.target.value)}
                  minLength={6}
                  required
                />
              </div>
            </div>

            <div className="cadastro-field">
              <label htmlFor="confirmarSenha">CONFIRMAR SENHA</label>

              <div className="cadastro-input-wrapper">
                <LockKeyhole size={18} />
                <input
                  id="confirmarSenha"
                  type="password"
                  placeholder="Digite a senha novamente"
                  value={confirmarSenha}
                  onChange={(event) => setConfirmarSenha(event.target.value)}
                  required
                />
              </div>
            </div>

            {erro && (
              <div className="cadastro-error">
                {erro}
              </div>
            )}

            <button
              type="submit"
              className="cadastro-button"
              disabled={carregando}
            >
              {carregando ? "CRIANDO CONTA..." : "CRIAR CONTA"}
              {!carregando && <ArrowRight size={18} />}
            </button>
          </form>

          <div className="cadastro-login-link">
            Já possui uma conta? <Link to="/login">Fazer login</Link>
          </div>

          <div className="cadastro-footer">
            <span className="cadastro-status-dot"></span>
            CONEXÃO SEGURA
          </div>
        </div>

        <p className="cadastro-copyright">
          TRAINING SYSTEM © 2026
        </p>
      </div>
    </div>
  );
}
