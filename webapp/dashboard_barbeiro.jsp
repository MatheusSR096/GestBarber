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
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  Integer sessionId = (Integer) session.getAttribute("userId");
  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  List<Cliente> clientes = java.util.Collections.emptyList();
  Map<Integer, String> clienteNomes = new HashMap<>();
  Map<Integer, java.util.List<AgendamentoServico>> agendamentoServicos = new HashMap<>();
  Barbeiro barbeiroPerfil = null;
  int atendimentosHoje = 0;
  float totalServicosMes = 0f;
  float comissaoPercentual = 0f;
  float comissaoValor = 0f;
  float salarioBase = 0f;
  LocalDate hoje = LocalDate.now();
  LocalDate inicioMes = hoje.withDayOfMonth(1);
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  try {
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    clientes = clienteDAO.listarClientes();
    for (Cliente c : clientes) {
      clienteNomes.put(c.getIdCliente(), c.getNomeCliente());
    }
    if (sessionId != null) {
      Barbeiro barbeiro = barbeiroDAO.buscarBarbeiroPorId(sessionId);
      if (barbeiro != null) {
        barbeiroPerfil = barbeiro;
        comissaoPercentual = barbeiro.getComissaoPercentualBarbeiro();
        salarioBase = barbeiro.getSalarioBaseBarbeiro();
      }
      java.util.List<Agendamento> filtro = new java.util.ArrayList<>();
      for (Agendamento a : agendamentos) {
        if (a.getIdBarbeiro() == sessionId) {
          filtro.add(a);
          if (a.getDataAgendamento() != null && a.getDataAgendamento().equals(hoje)) {
            atendimentosHoje++;
          }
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
    for (Agendamento a : agendamentos) {
      if (a.getDataAgendamento() == null || a.getDataAgendamento().isBefore(inicioMes)) {
        continue;
      }
      String st = a.getStatusAgendamento();
      if (st == null || (!"Concluido".equalsIgnoreCase(st) && !"Concluído".equalsIgnoreCase(st))) {
        continue;
      }
      java.util.List<AgendamentoServico> lista = agendamentoServicos.get(a.getIdAgendamento());
      if (lista == null) {
        continue;
      }
      for (AgendamentoServico item : lista) {
        totalServicosMes += item.getValor();
      }
    }
    comissaoValor = totalServicosMes * (comissaoPercentual / 100f);
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Painel do Barbeiro</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="dashboard-barbeiro" data-role="<%= session.getAttribute("userRole") %>">
  <div class="app">
    <aside class="sidebar">
      <div class="logo">GestBarber</div>
      <nav class="nav">
        <a href="dashboard_barbeiro.jsp" data-page="dashboard-barbeiro">Meu painel</a>
        <a href="vendas_dono.jsp" data-page="vendas">Vendas</a>
        <a href="estoque_dono.jsp" data-page="estoque">Estoque</a>
        <a href="LogoutController">Sair</a>
      </nav>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <h1>Meu painel</h1>
          <span class="tag">Rotina do barbeiro</span>
        </div>
      </header>

      <section class="grid cols-3">
        <article class="card stat" data-stagger>
          <h3>Atendimentos hoje</h3>
          <div class="value"><%= atendimentosHoje %></div>
          <p>Baseado na sua agenda.</p>
        </article>
        <article class="card stat" data-stagger>
          <h3>Salario + comissao</h3>
          <div class="value">R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", (salarioBase + comissaoValor)) %></div>
        </article>
        <article class="card stat" data-stagger>
          <h3>Retornos previstos</h3>
          <div class="value">--</div>
          <p>Clientes que ja voltam este mes.</p>
        </article>
      </section>

      <section class="grid cols-2" style="margin-top: 18px;">
        <article class="card" data-stagger>
          <h3>Proximos atendimentos</h3>
          <table class="table">
            <thead>
              <tr>
                <th>Horario</th>
                <th>Cliente</th>
                <th>Servico</th>
                <th>Data</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody data-dashboard-barbeiro-agenda>
              <% if (agendamentos == null || agendamentos.isEmpty()) { %>
                <tr>
                  <td colspan="5">Sem atendimentos carregados.</td>
                </tr>
              <% } else { %>
                <% for (Agendamento a : agendamentos) { %>
                  <% if (a.getStatusAgendamento() != null && !"Agendado".equalsIgnoreCase(a.getStatusAgendamento())) { continue; } %>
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
                    <td><%= a.getHoraInicioAgendamento() != null ? a.getHoraInicioAgendamento() : "" %></td>
                    <td><%= clienteNomes.getOrDefault(a.getIdCliente(), "Cliente") %></td>
                    <td><%= servicosLabel %></td>
                    <td><%= a.getDataAgendamento() != null ? a.getDataAgendamento().format(dtf) : "" %></td>
                    <td>
                      <%
                        String statusLabel = a.getStatusAgendamento();
                        if ("Concluído".equalsIgnoreCase(statusLabel) || "ConcluÃ­do".equalsIgnoreCase(statusLabel)) {
                          statusLabel = "Concluido";
                        }
                      %>
                      <form method="post" action="<%= request.getContextPath() %>/AgendamentoLegacyController" data-status-form>
                        <input type="hidden" name="action" value="atualizarStatus" />
                        <input type="hidden" name="id" value="<%= a.getIdAgendamento() %>" />
                        <input type="hidden" name="redirect" value="dashboard_barbeiro.jsp" />
                        <span data-status-label style="cursor:pointer;"><%= statusLabel != null ? statusLabel : "" %></span>
                        <select name="status" data-status-select hidden>
                          <option value="Agendado" <%= "Agendado".equalsIgnoreCase(a.getStatusAgendamento()) ? "selected" : "" %>>Agendado</option>
                          <option value="Concluido" <%= "Concluído".equalsIgnoreCase(a.getStatusAgendamento()) || "Concluido".equalsIgnoreCase(a.getStatusAgendamento()) ? "selected" : "" %>>Concluido</option>
                          <option value="Cancelado" <%= "Cancelado".equalsIgnoreCase(a.getStatusAgendamento()) ? "selected" : "" %>>Cancelado</option>
                          <option value="Falta" <%= "Falta".equalsIgnoreCase(a.getStatusAgendamento()) ? "selected" : "" %>>Falta</option>
                        </select>
                      </form>
                    </td>
                  </tr>
                <% } %>
              <% } %>
            </tbody>
          </table>
        </article>
      </section>

      <section class="grid cols-2" style="margin-top: 24px;">
        <article class="card" data-stagger>
          <h3>Meu perfil</h3>
          <form class="form" method="post" action="<%= request.getContextPath() %>/BarbeiroController">
            <input type="hidden" name="action" value="editarPerfil" />
            <input type="hidden" name="idBarbeiro" value="<%= sessionId != null ? sessionId : "" %>" />
            <div class="field">
              <label>Nome</label>
              <input type="text" name="nomeBarbeiro" placeholder="Seu nome" value="<%= barbeiroPerfil != null ? barbeiroPerfil.getNomeBarbeiro() : "" %>" required />
            </div>
            <div class="field">
              <label>Telefone</label>
              <input type="tel" name="telefoneBarbeiro" placeholder="(11) 99999-0000" value="<%= barbeiroPerfil != null ? barbeiroPerfil.getTelefoneBarbeiro() : "" %>" required />
            </div>
            <div class="field">
              <label>Senha</label>
              <input type="password" name="senhaBarbeiro" placeholder="Nova senha (opcional)" />
            </div>
            <button class="btn">Salvar perfil</button>
          </form>
        </article>
      </section>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
  <script>
    document.querySelectorAll("[data-status-form]").forEach((form) => {
      const label = form.querySelector("[data-status-label]");
      const select = form.querySelector("[data-status-select]");
      if (!label || !select) return;
      label.addEventListener("click", () => {
        label.hidden = true;
        select.hidden = false;
        select.focus();
      });
      select.addEventListener("change", () => form.submit());
      select.addEventListener("blur", () => {
        select.hidden = true;
        label.hidden = false;
      });
    });
  </script>
</body>
</html>
