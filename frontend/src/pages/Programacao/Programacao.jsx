
import { useEffect, useState } from "react";
import {
  ChevronLeft,
  ChevronRight,
  Plus,
  X,
  CalendarDays,
  Dumbbell,
  Coffee,
  RefreshCw,
  NotebookPen,
  Trash2,
  Save,
  Pencil
} from "lucide-react";

import api from "../../services/api";
import "./Programacao.css";

const MESES = [
  "Janeiro", "Fevereiro", "Março", "Abril",
  "Maio", "Junho", "Julho", "Agosto",
  "Setembro", "Outubro", "Novembro", "Dezembro"
];

const DIAS_SEMANA = [
  "Segunda", "Terça", "Quarta", "Quinta",
  "Sexta", "Sábado", "Domingo"
];

const STATUS = {
  PENDENTE: "Pendente",
  REALIZADO: "Realizado",
  NAO_REALIZADO: "Não realizado"
};

const INTENSIDADES = {
  BAIXA: "Baixa",
  MEDIA: "Média",
  ALTA: "Alta"
};

function formatarData(data) {
  const [ano, mes, dia] = data.split("-");
  return `${dia}/${mes}/${ano}`;
}

function obterDataLocal(date) {
  const ano = date.getFullYear();
  const mes = String(date.getMonth() + 1).padStart(2, "0");
  const dia = String(date.getDate()).padStart(2, "0");

  return `${ano}-${mes}-${dia}`;
}

function gerarCalendario(ano, mes) {
  const primeiroDia = new Date(ano, mes, 1);
  const ultimoDia = new Date(ano, mes + 1, 0);

  const diaInicial = (primeiroDia.getDay() + 6) % 7;
  const dias = [];

  for (let i = 0; i < diaInicial; i++) {
    dias.push(null);
  }

  for (let dia = 1; dia <= ultimoDia.getDate(); dia++) {
    dias.push(dia);
  }

  while (dias.length < 42) {
    dias.push(null);
  }

  return dias;
}

export default function Programacao() {
  const hoje = new Date();

  const [periodizacoes, setPeriodizacoes] = useState([]);
  const [treinos, setTreinos] = useState([]);
  const [calendario, setCalendario] = useState([]);
  const [ocorrencias, setOcorrencias] = useState([]);

  const [periodizacaoSelecionada, setPeriodizacaoSelecionada] =
    useState("");

  const [mesAtual, setMesAtual] = useState(hoje.getMonth());
  const [anoAtual, setAnoAtual] = useState(hoje.getFullYear());

  const [dataSelecionada, setDataSelecionada] = useState(
    obterDataLocal(hoje)
  );

  const [modalAberto, setModalAberto] = useState(false);
  const [treinoSelecionado, setTreinoSelecionado] = useState("");

  // Estados do gerenciamento de exercícios e anotações
  const [modalExerciciosAberto, setModalExerciciosAberto] = useState(false);
  const [ocorrenciaSelecionada, setOcorrenciaSelecionada] = useState(null);
  const [exerciciosOcorrencia, setExerciciosOcorrencia] = useState([]);
  const [anotacoes, setAnotacoes] = useState([]);
  const [formularios, setFormularios] = useState({});
  const [detalhesCarregando, setDetalhesCarregando] = useState(false);
  const [erroDetalhes, setErroDetalhes] = useState("");

  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");

  useEffect(() => {
    carregarDadosIniciais();
  }, []);

  useEffect(() => {
    if (periodizacaoSelecionada) {
      carregarProgramacaoAtualizada();
    } else {
      setCalendario([]);
      setOcorrencias([]);
    }
  }, [periodizacaoSelecionada]);

  async function carregarDadosIniciais() {
    try {
      setCarregando(true);
      setErro("");

      const [periodizacoesResponse, treinosResponse] =
        await Promise.all([
          api.get("/periodizacoes"),
          api.get("/treinos")
        ]);

      const listaPeriodizacoes = periodizacoesResponse.data || [];

      setPeriodizacoes(listaPeriodizacoes);
      setTreinos(treinosResponse.data || []);

      if (listaPeriodizacoes.length > 0) {
        setPeriodizacaoSelecionada(
          listaPeriodizacoes[0].idPeriodizacao
        );
      }
    } catch (error) {
      console.error("Erro ao carregar dados:", error);
      setErro("Não foi possível carregar as informações.");
    } finally {
      setCarregando(false);
    }
  }

  async function carregarProgramacaoAtualizada() {
    if (!periodizacaoSelecionada) return;

    try {
      setCarregando(true);
      setErro("");

      const [calendarioResponse, ocorrenciasResponse] =
        await Promise.all([
          api.get(
            `/periodizacoes/${periodizacaoSelecionada}/calendario`
          ),
          api.get(
            `/periodizacoes/${periodizacaoSelecionada}/treinos`
          )
        ]);

      setCalendario(calendarioResponse.data || []);
      setOcorrencias(ocorrenciasResponse.data || []);
    } catch (error) {
      console.error("Erro ao carregar programação:", error);
      setErro("Não foi possível carregar o calendário.");
    } finally {
      setCarregando(false);
    }
  }

  function mudarMes(direcao) {
    const novaData = new Date(anoAtual, mesAtual + direcao, 1);

    setMesAtual(novaData.getMonth());
    setAnoAtual(novaData.getFullYear());
  }

  function obterOcorrencia(item) {
    return ocorrencias.find(
      (ocorrencia) =>
        ocorrencia.dataTreino === item.data &&
        ocorrencia.idTreino === item.idTreino
    );
  }

  function obterEventosDoDia(data) {
    return calendario.filter((item) => item.data === data);
  }

  async function adicionarTreino(event) {
    event.preventDefault();

    if (!treinoSelecionado || !dataSelecionada) {
      setErro("Selecione um treino e uma data.");
      return;
    }

    try {
      setErro("");
      setMensagem("");

      await api.post("/periodizacoes/treinos", {
        dataTreino: dataSelecionada,
        idPeriodizacao: periodizacaoSelecionada,
        idTreino: treinoSelecionado
      });

      setMensagem("Treino programado com sucesso!");
      setModalAberto(false);
      setTreinoSelecionado("");

      await carregarProgramacaoAtualizada();
    } catch (error) {
      console.error("Erro ao programar treino:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível programar o treino."
      );
    }
  }

  async function atualizarStatus(idOcorrencia, novoStatus) {
    try {
      setErro("");
      setMensagem("");

      await api.put(
        `/periodizacoes/treinos/${idOcorrencia}/status`,
        { status: novoStatus }
      );

      setMensagem("Status atualizado com sucesso!");

      await carregarProgramacaoAtualizada();
    } catch (error) {
      console.error("Erro ao atualizar status:", error);

      setErro(
        error.response?.data?.message ||
        "Não foi possível atualizar o status."
      );
    }
  }

  function abrirModal(data) {
    setDataSelecionada(data);
    setTreinoSelecionado("");
    setErro("");
    setModalAberto(true);
  }

  // Carrega exercícios e anotações da ocorrência selecionada
  async function abrirGerenciadorExercicios(evento, ocorrencia) {
    if (!ocorrencia?.idPeriodizacaoTreino) {
      setErroDetalhes(
        "Não foi possível identificar a ocorrência deste treino."
      );
      return;
    }

    setOcorrenciaSelecionada({
      ...ocorrencia,
      nomeTreino: evento.nomeTreino
    });

    setModalExerciciosAberto(true);
    setDetalhesCarregando(true);
    setErroDetalhes("");
    setExerciciosOcorrencia([]);
    setAnotacoes([]);
    setFormularios({});

    try {
      const [
        exerciciosTreinoResponse,
        exerciciosResponse,
        anotacoesResponse
      ] = await Promise.all([
        api.get(`/treinos/${evento.idTreino}/exercicios`),
        api.get("/exercicios"),
        api.get(
          `/exercicio-notes/ocorrencia/${ocorrencia.idPeriodizacaoTreino}`
        )
      ]);

      const exerciciosDoTreino = exerciciosTreinoResponse.data || [];
      const todosExercicios = exerciciosResponse.data || [];
      const notas = anotacoesResponse.data || [];

      // Relaciona o exercício associado ao treino com seu cadastro
      const exerciciosComDados = exerciciosDoTreino.map((item) => {
        const exercicio = todosExercicios.find(
          (ex) => ex.idExercicio === item.idExercicio
        );

        return {
          ...item,
          nomeExercicio: exercicio?.nome || "Exercício sem nome",
          descricaoExercicio: exercicio?.descricao || ""
        };
      });

      setExerciciosOcorrencia(exerciciosComDados);
      setAnotacoes(notas);

      // Preenche os formulários com as anotações existentes
      const formulariosIniciais = {};

      exerciciosComDados.forEach((exercicio) => {
        const nota = notas.find(
          (item) =>
            item.idExercicioTreino === exercicio.idExercicioTreino
        );

        formulariosIniciais[exercicio.idExercicioTreino] = {
          anotacao: nota?.anotacao || "",
          intensidade: nota?.intensidade || "MEDIA"
        };
      });

      setFormularios(formulariosIniciais);
    } catch (error) {
      console.error("Erro ao carregar exercícios e anotações:", error);

      setErroDetalhes(
        error.response?.data?.message ||
        "Não foi possível carregar os exercícios desta ocorrência."
      );
    } finally {
      setDetalhesCarregando(false);
    }
  }

  function atualizarFormulario(idExercicioTreino, campo, valor) {
    setFormularios((anterior) => ({
      ...anterior,
      [idExercicioTreino]: {
        ...anterior[idExercicioTreino],
        [campo]: valor
      }
    }));
  }

  async function salvarAnotacao(exercicio) {
    const idExercicioTreino = exercicio.idExercicioTreino;
    const formulario = formularios[idExercicioTreino];

    if (!formulario?.anotacao?.trim()) {
      setErroDetalhes("Digite uma anotação antes de salvar.");
      return;
    }

    try {
      setErroDetalhes("");

      const notaExistente = anotacoes.find(
        (nota) => nota.idExercicioTreino === idExercicioTreino
      );

      const payload = {
        anotacao: formulario.anotacao.trim(),
        intensidade: formulario.intensidade,
        idPeriodizacaoTreino:
          ocorrenciaSelecionada.idPeriodizacaoTreino,
        idExercicioTreino
      };

      if (notaExistente) {
        await api.put(
          `/exercicio-notes/${notaExistente.idNote}`,
          payload
        );
      } else {
        await api.post("/exercicio-notes", payload);
      }

      // Atualiza as anotações após salvar
      const response = await api.get(
        `/exercicio-notes/ocorrencia/${ocorrenciaSelecionada.idPeriodizacaoTreino}`
      );

      setAnotacoes(response.data || []);
      setMensagem(
        notaExistente
          ? "Anotação atualizada com sucesso!"
          : "Anotação salva com sucesso!"
      );
    } catch (error) {
      console.error("Erro ao salvar anotação:", error);

      setErroDetalhes(
        error.response?.data?.message ||
        "Não foi possível salvar a anotação."
      );
    }
  }

  async function excluirAnotacao(idNote) {
    const confirmar = window.confirm(
      "Deseja realmente excluir esta anotação?"
    );

    if (!confirmar) return;

    try {
      setErroDetalhes("");

      await api.delete(`/exercicio-notes/${idNote}`);

      setAnotacoes((anterior) =>
        anterior.filter((nota) => nota.idNote !== idNote)
      );

      setMensagem("Anotação excluída com sucesso!");
    } catch (error) {
      console.error("Erro ao excluir anotação:", error);

      setErroDetalhes(
        error.response?.data?.message ||
        "Não foi possível excluir a anotação."
      );
    }
  }

  const dias = gerarCalendario(anoAtual, mesAtual);
  const eventosSelecionados = obterEventosDoDia(dataSelecionada);

  return (
    <section className="programacao-page">

      <div className="programacao-header">
        <div>
          <span className="programacao-subtitle">
            ORGANIZAÇÃO DOS TREINAMENTOS
          </span>

          <h1>Programação</h1>

          <p>
            Organize seus treinos e acompanhe sua evolução.
          </p>
        </div>

        <button
          className="btn-atualizar"
          onClick={carregarProgramacaoAtualizada}
          disabled={!periodizacaoSelecionada || carregando}
        >
          <RefreshCw size={17} />
          Atualizar
        </button>
      </div>

      {erro && (
        <div className="programacao-alerta erro">
          {erro}
        </div>
      )}

      {mensagem && (
        <div className="programacao-alerta sucesso">
          {mensagem}
        </div>
      )}

      <div className="programacao-filtros">
        <div className="filtro-periodizacao">
          <label>Periodização selecionada</label>

          <select
            value={periodizacaoSelecionada}
            onChange={(e) =>
              setPeriodizacaoSelecionada(e.target.value)
            }
          >
            <option value="">Selecione uma periodização</option>

            {periodizacoes.map((periodizacao) => (
              <option
                key={periodizacao.idPeriodizacao}
                value={periodizacao.idPeriodizacao}
              >
                {periodizacao.nome}
              </option>
            ))}
          </select>
        </div>
      </div>

      {!carregando && periodizacoes.length === 0 && (
        <div className="programacao-vazio">
          <CalendarDays size={36} />
          <h3>Nenhuma periodização encontrada</h3>
          <p>
            Cadastre uma periodização antes de programar seus treinos.
          </p>
        </div>
      )}

      {periodizacaoSelecionada && (
        <div className="programacao-layout">

          <div className="calendario-container">

            <div className="calendario-header">
              <div>
                <h2>
                  {MESES[mesAtual]} {anoAtual}
                </h2>
                <span>Calendário mensal</span>
              </div>

              <div className="calendario-navegacao">
                <button onClick={() => mudarMes(-1)}>
                  <ChevronLeft size={20} />
                </button>

                <button
                  onClick={() => {
                    setMesAtual(hoje.getMonth());
                    setAnoAtual(hoje.getFullYear());
                  }}
                >
                  Hoje
                </button>

                <button onClick={() => mudarMes(1)}>
                  <ChevronRight size={20} />
                </button>
              </div>
            </div>

            <div className="calendario-grade">

              {DIAS_SEMANA.map((dia) => (
                <div className="calendario-dia-semana" key={dia}>
                  {dia}
                </div>
              ))}

              {dias.map((dia, index) => {
                if (!dia) {
                  return (
                    <div
                      className="calendario-dia vazio"
                      key={`vazio-${index}`}
                    />
                  );
                }

                const data = obterDataLocal(
                  new Date(anoAtual, mesAtual, dia)
                );

                const eventos = obterEventosDoDia(data);
                const selecionado = dataSelecionada === data;
                const ehHoje = obterDataLocal(hoje) === data;

                return (
                  <button
                    key={data}
                    className={`calendario-dia ${
                      selecionado ? "selecionado" : ""
                    } ${ehHoje ? "hoje" : ""}`}
                    onClick={() => setDataSelecionada(data)}
                  >
                    <span className="numero-dia">{dia}</span>

                    <div className="calendario-eventos">
                      {eventos.slice(0, 2).map((evento, i) => (
                        <span
                          key={`${evento.idTreino || "descanso"}-${i}`}
                          className={`evento-calendario ${
                            evento.diaDescanso
                              ? "evento-descanso"
                              : `evento-${(
                                  evento.status || "pendente"
                                ).toLowerCase()}`
                          }`}
                        >
                          {evento.diaDescanso
                            ? "Descanso"
                            : evento.nomeTreino}
                        </span>
                      ))}

                      {eventos.length > 2 && (
                        <span className="mais-eventos">
                          +{eventos.length - 2} mais
                        </span>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>

            <div className="calendario-legenda">
              <span>
                <i className="legenda-pendente" /> Pendente
              </span>
              <span>
                <i className="legenda-realizado" /> Realizado
              </span>
              <span>
                <i className="legenda-nao-realizado" /> Não realizado
              </span>
              <span>
                <i className="legenda-descanso" /> Descanso
              </span>
            </div>
          </div>

          <aside className="programacao-detalhes">

            <div className="detalhes-header">
              <div>
                <span>DETALHES DO DIA</span>
                <h2>{formatarData(dataSelecionada)}</h2>
              </div>

              <CalendarDays size={22} />
            </div>

            <button
              className="btn-adicionar-treino"
              onClick={() => abrirModal(dataSelecionada)}
            >
              <Plus size={18} />
              Programar treino
            </button>

            <div className="eventos-dia">

              {eventosSelecionados.length === 0 ? (
                <div className="dia-sem-eventos">
                  <Coffee size={30} />
                  <p>Nenhuma atividade programada para este dia.</p>
                </div>
              ) : (
                eventosSelecionados.map((evento, index) => {
                  const ocorrencia = obterOcorrencia(evento);

                  return (
                    <div
                      className="evento-detalhe"
                      key={`${
                        evento.idTreino || "descanso"
                      }-${index}`}
                    >
                      {evento.diaDescanso ? (
                        <>
                          <div className="evento-detalhe-icone descanso">
                            <Coffee size={20} />
                          </div>

                          <div className="evento-detalhe-info">
                            <h3>Dia de descanso</h3>
                            <span>Recuperação</span>
                          </div>
                        </>
                      ) : (
                        <>
                          <div className="evento-detalhe-icone">
                            <Dumbbell size={20} />
                          </div>

                          <div className="evento-detalhe-info">
                            <h3>{evento.nomeTreino}</h3>

                            <span>
                              {STATUS[evento.status] || evento.status}
                            </span>
                          </div>

                          {ocorrencia && (
                            <div className="evento-detalhe-acoes">
                              <select
                                className="status-select"
                                value={ocorrencia.status}
                                onChange={(e) =>
                                  atualizarStatus(
                                    ocorrencia.idPeriodizacaoTreino,
                                    e.target.value
                                  )
                                }
                              >
                                <option value="PENDENTE">Pendente</option>
                                <option value="REALIZADO">Realizado</option>
                                <option value="NAO_REALIZADO">
                                  Não realizado
                                </option>
                              </select>

                              <button
                                type="button"
                                className="btn-gerenciar-exercicios"
                                onClick={() =>
                                  abrirGerenciadorExercicios(
                                    evento,
                                    ocorrencia
                                  )
                                }
                              >
                                <NotebookPen size={16} />
                                Gerenciar exercícios
                              </button>
                            </div>
                          )}
                        </>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          </aside>
        </div>
      )}

      {carregando && (
        <div className="programacao-carregando">
          Carregando programação...
        </div>
      )}

      {/* Modal para programar treino */}
      {modalAberto && (
        <div
          className="modal-overlay"
          onClick={() => setModalAberto(false)}
        >
          <div
            className="modal-programacao"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="modal-programacao-header">
              <div>
                <span>NOVA ATIVIDADE</span>
                <h2>Programar treino</h2>
              </div>

              <button onClick={() => setModalAberto(false)}>
                <X size={20} />
              </button>
            </div>

            <form onSubmit={adicionarTreino}>

              <div className="campo-programacao">
                <label>Data</label>

                <input
                  type="date"
                  value={dataSelecionada}
                  onChange={(e) => setDataSelecionada(e.target.value)}
                  required
                />
              </div>

              <div className="campo-programacao">
                <label>Treino</label>

                <select
                  value={treinoSelecionado}
                  onChange={(e) => setTreinoSelecionado(e.target.value)}
                  required
                >
                  <option value="">Selecione um treino</option>

                  {treinos.map((treino) => (
                    <option
                      key={treino.idTreino}
                      value={treino.idTreino}
                    >
                      {treino.nome}
                    </option>
                  ))}
                </select>
              </div>

              <div className="modal-programacao-acoes">
                <button
                  type="button"
                  className="btn-cancelar"
                  onClick={() => setModalAberto(false)}
                >
                  Cancelar
                </button>

                <button
                  type="submit"
                  className="btn-confirmar"
                >
                  <Plus size={17} />
                  Programar
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal de exercícios e anotações */}
      {modalExerciciosAberto && (
        <div
          className="modal-overlay"
          onClick={() => setModalExerciciosAberto(false)}
        >
          <div
            className="modal-exercicios"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="modal-programacao-header">
              <div>
                <span>REGISTRO DO TREINO</span>
                <h2>
                  {ocorrenciaSelecionada?.nomeTreino || "Exercícios"}
                </h2>
                <p>
                  {ocorrenciaSelecionada?.dataTreino
                    ? formatarData(ocorrenciaSelecionada.dataTreino)
                    : ""}
                </p>
              </div>

              <button onClick={() => setModalExerciciosAberto(false)}>
                <X size={20} />
              </button>
            </div>

            {erroDetalhes && (
              <div className="programacao-alerta erro">
                {erroDetalhes}
              </div>
            )}

            {detalhesCarregando ? (
              <div className="programacao-carregando">
                Carregando exercícios...
              </div>
            ) : exerciciosOcorrencia.length === 0 ? (
              <div className="dia-sem-eventos">
                <Dumbbell size={30} />
                <p>Nenhum exercício encontrado neste treino.</p>
              </div>
            ) : (
              <div className="lista-exercicios-notas">
                {exerciciosOcorrencia.map((exercicio) => {
                  const id = exercicio.idExercicioTreino;
                  const formulario = formularios[id] || {
                    anotacao: "",
                    intensidade: "MEDIA"
                  };

                  const notaExistente = anotacoes.find(
                    (nota) => nota.idExercicioTreino === id
                  );

                  return (
                    <div className="exercicio-nota-card" key={id}>
                      <div className="exercicio-nota-header">
                        <div>
                          <span>EXERCÍCIO</span>
                          <h3>{exercicio.nomeExercicio}</h3>
                          {exercicio.descricaoExercicio && (
                            <p>{exercicio.descricaoExercicio}</p>
                          )}
                        </div>

                        {notaExistente && (
                          <span className="nota-salva">
                            Anotação salva
                          </span>
                        )}
                      </div>

                      <div className="exercicio-nota-info">
                        <span>
                          {exercicio.series} séries
                        </span>
                        <span>
                          {exercicio.repeticoes} repetições
                        </span>
                        {exercicio.carga != null && (
                          <span>
                            Carga: {exercicio.carga}
                          </span>
                        )}
                      </div>

                      <div className="campo-nota">
                        <label>Anotação</label>
                        <textarea
                          rows={3}
                          placeholder="Registre como foi a execução deste exercício..."
                          value={formulario.anotacao}
                          onChange={(e) =>
                            atualizarFormulario(
                              id,
                              "anotacao",
                              e.target.value
                            )
                          }
                        />
                      </div>

                      <div className="campo-nota">
                        <label>Intensidade</label>
                        <select
                          value={formulario.intensidade}
                          onChange={(e) =>
                            atualizarFormulario(
                              id,
                              "intensidade",
                              e.target.value
                            )
                          }
                        >
                          <option value="BAIXA">Baixa</option>
                          <option value="MEDIA">Média</option>
                          <option value="ALTA">Alta</option>
                        </select>
                      </div>

                      <div className="exercicio-nota-acoes">
                        {notaExistente && (
                          <button
                            type="button"
                            className="btn-excluir-nota"
                            onClick={() =>
                              excluirAnotacao(notaExistente.idNote)
                            }
                          >
                            <Trash2 size={16} />
                            Excluir
                          </button>
                        )}

                        <button
                          type="button"
                          className="btn-salvar-nota"
                          onClick={() => salvarAnotacao(exercicio)}
                        >
                          {notaExistente ? (
                            <Pencil size={16} />
                          ) : (
                            <Save size={16} />
                          )}

                          {notaExistente ? "Atualizar anotação" : "Salvar anotação"}
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}

            <div className="modal-programacao-acoes">
              <button
                type="button"
                className="btn-cancelar"
                onClick={() => setModalExerciciosAberto(false)}
              >
                Fechar
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
