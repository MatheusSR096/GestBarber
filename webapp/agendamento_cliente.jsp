<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.HorarioDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Servico"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  Integer sessionId = (Integer) session.getAttribute("userId");
  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  List<Barbeiro> barbeiros = java.util.Collections.emptyList();
  List<Servico> servicos = java.util.Collections.emptyList();
  Map<Integer, String> barbeiroNomes = new HashMap<>();
  Map<Integer, java.util.List<AgendamentoServico>> agendamentoServicos = new HashMap<>();
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  java.time.format.DateTimeFormatter tf = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
  try {
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    HorarioDAO horarioDAO = new HorarioDAO(Conexao.getConnection());
    ServicoDAO servicoDAO = new ServicoDAO(Conexao.getConnection());
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    barbeiros = barbeiroDAO.listarTodosBarbeiros();
    java.util.List<Barbeiro> barbeirosComHorario = new java.util.ArrayList<>();
    for (Barbeiro b : barbeiros) {
      try {
        if (!horarioDAO.listarHorariosPorBarbeiro(b.getIdBarbeiro()).isEmpty()) {
          barbeirosComHorario.add(b);
        }
      } catch (Exception ignored) {
      }
    }
    barbeiros = barbeirosComHorario;
    servicos = servicoDAO.listarServicos();
    for (Barbeiro b : barbeiros) {
      barbeiroNomes.put(b.getIdBarbeiro(), b.getNomeBarbeiro());
    }
    if (sessionId != null) {
      java.util.List<Agendamento> filtro = new java.util.ArrayList<>();
      for (Agendamento a : agendamentos) {
        if (a.getIdCliente() == sessionId) {
          filtro.add(a);
        }
      }
      agendamentos = filtro;
    }
    java.util.List<Integer> ids = new java.util.ArrayList<>();
    for (Agendamento a : agendamentos) {
      ids.add(a.getIdAgendamento());
    }
    java.util.List<AgendamentoServico> itens = agendamentoServicoDAO.listarPorAgendamentos(ids);
    for (AgendamentoServico item : itens) {
      int idAg = item.getAgendamento().getIdAgendamento();
      java.util.List<AgendamentoServico> lista = agendamentoServicos.get(idAg);
      if (lista == null) {
        lista = new java.util.ArrayList<>();
        agendamentoServicos.put(idAg, lista);
      }
      lista.add(item);
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Agendamento</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="agendamento" data-role="<%= session.getAttribute("userRole") %>">
  <div class="app">
    <aside class="sidebar">
      <div class="logo">GestBarber</div>
      <nav class="nav">
        <a href="dashboard_cliente.jsp" data-page="dashboard-cliente">Meu painel</a>
        <a href="agendamento_cliente.jsp" data-page="agendamento">Agendamentos</a>
        <a href="LogoutController">Sair</a>
      </nav>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <h1>Agendar horario</h1>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo agendamento</h3>
          <form class="form" data-agendamento-form method="post" action="<%= request.getContextPath() %>/AgendamentoLegacyController">
            <div class="alert" data-agendamento-alert hidden></div>
            <% if ("horario_passado".equals(request.getParameter("erro"))) { %>
              <div class="alert">Nao e possivel agendar em horarios ja passados.</div>
            <% } %>
            <input type="hidden" name="action" value="adicionar" />
            <input type="hidden" name="id_cliente" value="<%= sessionId != null ? sessionId : "" %>" />
            <div class="field">
              <label>Barbeiro</label>
              <select name="id_barbeiro" required>
                <option value="">Selecione</option>
                <% for (Barbeiro b : barbeiros) { %>
                  <option value="<%= b.getIdBarbeiro() %>"><%= b.getNomeBarbeiro() %></option>
                <% } %>
              </select>
            </div>
            <div class="field">
              <label>Servicos</label>
              <div class="grid" data-servicos-lista style="gap: 8px;">
                <% for (Servico s : servicos) { %>
                  <label style="display:flex;align-items:center;gap:8px;justify-content:space-between;white-space:nowrap;">
                    <span><%= s.getNomeServico() %> (<%= s.getDuracaoMinutosServico() %> min)</span>
                    <input type="checkbox" name="servicoIds" value="<%= s.getIdServico() %>" />
                  </label>
                <% } %>
              </div>
              <small>Selecione um ou mais servicos.</small>
            </div>
            <div class="field">
              <label>Data</label>
              <input
                type="date"
                name="data_display"
                data-date-field
                data-data-escolhida
                lang="pt-BR"
                required
              />
            </div>
            <div class="field">
              <label>Escolha um horario</label>
              <div class="availability-grid" data-disponibilidade-grid>
                <div class="time-slot">
                  <span>Selecione um barbeiro para ver os horarios.</span>
                  <span class="badge">--</span>
                </div>
              </div>
            </div>
            <input type="hidden" name="data" />
            <input type="hidden" name="hora" />
            <input type="hidden" name="hora_fim" />
            <input type="hidden" name="status" value="Agendado" />
            <div class="field">
              <label>Observacoes</label>
              <textarea name="observacoes" data-observacoes placeholder="Opcional"></textarea>
            </div>
            <button class="btn">Solicitar agendamento</button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Agendamentos</h3>
          <table class="table" data-agendamento-table>
            <thead>
              <tr>
                <th>Data</th>
                <th>Horario</th>
                <th>Servicos</th>
                <th>Barbeiro</th>
                <th>Status</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (agendamentos == null || agendamentos.isEmpty()) { %>
                <tr>
                  <td colspan="6">Sem agendamentos cadastrados.</td>
                </tr>
              <% } else { %>
                <% for (Agendamento a : agendamentos) { %>
                  <%
                    String servicosLabel = "-";
                    java.util.List<AgendamentoServico> itens = agendamentoServicos.get(a.getIdAgendamento());
                    if (itens != null && !itens.isEmpty()) {
                      StringBuilder sb = new StringBuilder();
                      for (AgendamentoServico item : itens) {
                        String nome = item.getServico() != null ? item.getServico().getNomeServico() : null;
                        if (nome == null || nome.trim().isEmpty()) {
                          continue;
                        }
                        if (sb.length() > 0) {
                          sb.append(", ");
                        }
                        sb.append(nome.trim());
                      }
                      if (sb.length() > 0) {
                        servicosLabel = sb.toString();
                      }
                    }
                  %>
                  <tr>
                    <td><%= a.getDataAgendamento() != null ? a.getDataAgendamento().format(dtf) : "" %></td>
                    <td>
                      <%= a.getHoraInicioAgendamento() != null ? a.getHoraInicioAgendamento().format(tf) : "" %>
                      <%= a.getHoraFimAgendamento() != null ? " - " + a.getHoraFimAgendamento().format(tf) : "" %>
                    </td>
                    <td><%= servicosLabel %></td>
                    <td><%= barbeiroNomes.getOrDefault(a.getIdBarbeiro(), "Barbeiro") %></td>
                    <td><%= a.getStatusAgendamento() %></td>
                    <td>
                      <% if (a.getStatusAgendamento() != null && "Agendado".equalsIgnoreCase(a.getStatusAgendamento())) { %>
                        <form method="post" action="<%= request.getContextPath() %>/AgendamentoLegacyController" style="display:inline;">
                          <input type="hidden" name="action" value="deletar" />
                          <input type="hidden" name="id" value="<%= a.getIdAgendamento() %>" />
                          <input type="hidden" name="redirect" value="agendamento_cliente.jsp" />
                          <button class="btn ghost" type="submit" onclick="return confirm('Deseja cancelar este agendamento?')">Cancelar</button>
                        </form>
                      <% } else { %>
                        -
                      <% } %>
                    </td>
                  </tr>
                <% } %>
              <% } %>
            </tbody>
          </table>
        </article>
      </section>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
  <script src="assets/js/agendamento_cliente.js" defer></script>
</body>
</html>
