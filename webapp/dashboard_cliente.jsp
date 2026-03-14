<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ClienteDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  Integer sessionId = (Integer) session.getAttribute("userId");
  Cliente clientePerfil = null;
  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  List<Barbeiro> barbeiros = java.util.Collections.emptyList();
  Map<Integer, String> barbeiroNomes = new HashMap<>();
  Map<Integer, java.util.List<AgendamentoServico>> agendamentoServicos = new HashMap<>();
  Map<Integer, Float> agendamentoTotais = new HashMap<>();
  LocalDate hoje = LocalDate.now();
  LocalDate inicioMes = hoje.withDayOfMonth(1);
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  java.time.format.DateTimeFormatter tf = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
  try {
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    barbeiros = barbeiroDAO.listarTodosBarbeiros();
    if (sessionId != null) {
      clientePerfil = clienteDAO.buscarClientePorId(sessionId);
    }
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
      agendamentoTotais.put(idAg, agendamentoTotais.getOrDefault(idAg, 0f) + item.getValor());
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Minha Conta</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="dashboard-cliente" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Minha conta</h1>
          <span class="tag">Agenda pessoal</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Proximos agendamentos</h3>
          <table class="table" data-table-inline>
            <thead>
              <tr>
                <th>Data</th>
                <th>Horario</th>
                <th>Servicos</th>
                <th>Barbeiro</th>
              </tr>
            </thead>
            <tbody data-dashboard-usuario-proximos>
              <% boolean hasProximos = false; %>
              <% for (Agendamento a : agendamentos) { %>
                <% if (a.getStatusAgendamento() == null || !"Agendado".equalsIgnoreCase(a.getStatusAgendamento())) { continue; } %>
                <% if (a.getDataAgendamento() == null || a.getDataAgendamento().isBefore(hoje)) { continue; } %>
                <% hasProximos = true; %>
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
                  <td><%= a.getDataAgendamento().format(dtf) %></td>
                  <td>
                    <%= a.getHoraInicioAgendamento() != null ? a.getHoraInicioAgendamento().format(tf) : "" %>
                    <%= a.getHoraFimAgendamento() != null ? " - " + a.getHoraFimAgendamento().format(tf) : "" %>
                  </td>
                  <td><%= servicosLabel %></td>
                  <td><%= barbeiroNomes.getOrDefault(a.getIdBarbeiro(), "Barbeiro") %></td>
                </tr>
              <% } %>
              <% if (!hasProximos) { %>
                <tr>
                  <td colspan="4">Sem agendamentos futuros.</td>
                </tr>
              <% } %>
            </tbody>
          </table>
        </article>

        <article class="card" data-stagger>
          <h3>Historico recente</h3>
          <table class="table" data-table-inline>
            <thead>
              <tr>
                <th>Data</th>
                <th>Horario</th>
                <th>Servicos</th>
                <th>Valor</th>
              </tr>
            </thead>
            <tbody data-dashboard-usuario-historico>
              <% boolean hasHistorico = false; %>
              <% for (Agendamento a : agendamentos) { %>
                <% if (a.getDataAgendamento() == null || a.getDataAgendamento().isBefore(inicioMes)) { continue; } %>
                <% hasHistorico = true; %>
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
                  float total = agendamentoTotais.getOrDefault(a.getIdAgendamento(), 0f);
                  String totalFormatado = String.format(new java.util.Locale("pt", "BR"), "%.2f", total);
                %>
                <tr>
                  <td><%= a.getDataAgendamento().format(dtf) %></td>
                  <td>
                    <%= a.getHoraInicioAgendamento() != null ? a.getHoraInicioAgendamento().format(tf) : "" %>
                    <%= a.getHoraFimAgendamento() != null ? " - " + a.getHoraFimAgendamento().format(tf) : "" %>
                  </td>
                  <td><%= servicosLabel %></td>
                  <td>R$ <%= totalFormatado %></td>
                </tr>
              <% } %>
              <% if (!hasHistorico) { %>
                <tr>
                  <td colspan="4">Sem historico recente.</td>
                </tr>
              <% } %>
            </tbody>
          </table>
        </article>
      </section>

      <section class="grid cols-2" style="margin-top: 24px;">
        <article class="card" data-stagger>
          <h3>Meu perfil</h3>
          <form class="form" method="post" action="<%= request.getContextPath() %>/ClienteController">
            <input type="hidden" name="action" value="editarPerfil" />
            <input type="hidden" name="idCliente" value="<%= sessionId != null ? sessionId : "" %>" />
            <div class="field">
              <label>Nome</label>
              <input type="text" name="nomeCliente" placeholder="Seu nome" value="<%= clientePerfil != null ? clientePerfil.getNomeCliente() : "" %>" required />
            </div>
            <div class="field">
              <label>Telefone</label>
              <input type="tel" name="telefoneCliente" placeholder="(11) 99999-0000" value="<%= clientePerfil != null ? clientePerfil.getTelefoneCliente() : "" %>" required />
            </div>
            <div class="field">
              <label>Senha</label>
              <input type="password" name="senhaCliente" placeholder="Nova senha (opcional)" />
            </div>
            <button class="btn">Salvar perfil</button>
          </form>
        </article>

      </section>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
</body>
</html>
