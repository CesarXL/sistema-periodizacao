
import { useEffect, useState } from "react";

import {
  Plus,
  Dumbbell,
  Pencil,
  Trash2,
  X,
  Search,
  Settings2
} from "lucide-react";

import api from "../../services/api";
import "./Treinos.css";

const treinoInicial = {
  nome: "",
  categoria: "CALISTENIA",
  cor: "#318CE7"
};

const exercicioInicial = {
  idExercicio: "",
  series: 3,
  repeticoes: 10,
  carga: 0
};

export default function Treinos() {
  const [treinos, setTreinos] = useState([]);
  const [exerciciosDisponiveis, setExerciciosDisponiveis] = useState([]);

  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");

  const [modalTreino, setModalTreino] = useState(false);
  const [treinoEditando, setTreinoEditando] = useState(null);
  const [formTreino, setFormTreino] = useState(treinoInicial);

  const [modalExercicios, setModalExercicios] = useState(false);
  const [treinoSelecionado, setTreinoSelecionado] = useState(null);
  const [exerciciosTreino, setExerciciosTreino] = useState([]);

  const [formExercicio, setFormExercicio] = useState(exercicioInicial);
  const [associacaoEditando, setAssociacaoEditando] = useState(null);

  const [salvando, setSalvando] = useState(false);
  const [mensagem, setMensagem] = useState("");

  useEffect(() => {
    carregarDados();
  }, []);

  async function carregarDados() {
    try {
      setCarregando(true);
      setErro("");

      const [treinosResponse, exerciciosResponse] = await Promise.all([
        api.get("/treinos"),
        api.get("/exercicios")
      ]);

      setTreinos(treinosResponse.data);
      setExerciciosDisponiveis(exerciciosResponse.data);
    } catch (error) {
      console.error("Erro ao carregar treinos:", error);
      setErro("Não foi possível carregar os treinos.");
    } finally {
      setCarregando(false);
    }
  }

  function abrirCadastro() {
    setTreinoEditando(null);
    setFormTreino(treinoInicial);
    setMensagem("");
    setModalTreino(true);
  }

  function abrirEdicao(treino) {
    setTreinoEditando(treino);

    setFormTreino({
      nome: treino.nome,
      categoria: treino.categoria,
      cor: treino.cor || "#318CE7"
    });

    setMensagem("");
    setModalTreino(true);
  }

  async function salvarTreino(event) {
    event.preventDefault();

    try {
      setSalvando(true);
      setMensagem("");

      if (treinoEditando) {
        await api.put(
          `/treinos/${treinoEditando.idTreino}`,
          formTreino
        );
      } else {
        await api.post("/treinos", formTreino);
      }

      setModalTreino(false);
      await carregarDados();
    } catch (error) {
      console.error("Erro ao salvar treino:", error);

      setMensagem(
        error.response?.data?.message ||
        "Não foi possível salvar o treino."
      );
    } finally {
      setSalvando(false);
    }
  }

  async function excluirTreino(treino) {
    const confirmar = window.confirm(
      `Deseja realmente excluir o treino "${treino.nome}"?`
    );

    if (!confirmar) return;

    try {
      await api.delete(`/treinos/${treino.idTreino}`);
      await carregarDados();
    } catch (error) {
      console.error("Erro ao excluir treino:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível excluir o treino."
      );
    }
  }

  async function abrirGerenciador(treino) {
    setTreinoSelecionado(treino);
    setModalExercicios(true);
    setMensagem("");
    setAssociacaoEditando(null);
    setFormExercicio(exercicioInicial);

    try {
      const response = await api.get(
        `/treinos/${treino.idTreino}/exercicios`
      );

      setExerciciosTreino(response.data);
    } catch (error) {
      console.error("Erro ao carregar exercícios:", error);
      setMensagem("Não foi possível carregar os exercícios do treino.");
      setExerciciosTreino([]);
    }
  }

  function prepararEdicaoExercicio(exercicio) {
    setAssociacaoEditando(exercicio);

    setFormExercicio({
      idExercicio: exercicio.idExercicio,
      series: exercicio.series,
      repeticoes: exercicio.repeticoes,
      carga: exercicio.carga ?? 0
    });

    setMensagem("");
  }

  function cancelarEdicaoExercicio() {
    setAssociacaoEditando(null);
    setFormExercicio(exercicioInicial);
    setMensagem("");
  }

  async function salvarExercicio(event) {
    event.preventDefault();

    try {
      setSalvando(true);
      setMensagem("");

      const payload = {
        series: Number(formExercicio.series),
        repeticoes: Number(formExercicio.repeticoes),
        carga: Number(formExercicio.carga),
        idExercicio: formExercicio.idExercicio,
        idTreino: treinoSelecionado.idTreino
      };

      if (associacaoEditando) {
        await api.put(
          `/treinos/exercicios/${associacaoEditando.idExercicioTreino}`,
          payload
        );
      } else {
        await api.post("/treinos/exercicios", payload);
      }

      const response = await api.get(
        `/treinos/${treinoSelecionado.idTreino}/exercicios`
      );

      setExerciciosTreino(response.data);
      cancelarEdicaoExercicio();
    } catch (error) {
      console.error("Erro ao salvar exercício:", error);

      setMensagem(
        error.response?.data?.message ||
        "Não foi possível salvar o exercício."
      );
    } finally {
      setSalvando(false);
    }
  }

  async function removerExercicio(exercicio) {
    const confirmar = window.confirm(
      "Deseja remover este exercício do treino?"
    );

    if (!confirmar) return;

    try {
      await api.delete(
        `/treinos/exercicios/${exercicio.idExercicioTreino}`
      );

      setExerciciosTreino((anteriores) =>
        anteriores.filter(
          (item) =>
            item.idExercicioTreino !== exercicio.idExercicioTreino
        )
      );

      if (
        associacaoEditando?.idExercicioTreino ===
        exercicio.idExercicioTreino
      ) {
        cancelarEdicaoExercicio();
      }
    } catch (error) {
      console.error("Erro ao remover exercício:", error);

      setMensagem("Não foi possível remover o exercício.");
    }
  }

  function obterNomeExercicio(idExercicio) {
    const exercicio = exerciciosDisponiveis.find(
      (item) => item.idExercicio === idExercicio
    );

    return exercicio?.nome || "Exercício não encontrado";
  }

  return (
    <div className="treinos-page">

      <section className="treinos-heading">
        <div>
          <span className="eyebrow">GERENCIAMENTO</span>
          <h1>MEUS <span>TREINOS</span></h1>
          <p>Organize seus treinos e gerencie seus exercícios.</p>
        </div>

        <button className="primary-button" onClick={abrirCadastro}>
          <Plus size={18} />
          NOVO TREINO
        </button>
      </section>

      {erro && <div className="treinos-error">{erro}</div>}

      <div className="treinos-summary">
        <div>
          <span>TREINOS CADASTRADOS</span>
          <strong>{carregando ? "..." : treinos.length}</strong>
        </div>
        <Dumbbell size={26} />
      </div>

      {carregando ? (
        <div className="treinos-empty">
          Carregando treinos...
        </div>
      ) : treinos.length === 0 ? (
        <div className="treinos-empty">
          <Dumbbell size={38} />
          <h3>Nenhum treino cadastrado</h3>
          <p>Comece criando seu primeiro treino.</p>

          <button className="primary-button" onClick={abrirCadastro}>
            <Plus size={17} />
            CRIAR PRIMEIRO TREINO
          </button>
        </div>
      ) : (
        <section className="treinos-grid">
          {treinos.map((treino) => (
            <article className="treino-card" key={treino.idTreino}>
              <div
                className="treino-card-indicator"
                style={{ backgroundColor: treino.cor || "#318CE7" }}
              />

              <div className="treino-card-content">
                <div className="treino-card-top">
                  <span className="treino-category">
                    {treino.categoria === "CALISTENIA"
                      ? "CALISTENIA"
                      : "MUSCULAÇÃO"}
                  </span>

                  <div className="treino-color">
                    <span
                      style={{
                        backgroundColor: treino.cor || "#318CE7"
                      }}
                    />
                  </div>
                </div>

                <h2>{treino.nome}</h2>

                <p>
                  {treino.categoria === "CALISTENIA"
                    ? "Treino de calistenia"
                    : "Treino de musculação"}
                </p>

                <div className="treino-card-actions">
                  <button
                    className="manage-button"
                    onClick={() => abrirGerenciador(treino)}
                  >
                    <Settings2 size={16} />
                    GERENCIAR
                  </button>

                  <button
                    className="action-icon"
                    title="Editar treino"
                    onClick={() => abrirEdicao(treino)}
                  >
                    <Pencil size={16} />
                  </button>

                  <button
                    className="action-icon delete"
                    title="Excluir treino"
                    onClick={() => excluirTreino(treino)}
                  >
                    <Trash2 size={16} />
                  </button>
                </div>
              </div>
            </article>
          ))}
        </section>
      )}

      {/* Modal de cadastro e edição de treino */}
      {modalTreino && (
        <div
          className="modal-overlay"
          onClick={() => setModalTreino(false)}
        >
          <div
            className="modal-content"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="modal-header">
              <div>
                <span className="eyebrow">CONFIGURAÇÃO</span>
                <h2>{treinoEditando ? "EDITAR TREINO" : "NOVO TREINO"}</h2>
              </div>

              <button
                className="modal-close"
                onClick={() => setModalTreino(false)}
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={salvarTreino} className="modal-form">
              <label>Nome do treino</label>
              <input
                type="text"
                placeholder="Ex.: Push, Pull, Legs..."
                value={formTreino.nome}
                onChange={(event) =>
                  setFormTreino({
                    ...formTreino,
                    nome: event.target.value
                  })
                }
                required
                maxLength={100}
              />

              <label>Categoria</label>
              <select
                value={formTreino.categoria}
                onChange={(event) =>
                  setFormTreino({
                    ...formTreino,
                    categoria: event.target.value
                  })
                }
              >
                <option value="CALISTENIA">Calistenia</option>
                <option value="MUSCULACAO">Musculação</option>
              </select>

              <label>Cor de identificação</label>
              <div className="color-input">
                <input
                  type="color"
                  value={formTreino.cor}
                  onChange={(event) =>
                    setFormTreino({
                      ...formTreino,
                      cor: event.target.value
                    })
                  }
                />
                <span>{formTreino.cor}</span>
              </div>

              {mensagem && (
                <p className="form-error">{mensagem}</p>
              )}

              <button
                type="submit"
                className="primary-button modal-submit"
                disabled={salvando}
              >
                {salvando
                  ? "SALVANDO..."
                  : treinoEditando
                    ? "SALVAR ALTERAÇÕES"
                    : "CRIAR TREINO"}
              </button>
            </form>
          </div>
        </div>
      )}

      {/* Modal de gerenciamento de exercícios */}
      {modalExercicios && treinoSelecionado && (
        <div
          className="modal-overlay"
          onClick={() => setModalExercicios(false)}
        >
          <div
            className="modal-content exercise-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="modal-header">
              <div>
                <span className="eyebrow">GERENCIAMENTO DE EXERCÍCIOS</span>
                <h2>{treinoSelecionado.nome.toUpperCase()}</h2>
              </div>

              <button
                className="modal-close"
                onClick={() => setModalExercicios(false)}
              >
                <X size={20} />
              </button>
            </div>

            <div className="exercise-list">
              {exerciciosTreino.length === 0 ? (
                <div className="exercise-empty">
                  <Search size={28} />
                  <p>Nenhum exercício associado a este treino.</p>
                </div>
              ) : (
                exerciciosTreino.map((exercicio) => (
                  <div
                    className="exercise-item"
                    key={exercicio.idExercicioTreino}
                  >
                    <div>
                      <strong>
                        {obterNomeExercicio(exercicio.idExercicio)}
                      </strong>

                      <span>
                        {exercicio.series} séries · {exercicio.repeticoes} repetições
                        · {exercicio.carga ?? 0} kg
                      </span>
                    </div>

                    <div className="exercise-actions">
                      <button
                        className="action-icon"
                        title="Editar exercício"
                        onClick={() => prepararEdicaoExercicio(exercicio)}
                      >
                        <Pencil size={15} />
                      </button>

                      <button
                        className="action-icon delete"
                        title="Remover exercício"
                        onClick={() => removerExercicio(exercicio)}
                      >
                        <Trash2 size={15} />
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>

            <div className="exercise-form-section">
              <h3>
                {associacaoEditando
                  ? "EDITAR EXERCÍCIO"
                  : "ADICIONAR EXERCÍCIO"}
              </h3>

              <form onSubmit={salvarExercicio} className="modal-form">
                <label>Exercício</label>

                <select
                  value={formExercicio.idExercicio}
                  onChange={(event) =>
                    setFormExercicio({
                      ...formExercicio,
                      idExercicio: event.target.value
                    })
                  }
                  required
                  disabled={Boolean(associacaoEditando)}
                >
                  <option value="">Selecione um exercício</option>

                  {exerciciosDisponiveis.map((exercicio) => (
                    <option
                      key={exercicio.idExercicio}
                      value={exercicio.idExercicio}
                    >
                      {exercicio.nome}
                    </option>
                  ))}
                </select>

                <div className="exercise-fields">
                  <div>
                    <label>Séries</label>
                    <input
                      type="number"
                      min="1"
                      value={formExercicio.series}
                      onChange={(event) =>
                        setFormExercicio({
                          ...formExercicio,
                          series: event.target.value
                        })
                      }
                      required
                    />
                  </div>

                  <div>
                    <label>Repetições</label>
                    <input
                      type="number"
                      min="1"
                      value={formExercicio.repeticoes}
                      onChange={(event) =>
                        setFormExercicio({
                          ...formExercicio,
                          repeticoes: event.target.value
                        })
                      }
                      required
                    />
                  </div>

                  <div>
                    <label>Carga (kg)</label>
                    <input
                      type="number"
                      min="0"
                      step="0.5"
                      value={formExercicio.carga}
                      onChange={(event) =>
                        setFormExercicio({
                          ...formExercicio,
                          carga: event.target.value
                        })
                      }
                    />
                  </div>
                </div>

                {mensagem && (
                  <p className="form-error">{mensagem}</p>
                )}

                <div className="exercise-form-actions">
                  {associacaoEditando && (
                    <button
                      type="button"
                      className="secondary-button"
                      onClick={cancelarEdicaoExercicio}
                    >
                      CANCELAR
                    </button>
                  )}

                  <button
                    type="submit"
                    className="primary-button"
                    disabled={salvando || exerciciosDisponiveis.length === 0}
                  >
                    {salvando
                      ? "SALVANDO..."
                      : associacaoEditando
                        ? "SALVAR ALTERAÇÕES"
                        : "ADICIONAR AO TREINO"}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

    </div>
  );
}
