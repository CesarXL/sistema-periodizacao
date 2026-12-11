
import { useEffect, useState } from "react";
import {
  UserRound,
  Save,
  LoaderCircle,
  LockKeyhole,
  Eye,
  EyeOff
} from "lucide-react";
import api from "../../services/api";
import "./Perfil.css";

export default function Perfil() {
  const [dados, setDados] = useState({
    nome: "",
    email: ""
  });

  const [senhas, setSenhas] = useState({
    senhaAtual: "",
    novaSenha: "",
    confirmarSenha: ""
  });

  const [mostrarSenhas, setMostrarSenhas] = useState({
    atual: false,
    nova: false,
    confirmar: false
  });

  const [carregando, setCarregando] = useState(true);
  const [salvando, setSalvando] = useState(false);
  const [alterandoSenha, setAlterandoSenha] = useState(false);

  const [erro, setErro] = useState("");
  const [sucesso, setSucesso] = useState("");
  const [erroSenha, setErroSenha] = useState("");
  const [sucessoSenha, setSucessoSenha] = useState("");

  useEffect(() => {
    carregarPerfil();
  }, []);

  async function carregarPerfil() {
    try {
      setCarregando(true);
      setErro("");

      const response = await api.get("/usuarios/me");

      setDados({
        nome: response.data.nome || "",
        email: response.data.email || ""
      });
    } catch (error) {
      console.error("Erro ao carregar perfil:", error);
      setErro("Não foi possível carregar os dados do perfil.");
    } finally {
      setCarregando(false);
    }
  }

  function handleChange(event) {
    const { name, value } = event.target;

    setDados((anterior) => ({
      ...anterior,
      [name]: value
    }));
  }

  function handleSenhaChange(event) {
    const { name, value } = event.target;

    setSenhas((anterior) => ({
      ...anterior,
      [name]: value
    }));
  }

  async function salvarDados(event) {
    event.preventDefault();

    try {
      setSalvando(true);
      setErro("");
      setSucesso("");

      await api.put("/usuarios/me", {
        nome: dados.nome,
        email: dados.email
      });

      setSucesso("Dados pessoais atualizados com sucesso!");
    } catch (error) {
      console.error("Erro ao atualizar perfil:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível atualizar os dados."
      );
    } finally {
      setSalvando(false);
    }
  }

  async function alterarSenha(event) {
    event.preventDefault();

    setErroSenha("");
    setSucessoSenha("");

    if (senhas.novaSenha !== senhas.confirmarSenha) {
      setErroSenha("A confirmação da nova senha não corresponde.");
      return;
    }

    if (senhas.novaSenha === senhas.senhaAtual) {
      setErroSenha("A nova senha deve ser diferente da senha atual.");
      return;
    }

    try {
      setAlterandoSenha(true);

      await api.put("/usuarios/me/senha", {
        senhaAtual: senhas.senhaAtual,
        novaSenha: senhas.novaSenha
      });

      setSucessoSenha("Senha alterada com sucesso!");

      setSenhas({
        senhaAtual: "",
        novaSenha: "",
        confirmarSenha: ""
      });
    } catch (error) {
      console.error("Erro ao alterar senha:", error);

      setErroSenha(
        error.response?.data?.message ||
        "Não foi possível alterar a senha. Verifique sua senha atual."
      );
    } finally {
      setAlterandoSenha(false);
    }
  }

  function alternarVisibilidade(campo) {
    setMostrarSenhas((anterior) => ({
      ...anterior,
      [campo]: !anterior[campo]
    }));
  }

  if (carregando) {
    return (
      <div className="perfil-page">
        <div className="perfil-loading">
          <LoaderCircle className="loading-icon" size={24} />
          Carregando perfil...
        </div>
      </div>
    );
  }

  return (
    <div className="perfil-page">
      <div className="perfil-header">
        <div>
          <span className="perfil-subtitle">CONFIGURAÇÕES DA CONTA</span>
          <h1>Meu Perfil</h1>
          <p>Gerencie suas informações pessoais e sua conta.</p>
        </div>

        <div className="perfil-icon">
          <UserRound size={30} />
        </div>
      </div>

      {erro && <div className="perfil-alerta erro">{erro}</div>}
      {sucesso && <div className="perfil-alerta sucesso">{sucesso}</div>}

      {/* DADOS PESSOAIS */}
      <section className="perfil-card">
        <div className="perfil-card-header">
          <div className="perfil-card-icon">
            <UserRound size={20} />
          </div>

          <div>
            <h2>Dados pessoais</h2>
            <p>Atualize seu nome e endereço de e-mail.</p>
          </div>
        </div>

        <form onSubmit={salvarDados}>
          <div className="perfil-form-grid">
            <div className="perfil-field">
              <label htmlFor="nome">Nome completo</label>
              <input
                id="nome"
                name="nome"
                type="text"
                value={dados.nome}
                onChange={handleChange}
                required
              />
            </div>

            <div className="perfil-field">
              <label htmlFor="email">E-mail</label>
              <input
                id="email"
                name="email"
                type="email"
                value={dados.email}
                onChange={handleChange}
                required
              />
            </div>
          </div>

          <div className="perfil-form-footer">
            <button
              type="submit"
              className="perfil-save-button"
              disabled={salvando}
            >
              {salvando ? (
                <>
                  <LoaderCircle size={17} className="loading-icon" />
                  Salvando...
                </>
              ) : (
                <>
                  <Save size={17} />
                  Salvar alterações
                </>
              )}
            </button>
          </div>
        </form>
      </section>

      {/* SEGURANÇA */}
      <section className="perfil-card perfil-security-card">
        <div className="perfil-card-header">
          <div className="perfil-card-icon">
            <LockKeyhole size={20} />
          </div>

          <div>
            <h2>Segurança</h2>
            <p>Altere a senha utilizada para acessar sua conta.</p>
          </div>
        </div>

        {erroSenha && (
          <div className="perfil-alerta erro">{erroSenha}</div>
        )}

        {sucessoSenha && (
          <div className="perfil-alerta sucesso">{sucessoSenha}</div>
        )}

        <form onSubmit={alterarSenha}>
          <div className="perfil-password-fields">
            <div className="perfil-field">
              <label htmlFor="senhaAtual">Senha atual</label>

              <div className="perfil-password-input">
                <input
                  id="senhaAtual"
                  name="senhaAtual"
                  type={mostrarSenhas.atual ? "text" : "password"}
                  value={senhas.senhaAtual}
                  onChange={handleSenhaChange}
                  placeholder="Digite sua senha atual"
                  required
                />

                <button
                  type="button"
                  onClick={() => alternarVisibilidade("atual")}
                  aria-label="Mostrar ou ocultar senha atual"
                >
                  {mostrarSenhas.atual ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <div className="perfil-field">
              <label htmlFor="novaSenha">Nova senha</label>

              <div className="perfil-password-input">
                <input
                  id="novaSenha"
                  name="novaSenha"
                  type={mostrarSenhas.nova ? "text" : "password"}
                  value={senhas.novaSenha}
                  onChange={handleSenhaChange}
                  placeholder="Digite sua nova senha"
                  required
                  minLength={6}
                />

                <button
                  type="button"
                  onClick={() => alternarVisibilidade("nova")}
                  aria-label="Mostrar ou ocultar nova senha"
                >
                  {mostrarSenhas.nova ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <div className="perfil-field">
              <label htmlFor="confirmarSenha">Confirmar nova senha</label>

              <div className="perfil-password-input">
                <input
                  id="confirmarSenha"
                  name="confirmarSenha"
                  type={mostrarSenhas.confirmar ? "text" : "password"}
                  value={senhas.confirmarSenha}
                  onChange={handleSenhaChange}
                  placeholder="Digite novamente a nova senha"
                  required
                  minLength={6}
                />

                <button
                  type="button"
                  onClick={() => alternarVisibilidade("confirmar")}
                  aria-label="Mostrar ou ocultar confirmação"
                >
                  {mostrarSenhas.confirmar ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>
          </div>

          <div className="perfil-form-footer">
            <button
              type="submit"
              className="perfil-save-button"
              disabled={alterandoSenha}
            >
              {alterandoSenha ? (
                <>
                  <LoaderCircle size={17} className="loading-icon" />
                  Alterando...
                </>
              ) : (
                <>
                  <LockKeyhole size={17} />
                  Alterar senha
                </>
              )}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}
