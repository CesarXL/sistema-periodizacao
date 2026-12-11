
import { useEffect, useMemo, useState } from "react";
import {
  Search,
  Plus,
  Dumbbell,
  Pencil,
  Trash2,
  X,
  Globe,
  User,
  RefreshCw
} from "lucide-react";

import api from "../../services/api";
import "./Exercicios.css";

export default function Exercicios() {
  const [exercicios, setExercicios] = useState([]);
  const [busca, setBusca] = useState("");
  const [carregando, setCarregando] = useState(false);

  const [modalAberto, setModalAberto] = useState(false);
  const [modoEdicao, setModoEdicao] = useState(false);
  const [exercicioSelecionado, setExercicioSelecionado] = useState(null);

  const [nome, setNome] = useState("");
  const [descricao, setDescricao] = useState("");

  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");

  useEffect(() => {
    carregarExercicios();
  }, []);

  async function carregarExercicios() {
    try {
      setCarregando(true);
      setErro("");

      const response = await api.get("/exercicios");

      setExercicios(response.data || []);
    } catch (error) {
      console.error("Erro ao carregar exercícios:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível carregar os exercícios."
      );
    } finally {
      setCarregando(false);
    }
  }

  const exerciciosFiltrados = useMemo(() => {
    const termo = busca.toLowerCase().trim();

    if (!termo) return exercicios;

    return exercicios.filter((exercicio) =>
      exercicio.nome?.toLowerCase().includes(termo)
    );
  }, [exercicios, busca]);

  const exerciciosGlobais = exercicios.filter(
    (exercicio) => exercicio.idUsuario == null
  );

  const exerciciosProprios = exercicios.filter(
    (exercicio) => exercicio.idUsuario != null
  );

  function limparFormulario() {
    setNome("");
    setDescricao("");
    setExercicioSelecionado(null);
    setModoEdicao(false);
    setErro("");
  }

  function abrirCadastro() {
    limparFormulario();
    setModalAberto(true);
  }

  function abrirEdicao(exercicio) {
    if (exercicio.idUsuario == null) return;

    setExercicioSelecionado(exercicio);
    setNome(exercicio.nome || "");
    setDescricao(exercicio.descricao || "");
    setModoEdicao(true);
    setErro("");
    setModalAberto(true);
  }

  async function salvarExercicio(event) {
    event.preventDefault();

    if (!nome.trim()) {
      setErro("Informe o nome do exercício.");
      return;
    }

    const dados = {
      nome: nome.trim(),
      descricao: descricao.trim()
    };

    try {
      setErro("");
      setMensagem("");

      if (modoEdicao && exercicioSelecionado) {
        await api.put(
          `/exercicios/${exercicioSelecionado.idExercicio}`,
          dados
        );

        setMensagem("Exercício atualizado com sucesso!");
      } else {
        await api.post("/exercicios", dados);

        setMensagem("Exercício cadastrado com sucesso!");
      }

      setModalAberto(false);
      limparFormulario();

      await carregarExercicios();
    } catch (error) {
      console.error("Erro ao salvar exercício:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível salvar o exercício."
      );
    }
  }

  async function excluirExercicio(exercicio) {
    if (exercicio.idUsuario == null) return;

    const confirmar = window.confirm(
      `Deseja realmente excluir o exercício "${exercicio.nome}"?`
    );

    if (!confirmar) return;

    try {
      setErro("");
      setMensagem("");

      await api.delete(`/exercicios/${exercicio.idExercicio}`);

      setMensagem("Exercício excluído com sucesso!");

      await carregarExercicios();
    } catch (error) {
      console.error("Erro ao excluir exercício:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível excluir o exercício."
      );
    }
  }

  return (
    <section className="exercicios-page">

      {/* Cabeçalho */}
      <header className="exercicios-header">
        <div>
          <span className="exercicios-subtitle">
            BASE DE CONHECIMENTO
          </span>

          <h1>Biblioteca de Exercícios</h1>

          <p>
            Gerencie seus exercícios e explore a biblioteca compartilhada.
          </p>
        </div>

        <button
          className="btn-novo-exercicio"
          onClick={abrirCadastro}
        >
          <Plus size={18} />
          Novo exercício
        </button>
      </header>

      {/* Mensagens */}
      {erro && !modalAberto && (
        <div className="exercicios-alerta erro">
          {erro}
        </div>
      )}

      {mensagem && (
        <div className="exercicios-alerta sucesso">
          {mensagem}
        </div>
      )}

      {/* Indicadores */}
      <div className="exercicios-indicadores">

        <div className="exercicio-indicador">
          <div className="indicador-icone azul">
            <Dumbbell size={21} />
          </div>

          <div>
            <span>Total de exercícios</span>
            <strong>{exercicios.length}</strong>
          </div>
        </div>

        <div className="exercicio-indicador">
          <div className="indicador-icone roxo">
            <Globe size={21} />
          </div>

          <div>
            <span>Exercícios globais</span>
            <strong>{exerciciosGlobais.length}</strong>
          </div>
        </div>

        <div className="exercicio-indicador">
          <div className="indicador-icone verde">
            <User size={21} />
          </div>

          <div>
            <span>Meus exercícios</span>
            <strong>{exerciciosProprios.length}</strong>
          </div>
        </div>

      </div>

      {/* Pesquisa */}
      <div className="exercicios-toolbar">

        <div className="exercicios-busca">
          <Search size={19} />

          <input
            type="text"
            placeholder="Pesquisar exercício pelo nome..."
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
          />

          {busca && (
            <button onClick={() => setBusca("")}>
              <X size={17} />
            </button>
          )}
        </div>

        <button
          className="btn-atualizar-exercicios"
          onClick={carregarExercicios}
          disabled={carregando}
          title="Atualizar exercícios"
        >
          <RefreshCw size={17} />
        </button>

      </div>

      {/* Biblioteca */}
      <div className="exercicios-lista-header">
        <div>
          <h2>Exercícios disponíveis</h2>
          <span>
            {exerciciosFiltrados.length} exercício(s) encontrado(s)
          </span>
        </div>
      </div>

      {carregando ? (
        <div className="exercicios-estado">
          Carregando exercícios...
        </div>
      ) : exerciciosFiltrados.length === 0 ? (
        <div className="exercicios-estado">
          <Dumbbell size={35} />

          <h3>Nenhum exercício encontrado</h3>

          <p>
            {busca
              ? "Tente pesquisar por outro nome."
              : "Cadastre seu primeiro exercício para começar."}
          </p>
        </div>
      ) : (

        <div className="exercicios-grid">

          {exerciciosFiltrados.map((exercicio) => {
            const global = exercicio.idUsuario == null;

            return (
              <article
                className="exercicio-card"
                key={exercicio.idExercicio}
              >

                <div className="exercicio-card-topo">

                  <div className="exercicio-card-icone">
                    <Dumbbell size={23} />
                  </div>

                  <span
                    className={`exercicio-tipo ${global ? "global" : "proprio"}`}
                  >
                    {global ? (
                      <>
                        <Globe size={12} />
                        Global
                      </>
                    ) : (
                      <>
                        <User size={12} />
                        Meu exercício
                      </>
                    )}
                  </span>

                </div>

                <div className="exercicio-card-conteudo">
                  <h3>{exercicio.nome}</h3>

                  <p>
                    {exercicio.descricao ||
                      "Nenhuma descrição cadastrada."}
                  </p>
                </div>

                <div className="exercicio-card-rodape">

                  <span className="exercicio-identificacao">
                    {global
                      ? "Biblioteca compartilhada"
                      : "Criado por você"}
                  </span>

                  {!global && (
                    <div className="exercicio-acoes">

                      <button
                        className="acao-editar"
                        onClick={() => abrirEdicao(exercicio)}
                        title="Editar exercício"
                      >
                        <Pencil size={16} />
                      </button>

                      <button
                        className="acao-excluir"
                        onClick={() => excluirExercicio(exercicio)}
                        title="Excluir exercício"
                      >
                        <Trash2 size={16} />
                      </button>

                    </div>
                  )}

                </div>

              </article>
            );
          })}

        </div>
      )}

      {/* Modal */}
      {modalAberto && (
        <div
          className="modal-overlay"
          onClick={() => setModalAberto(false)}
        >
          <div
            className="modal-exercicio"
            onClick={(e) => e.stopPropagation()}
          >

            <div className="modal-exercicio-header">
              <div>
                <span>
                  {modoEdicao ? "GERENCIAR BIBLIOTECA" : "NOVO CADASTRO"}
                </span>

                <h2>
                  {modoEdicao
                    ? "Editar exercício"
                    : "Cadastrar exercício"}
                </h2>
              </div>

              <button
                onClick={() => setModalAberto(false)}
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={salvarExercicio}>

              {erro && (
                <div className="exercicios-alerta erro">
                  {erro}
                </div>
              )}

              <div className="campo-exercicio">
                <label>Nome do exercício</label>

                <input
                  type="text"
                  placeholder="Ex: Flexão de braço"
                  value={nome}
                  onChange={(e) => setNome(e.target.value)}
                  maxLength={150}
                  required
                />
              </div>

              <div className="campo-exercicio">
                <label>Descrição</label>

                <textarea
                  placeholder="Descreva o exercício..."
                  value={descricao}
                  onChange={(e) => setDescricao(e.target.value)}
                  rows={4}
                />
              </div>

              <div className="modal-exercicio-acoes">

                <button
                  type="button"
                  className="btn-cancelar-exercicio"
                  onClick={() => setModalAberto(false)}
                >
                  Cancelar
                </button>

                <button
                  type="submit"
                  className="btn-salvar-exercicio"
                >
                  {modoEdicao ? "Salvar alterações" : "Cadastrar"}
                </button>

              </div>

            </form>

          </div>
        </div>
      )}

    </section>
  );
}
