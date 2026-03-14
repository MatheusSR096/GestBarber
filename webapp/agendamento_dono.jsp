<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ClienteDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.HorarioDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Servico"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  String role = (String) session.getAttribute("userRole");
  Integer sessionId = (Integer) session.getAttribute("userId");
  boolean isCliente = "usuario".equals(role) || "cliente".equals(role);
  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  List<Cliente> clientes = java.util.Collections.emptyList();
  List<Barbeiro> barbeiros = java.util.Collections.emptyList();
  List<Servico> servicos = java.util.Collections.emptyList();
  Map<Integer, String> clienteNomes = new HashMap<>();
  Map<Integer, String> barbeiroNomes = new HashMap<>();
  Map<Integer, java.util.List<AgendamentoServico>> agendamentoServicos = new HashMap<>();
  LocalDate hoje = LocalDate.now();
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  try {
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    HorarioDAO horarioDAO = new HorarioDAO(Conexao.getConnection());
    ServicoDAO servicoDAO = new ServicoDAO(Conexao.getConnection());
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    clientes = clienteDAO.listarClientes();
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
    for (Cliente c : clientes) {
      clienteNomes.put(c.getIdCliente(), c.getNomeCliente());
    }
    for (Barbeiro b : barbeiros) {
      barbeiroNomes.put(b.getIdBarbeiro(), b.getNomeBarbeiro());
    }
    if (isCliente && sessionId != null) {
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
  <title>GestBarber - Agendamentos</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="agendamento" data-role="<%= session.getAttribute("userRole") %>">
  <div class="app">
    <aside class="sidebar">
      <div class="logo">GestBarber</div>
      <nav class="nav">
        <a href="dashboard_dono.jsp" data-page="dashboard">Dashboard</a>
        <a href="agendamento_dono.jsp" data-page="agendamento">Agendamentos</a>
        <a href="clientes_dono.jsp" data-page="clientes">Clientes</a>
        <a href="barbeiros_dono.jsp" data-page="barbeiros">Barbeiros</a>
        <a href="servicos_dono.jsp" data-page="servicos">Servicos</a>
        <a href="produtos_dono.jsp" data-page="produtos">Produtos</a>
        <a href="vendas_dono.jsp" data-page="vendas">Vendas</a>
        <a href="estoque_dono.jsp" data-page="estoque">Estoque</a>
        <a href="horarios_dono.jsp" data-page="horarios">Horarios</a>
        <a href="LogoutController">Sair</a>
      </nav>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <h1>Agendamentos</h1>
          <span class="tag"><%= isCliente ? "Minha agenda" : "Agenda dinamica" %></span>
        </div>
        <% if (!isCliente) { %>
        <% } %>
      </header>

      <section class="calendar">
        <article class="card" data-stagger>
          <h3><%= isCliente ? "Novo agendamento" : "Novo atendimento" %></h3>
          <form class="form" data-agendamento-form method="post" action="<%= request.getContextPath() %>/AgendamentoLegacyController">
            <div class="alert" data-agendamento-alert hidden></div>
            <% if ("horario_passado".equals(request.getParameter("erro"))) { %>
              <div class="alert">Nao e possivel agendar em horarios ja passados.</div>
            <% } %>
            <input type="hidden" name="action" value="adicionar" />
            <% if (!isCliente) { %>
            <div class="split">
              <div class="field">
                <label>Cliente</label>
                <select name="id_cliente" required>
                  <option value="">Selecione</option>
                  <% for (Cliente c : clientes) { %>
                    <option value="<%= c.getIdCliente() %>"><%= c.getNomeCliente() %></option>
                  <% } %>
                </select>
              </div>
              <div class="field">
                <label>Barbeiro</label>
                <select name="id_barbeiro" required>
                  <option value="">Selecione</option>
                  <% for (Barbeiro b : barbeiros) { %>
                    <option value="<%= b.getIdBarbeiro() %>"><%= b.getNomeBarbeiro() %></option>
                  <% } %>
                </select>
              </div>
            </div>
            <% } else { %>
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
            <% } %>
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
            <div class="field">
              <label>Observacoes</label>
              <textarea name="observacoes" placeholder="Preferencia de acabamento, cuidados especiais..."></textarea>
            </div>
            <input type="hidden" name="status" value="Agendado" />
            <button class="btn"><%= isCliente ? "Solicitar agendamento" : "Confirmar agendamento" %></button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3><%= isCliente ? "Meus horarios" : "Agenda do dia" %></h3>
          <table class="table">
            <thead>
              <tr>
                <th>Data</th>
                <th>Horario</th>
                <th>Servicos</th>
                <th>Cliente</th>
                <th>Barbeiro</th>
                <th>Status</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (agendamentos == null || agendamentos.isEmpty()) { %>
                <tr>
                  <td colspan="7">Sem horarios carregados.</td>
                </tr>
              <% } else { %>
                <% boolean any = false; %>
                <% for (Agendamento a : agendamentos) { %>
                  <% if (!isCliente && (a.getDataAgendamento() == null || !a.getDataAgendamento().equals(hoje))) { continue; } %>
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
                  <% any = true; %>
                  <tr>
                    <td><%= a.getDataAgendamento() != null ? a.getDataAgendamento().format(dtf) : "" %></td>
                    <td><%= a.getHoraInicioAgendamento() != null ? a.getHoraInicioAgendamento() : "" %></td>
                    <td><%= servicosLabel %></td>
                    <td><%= clienteNomes.getOrDefault(a.getIdCliente(), "Cliente") %></td>
                    <td><%= barbeiroNomes.getOrDefault(a.getIdBarbeiro(), "Barbeiro") %></td>
                    <td><%= a.getStatusAgendamento() %></td>
                    <td>
                      <form method="post" action="<%= request.getContextPath() %>/AgendamentoLegacyController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id" value="<%= a.getIdAgendamento() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este agendamento?')" aria-label="Excluir">
                          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M3 6h18"/>
                            <path d="M8 6V4h8v2"/>
                            <path d="M6 6l1 14h10l1-14"/>
                            <path d="M10 11v6"/>
                            <path d="M14 11v6"/>
                          </svg>
                        </button>
                      </form>
                    </td>
                  </tr>
                <% } %>
                <% if (!any) { %>
                  <tr>
                    <td colspan="7">Sem horarios para hoje.</td>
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
