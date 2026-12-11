import { useEffect, useState } from "react";
import {
  Plus,
  CalendarDays,
  Pencil,
  Trash2,
  X,
  Search
} from "lucide-react";
import api from "../../services/api";
import "./Periodizacoes.css";

const periodizacaoInicial = {
  nome: "",
  descricao: "",
  dataInicio: "",
  dataFim: ""
};

function formatarData(data) {
  if (!data) return "—";

  const [ano, mes, dia] = data.split("-");
  return `${dia}/${mes}/${ano}`;
}

export default function Periodizacoes() {
  const [periodizacoes, setPeriodizacoes] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");

  const [modalAberto, setModalAberto] = useState(false);
  const [periodizacaoEditando, setPeriodizacaoEditando] = useState(null);
  const [form, setForm] = useState(periodizacaoInicial);
  const [salvando, setSalvando] = useState(false);

  useEffect(() => {
    carregarPeriodizacoes();
  }, []);

  async function carregarPeriodizacoes() {
    try {
      setCarregando(true);
      setErro("");

      const response = await api.get("/periodizacoes");
      setPeriodizacoes(response.data);
    } catch (error) {
      console.error("Erro ao carregar periodizações:", error);
      setErro("Não foi possível carregar as periodizações.");
    } finally {
      setCarregando(false);
    }
  }

  function abrirCadastro() {
    setPeriodizacaoEditando(null);
    setForm(periodizacaoInicial);
    setMensagem("");
    setModalAberto(true);
  }

  function abrirEdicao(periodizacao) {
    setPeriodizacaoEditando(periodizacao);

    setForm({
      nome: periodizacao.nome || "",
      descricao: periodizacao.descricao || "",
      dataInicio: periodizacao.dataInicio || "",
      dataFim: periodizacao.dataFim || ""
    });

    setMensagem("");
    setModalAberto(true);
  }

  function fecharModal() {
    if (salvando) return;

    setModalAberto(false);
    setPeriodizacaoEditando(null);
    setForm(periodizacaoInicial);
    setMensagem("");
  }

  function atualizarCampo(event) {
    const { name, value } = event.target;

    setForm((anterior) => ({
      ...anterior,
      [name]: value
    }));
  }

  async function salvarPeriodizacao(event) {
    event.preventDefault();

    if (form.dataFim < form.dataInicio) {
      setMensagem("A data final não pode ser anterior à data inicial.");
      return;
    }

    try {
      setSalvando(true);
      setMensagem("");

      const dados = {
        nome: form.nome.trim(),
        descricao: form.descricao.trim(),
        dataInicio: form.dataInicio,
        dataFim: form.dataFim
      };

      if (periodizacaoEditando) {
        await api.put(
          `/periodizacoes/${periodizacaoEditando.idPeriodizacao}`,
          dados
        );
      } else {
        await api.post("/periodizacoes", dados);
      }

      fecharModal();
      await carregarPeriodizacoes();
    } catch (error) {
      console.error("Erro ao salvar periodização:", error);

      setMensagem(
        error.response?.data?.message ||
        "Não foi possível salvar a periodização."
      );
    } finally {
      setSalvando(false);
    }
  }

  async function excluirPeriodizacao(periodizacao) {
    const confirmar = window.confirm(
      `Deseja realmente excluir a periodização "${periodizacao.nome}"?`
    );

    if (!confirmar) return;

    try {
      await api.delete(
        `/periodizacoes/${periodizacao.idPeriodizacao}`
      );

      await carregarPeriodizacoes();
    } catch (error) {
      console.error("Erro ao excluir periodização:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível excluir a periodização."
      );
    }
  }

  return (
    <section className="periodizacoes-page">
      <div className="periodizacoes-heading">
        <div>
          <span className="periodizacoes-overline">
            PLANEJAMENTO DE TREINAMENTO
          </span>

          <h1>Periodizações</h1>

          <p>
            Organize seus ciclos de treinamento e acompanhe seu planejamento.
          </p>
        </div>

        <button
          className="periodizacoes-add-button"
          onClick={abrirCadastro}
        >
          <Plus size={18} />
          NOVA PERIODIZAÇÃO
        </button>
      </div>

      <div className="periodizacoes-summary">
        <div className="periodizacoes-summary-icon">
          <CalendarDays size={22} />
        </div>

        <div>
          <span>PERIODIZAÇÕES CADASTRADAS</span>
          <strong>{periodizacoes.length}</strong>
        </div>
      </div>

      {erro && (
        <div className="periodizacoes-error">
          {erro}
        </div>
      )}

      {carregando ? (
        <div className="periodizacoes-empty">
          Carregando periodizações...
        </div>
      ) : periodizacoes.length === 0 ? (
        <div className="periodizacoes-empty">
          <Search size={34} />
          <h3>Nenhuma periodização encontrada</h3>
          <p>Comece criando sua primeira periodização.</p>

          <button
            className="periodizacoes-add-button"
            onClick={abrirCadastro}
          >
            <Plus size={17} />
            CRIAR PERIODIZAÇÃO
          </button>
        </div>
      ) : (
        <div className="periodizacoes-grid">
          {periodizacoes.map((periodizacao) => (
            <article
              className="periodizacao-card"
              key={periodizacao.idPeriodizacao}
            >
              <div className="periodizacao-card-top">
                <div className="periodizacao-card-icon">
                  <CalendarDays size={21} />
                </div>

                <div className="periodizacao-card-actions">
                  <button
                    title="Editar periodização"
                    onClick={() => abrirEdicao(periodizacao)}
                  >
                    <Pencil size={17} />
                  </button>

                  <button
                    title="Excluir periodização"
                    onClick={() => excluirPeriodizacao(periodizacao)}
                  >
                    <Trash2 size={17} />
                  </button>
                </div>
              </div>

              <h2>{periodizacao.nome}</h2>

              <p className="periodizacao-description">
                {periodizacao.descricao || "Sem descrição cadastrada."}
              </p>

              <div className="periodizacao-dates">
                <div>
                  <span>DATA DE INÍCIO</span>
                  <strong>{formatarData(periodizacao.dataInicio)}</strong>
                </div>

                <div>
                  <span>DATA DE TÉRMINO</span>
                  <strong>{formatarData(periodizacao.dataFim)}</strong>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}

      {modalAberto && (
        <div
          className="periodizacao-modal-overlay"
          onClick={fecharModal}
        >
          <div
            className="periodizacao-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="periodizacao-modal-header">
              <div>
                <span>CONFIGURAÇÃO</span>
                <h2>
                  {periodizacaoEditando
                    ? "Editar periodização"
                    : "Nova periodização"}
                </h2>
              </div>

              <button
                className="periodizacao-modal-close"
                onClick={fecharModal}
                disabled={salvando}
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={salvarPeriodizacao}>
              <div className="periodizacao-form-group">
                <label htmlFor="nome">NOME DA PERIODIZAÇÃO</label>
                <input
                  id="nome"
                  name="nome"
                  type="text"
                  placeholder="Ex.: Hipertrofia - Ciclo 1"
                  value={form.nome}
                  onChange={atualizarCampo}
                  maxLength={150}
                  required
                />
              </div>

              <div className="periodizacao-form-group">
                <label htmlFor="descricao">DESCRIÇÃO</label>
                <textarea
                  id="descricao"
                  name="descricao"
                  placeholder="Descreva os objetivos deste ciclo..."
                  value={form.descricao}
                  onChange={atualizarCampo}
                  rows={3}
                />
              </div>

              <div className="periodizacao-form-dates">
                <div className="periodizacao-form-group">
                  <label htmlFor="dataInicio">DATA DE INÍCIO</label>
                  <input
                    id="dataInicio"
                    name="dataInicio"
                    type="date"
                    value={form.dataInicio}
                    onChange={atualizarCampo}
                    required
                  />
                </div>

                <div className="periodizacao-form-group">
                  <label htmlFor="dataFim">DATA DE TÉRMINO</label>
                  <input
                    id="dataFim"
                    name="dataFim"
                    type="date"
                    min={form.dataInicio || undefined}
                    value={form.dataFim}
                    onChange={atualizarCampo}
                    required
                  />
                </div>
              </div>

              {mensagem && (
                <div className="periodizacao-form-error">
                  {mensagem}
                </div>
              )}

              <div className="periodizacao-modal-footer">
                <button
                  type="button"
                  className="periodizacao-cancel-button"
                  onClick={fecharModal}
                  disabled={salvando}
                >
                  CANCELAR
                </button>

                <button
                  type="submit"
                  className="periodizacoes-add-button"
                  disabled={salvando}
                >
                  {salvando
                    ? "SALVANDO..."
                    : periodizacaoEditando
                      ? "SALVAR ALTERAÇÕES"
                      : "CRIAR PERIODIZAÇÃO"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </section>
  );
}