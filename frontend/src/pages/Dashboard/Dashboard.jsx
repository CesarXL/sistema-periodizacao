
import { useEffect, useState } from "react";

import {
  Dumbbell,
  CalendarDays,
  Activity,
  Target,
  Clock,
  CheckCircle2,
  CircleDashed,
  XCircle
} from "lucide-react";

import api from "../../services/api";
import "./Dashboard.css";

function obterDataAtual() {
  const hoje = new Date();

  const ano = hoje.getFullYear();
  const mes = String(hoje.getMonth() + 1).padStart(2, "0");
  const dia = String(hoje.getDate()).padStart(2, "0");

  return `${ano}-${mes}-${dia}`;
}

function formatarData(data) {
  if (!data) return "";

  const [ano, mes, dia] = data.split("-");

  return `${dia}/${mes}/${ano}`;
}

export default function Dashboard() {
  const [dados, setDados] = useState({
    treinos: 0,
    periodizacoes: 0,
    realizados: 0,
    pendentes: 0,
    naoRealizados: 0,
    exercicios: 0
  });

  const [proximoTreino, setProximoTreino] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(false);

  useEffect(() => {
    async function carregarDados() {
      try {
        setCarregando(true);
        setErro(false);

        // Busca os dados principais
        const [
          treinosResponse,
          periodizacoesResponse,
          exerciciosResponse
        ] = await Promise.all([
          api.get("/treinos"),
          api.get("/periodizacoes"),
          api.get("/exercicios")
        ]);

        const treinos = treinosResponse.data;
        const periodizacoes = periodizacoesResponse.data;
        const exercicios = exerciciosResponse.data;

        // Busca o calendário de todas as periodizações
        const calendariosResponse = await Promise.all(
          periodizacoes.map((periodizacao) =>
            api.get(
              `/periodizacoes/${periodizacao.idPeriodizacao}/calendario`
            )
          )
        );

        const ocorrencias = calendariosResponse.flatMap(
          (response) => response.data
        );

        // Remove os dias de descanso
        const treinosProgramados = ocorrencias.filter(
          (ocorrencia) => !ocorrencia.diaDescanso
        );

        // Conta os treinos por status
        const realizados = treinosProgramados.filter(
          (ocorrencia) => ocorrencia.status === "REALIZADO"
        ).length;

        const pendentes = treinosProgramados.filter(
          (ocorrencia) => ocorrencia.status === "PENDENTE"
        ).length;

        const naoRealizados = treinosProgramados.filter(
          (ocorrencia) => ocorrencia.status === "NAO_REALIZADO"
        ).length;

        // Identifica o próximo treino pendente
        const hoje = obterDataAtual();

        const proximosTreinos = treinosProgramados
          .filter(
            (ocorrencia) =>
              ocorrencia.status === "PENDENTE" &&
              ocorrencia.data >= hoje
          )
          .sort((a, b) => a.data.localeCompare(b.data));

        setProximoTreino(proximosTreinos[0] || null);

        setDados({
          treinos: treinos.length,
          periodizacoes: periodizacoes.length,
          realizados,
          pendentes,
          naoRealizados,
          exercicios: exercicios.length
        });

      } catch (error) {
        console.error("Erro ao carregar Dashboard:", error);
        setErro(true);
      } finally {
        setCarregando(false);
      }
    }

    carregarDados();
  }, []);

  const stats = [
    {
      title: "TREINOS CADASTRADOS",
      value: dados.treinos,
      description: "Treinos disponíveis",
      icon: Dumbbell
    },
    {
      title: "PERIODIZAÇÕES",
      value: dados.periodizacoes,
      description: "Planejamentos criados",
      icon: CalendarDays
    },
    {
      title: "TREINOS REALIZADOS",
      value: dados.realizados,
      description: "Execuções registradas",
      icon: Activity
    },
    {
      title: "EXERCÍCIOS",
      value: dados.exercicios,
      description: "Na biblioteca",
      icon: Target
    }
  ];

  return (
    <div className="dashboard">

      <section className="welcome-section">
        <div>
          <span className="eyebrow">SISTEMA DE GERENCIAMENTO</span>

          <h1>
            PAINEL <span>PRINCIPAL</span>
          </h1>

          <p>
            Gerencie seus treinos e acompanhe sua evolução.
          </p>
        </div>

        <div className="welcome-decoration">
          <Activity size={65} strokeWidth={1} />
        </div>
      </section>

      {/* Indicadores principais */}
      <section className="stats-grid">
        {stats.map((stat) => {
          const Icon = stat.icon;

          return (
            <div className="stat-card" key={stat.title}>
              <div className="stat-top">
                <span>{stat.title}</span>

                <div className="stat-icon">
                  <Icon size={20} />
                </div>
              </div>

              <h2>
                {carregando ? "..." : erro ? "--" : stat.value}
              </h2>

              <p>{stat.description}</p>
            </div>
          );
        })}
      </section>

      {erro && (
        <p className="dashboard-error">
          Não foi possível carregar os dados do Dashboard.
          Verifique a conexão com o servidor.
        </p>
      )}

      <section className="dashboard-grid">

        {/* Visão geral */}
        <div className="dashboard-panel main-panel">

          <div className="panel-heading">
            <div>
              <span className="eyebrow">ACOMPANHAMENTO</span>
              <h3>Visão geral</h3>
            </div>

            <Activity size={20} />
          </div>

          {carregando ? (
            <div className="empty-state">
              <p>Carregando informações...</p>
            </div>
          ) : (
            <div className="overview-content">

              <div className="overview-item">
                <div className="overview-icon completed">
                  <CheckCircle2 size={20} />
                </div>

                <div className="overview-info">
                  <span>Realizados</span>
                  <strong>{dados.realizados}</strong>
                </div>
              </div>

              <div className="overview-item">
                <div className="overview-icon pending">
                  <CircleDashed size={20} />
                </div>

                <div className="overview-info">
                  <span>Pendentes</span>
                  <strong>{dados.pendentes}</strong>
                </div>
              </div>

              <div className="overview-item">
                <div className="overview-icon missed">
                  <XCircle size={20} />
                </div>

                <div className="overview-info">
                  <span>Não realizados</span>
                  <strong>{dados.naoRealizados}</strong>
                </div>
              </div>

            </div>
          )}
        </div>

        {/* Próximo treino */}
        <div className="dashboard-panel side-panel">

          <div className="panel-heading">
            <div>
              <span className="eyebrow">PLANEJAMENTO</span>
              <h3>Próximo treino</h3>
            </div>

            <Clock size={20} />
          </div>

          {carregando ? (
            <div className="empty-state">
              <p>Carregando informações...</p>
            </div>
          ) : proximoTreino ? (
            <div className="next-workout">

              <div className="next-workout-icon">
                <Dumbbell size={28} />
              </div>

              <span className="next-workout-label">
                PRÓXIMA EXECUÇÃO
              </span>

              <h4>{proximoTreino.nomeTreino}</h4>

              <div className="next-workout-date">
                <CalendarDays size={16} />
                <span>{formatarData(proximoTreino.data)}</span>
              </div>

              <span className="next-workout-status">
                PENDENTE
              </span>

            </div>
          ) : (
            <div className="empty-state">
              <div className="empty-icon">
                <CalendarDays size={30} />
              </div>

              <h4>Sem treino programado</h4>

              <p>
                Não existem treinos pendentes para os próximos dias.
              </p>
            </div>
          )}

        </div>

      </section>

      <div className="dashboard-footer">
        <span>TRAINING SYSTEM</span>
        <span>SEU DESEMPENHO, SOB SEU CONTROLE.</span>
      </div>

    </div>
  );
}
