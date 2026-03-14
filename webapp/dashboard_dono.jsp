<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ClienteDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.VendaDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ItemVendaDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Venda"%>
<%@ page import="br.com.gestaobarbearia.model.ItemVenda"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  String role = (String) session.getAttribute("userRole");
  if ("usuario".equals(role) || "cliente".equals(role)) {
    response.sendRedirect(request.getContextPath() + "/dashboard_cliente.jsp");
    return;
  }
  if ("barbeiro".equals(role)) {
    response.sendRedirect(request.getContextPath() + "/dashboard_barbeiro.jsp");
    return;
  }

  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  List<Cliente> clientes = java.util.Collections.emptyList();
  List<Barbeiro> barbeiros = java.util.Collections.emptyList();
  Integer sessionId = (Integer) session.getAttribute("userId");
  Barbeiro donoPerfil = null;
  Map<Integer, String> clienteNomes = new HashMap<>();
  Map<Integer, String> barbeiroNomes = new HashMap<>();
  Map<Integer, java.util.List<AgendamentoServico>> agendamentoServicos = new HashMap<>();
  int agendaHoje = 0;
  int clientesAtivos = 0;
  float faturamentoTotal = 0f;
  float faturamentoProdutos = 0f;
  LocalDate inicioPeriodo = null;
  LocalDate fimPeriodo = null;
  LocalDate hoje = LocalDate.now();
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

  try {
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    VendaDAO vendaDAO = new VendaDAO(Conexao.getConnection());
    ItemVendaDAO itemVendaDAO = new ItemVendaDAO(Conexao.getConnection());
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    clientes = clienteDAO.listarClientes();
    barbeiros = barbeiroDAO.listarTodosBarbeiros();
    if (sessionId != null) {
      donoPerfil = barbeiroDAO.buscarBarbeiroPorId(sessionId);
    }
    for (Cliente c : clientes) {
      clienteNomes.put(c.getIdCliente(), c.getNomeCliente());
      if (c.isAtivoCliente()) {
        clientesAtivos++;
      }
    }
    for (Barbeiro b : barbeiros) {
      barbeiroNomes.put(b.getIdBarbeiro(), b.getNomeBarbeiro());
    }
    for (Agendamento a : agendamentos) {
      if (a.getDataAgendamento() != null && a.getDataAgendamento().equals(hoje)) {
        agendaHoje++;
      }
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
    String dataInicioStr = request.getParameter("dataInicio");
    String dataFimStr = request.getParameter("dataFim");
    if (dataInicioStr != null && !dataInicioStr.isEmpty()) {
      try { inicioPeriodo = java.time.LocalDate.parse(dataInicioStr, dtf); } catch (Exception ignored) {
        try { inicioPeriodo = java.time.LocalDate.parse(dataInicioStr); } catch (Exception ignored2) {}
      }
    }
    if (dataFimStr != null && !dataFimStr.isEmpty()) {
      try { fimPeriodo = java.time.LocalDate.parse(dataFimStr, dtf); } catch (Exception ignored) {
        try { fimPeriodo = java.time.LocalDate.parse(dataFimStr); } catch (Exception ignored2) {}
      }
    }
    if (inicioPeriodo == null) {
      inicioPeriodo = hoje.minusMonths(1);
    }
    if (fimPeriodo == null) {
      fimPeriodo = hoje;
    }
    for (Agendamento a : agendamentos) {
      if (a.getDataAgendamento() == null) {
        continue;
      }
      if (a.getDataAgendamento().isBefore(inicioPeriodo) || a.getDataAgendamento().isAfter(fimPeriodo)) {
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
        faturamentoTotal += item.getValor();
      }
    }

    java.util.List<Venda> vendas = vendaDAO.listarVendas();
    for (Venda v : vendas) {
      if (v.getCreatedAtVenda() == null) {
        continue;
      }
      LocalDate dataVenda = v.getCreatedAtVenda().toLocalDate();
      if (dataVenda.isBefore(inicioPeriodo) || dataVenda.isAfter(fimPeriodo)) {
        continue;
      }
      java.util.List<ItemVenda> itensVenda = itemVendaDAO.listarItensPorVenda(v.getIdVenda());
      for (ItemVenda iv : itensVenda) {
        if (iv.getProduto() != null) {
          faturamentoProdutos += iv.calcularSubtotal();
        }
      }
    }
    faturamentoTotal += faturamentoProdutos;
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Dashboard</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="dashboard" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Painel Geral</h1>
          <span class="tag">Resumo da operacao</span>
        </div>
      </header>

      <section class="grid cols-3">
        <article class="card stat" data-stagger>
          <h3>Agenda do dia</h3>
          <div class="value"><%= agendaHoje %></div>
          <p>Dados carregados do sistema.</p>
        </article>
        <article class="card stat" data-stagger>
          <h3>Faturamento</h3>
          <div class="value">R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", faturamentoTotal) %></div>
          <form class="form" method="get" style="margin-top: 12px;">
            <div class="split">
              <div class="field">
                <label>Data inicio</label>
                <input
                  type="date"
                  name="dataInicio"
                  lang="pt-BR"
                  value="<%= inicioPeriodo != null ? inicioPeriodo.toString() : "" %>"
                />
              </div>
              <div class="field">
                <label>Data fim</label>
                <input
                  type="date"
                  name="dataFim"
                  lang="pt-BR"
                  value="<%= fimPeriodo != null ? fimPeriodo.toString() : "" %>"
                />
              </div>
            </div>
            <button class="btn ghost" type="submit">Filtrar</button>
          </form>
        </article>
        <article class="card stat" data-stagger>
          <h3>Clientes ativos</h3>
          <div class="value"><%= clientesAtivos %></div>
          <p>Dados carregados do sistema.</p>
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
                <th>Barbeiro</th>
                <th>Data</th>
              </tr>
            </thead>
            <tbody data-dashboard-agenda>
              <% if (agendamentos == null || agendamentos.isEmpty()) { %>
                <tr>
                  <td colspan="5">Sem atendimentos carregados.</td>
                </tr>
              <% } else { %>
                <% int count = 0; %>
                <% for (Agendamento a : agendamentos) { %>
                  <% if (a.getStatusAgendamento() != null && !"Agendado".equalsIgnoreCase(a.getStatusAgendamento())) { continue; } %>
                  <% if (a.getDataAgendamento() == null || a.getDataAgendamento().isBefore(hoje)) { continue; } %>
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
                    <td><%= barbeiroNomes.getOrDefault(a.getIdBarbeiro(), "Barbeiro") %></td>
                    <td><%= a.getDataAgendamento() != null ? a.getDataAgendamento().format(dtf) : "" %></td>
                  </tr>
                  <% if (++count >= 10) { break; } %>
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
              <input type="text" name="nomeBarbeiro" placeholder="Seu nome" value="<%= donoPerfil != null ? donoPerfil.getNomeBarbeiro() : "" %>" required />
            </div>
            <div class="field">
              <label>Telefone</label>
              <input type="tel" name="telefoneBarbeiro" placeholder="(11) 99999-0000" value="<%= donoPerfil != null ? donoPerfil.getTelefoneBarbeiro() : "" %>" required />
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
</body>
</html>
