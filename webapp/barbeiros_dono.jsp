<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.ArrayList"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  List<Barbeiro> barbeiros = java.util.Collections.emptyList();
  Barbeiro barbeiroEdit = null;
  float totalServicosMes = 0f;
  int atendimentosMes = 0;
  float comissaoValor = 0f;
  float ganhosTotal = 0f;
  float salarioBase = 0f;
  try {
    BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
    barbeiros = barbeiroDAO.listarTodosBarbeiros();
    String editId = request.getParameter("editId");
    if (editId != null && !editId.isEmpty()) {
      barbeiroEdit = barbeiroDAO.buscarBarbeiroPorId(Integer.parseInt(editId));
      if (barbeiroEdit != null) {
        salarioBase = barbeiroEdit.getSalarioBaseBarbeiro();
        AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
        AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
        List<Agendamento> agendamentos = agendamentoDAO.listarTodosAgendamentos();
        List<Integer> ids = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        LocalDate inicioMes = hoje.withDayOfMonth(1);
        for (Agendamento a : agendamentos) {
          if (a.getIdBarbeiro() != barbeiroEdit.getIdBarbeiro()) {
            continue;
          }
          if (a.getDataAgendamento() == null || a.getDataAgendamento().isBefore(inicioMes)) {
            continue;
          }
          String st = a.getStatusAgendamento();
          if (st == null || (!"Concluido".equalsIgnoreCase(st) && !"Concluído".equalsIgnoreCase(st))) {
            continue;
          }
          atendimentosMes++;
          ids.add(a.getIdAgendamento());
        }
        if (!ids.isEmpty()) {
          List<AgendamentoServico> itens = agendamentoServicoDAO.listarPorAgendamentos(ids);
          for (AgendamentoServico item : itens) {
            totalServicosMes += item.getValor();
          }
        }
        comissaoValor = totalServicosMes * (barbeiroEdit.getComissaoPercentualBarbeiro() / 100f);
        ganhosTotal = salarioBase + comissaoValor;
      }
    }
  } catch (Exception ignored) {
  }
  boolean isEdit = barbeiroEdit != null;
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Barbeiros</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="barbeiros" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Cadastro de barbeiros</h1>
          <span class="tag">Equipe e horarios</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo barbeiro</h3>
          <form class="form" data-barbeiro-form method="post" action="<%= request.getContextPath() %>/BarbeiroController">
            <div class="alert" data-barbeiro-alert hidden></div>
            <input type="hidden" name="action" value="<%= isEdit ? "editar" : "adicionar" %>" />
            <input type="hidden" name="idBarbeiro" value="<%= isEdit ? barbeiroEdit.getIdBarbeiro() : "" %>" />
            <div class="split">
              <div class="field">
                <label>Nome completo</label>
                <input type="text" name="nomeBarbeiro" placeholder="Digite o nome completo" required value="<%= isEdit ? barbeiroEdit.getNomeBarbeiro() : "" %>" <%= isEdit ? "readonly" : "" %> />
              </div>
              <div class="field">
                <label>Telefone</label>
                <input type="tel" name="telefoneBarbeiro" placeholder="(11) 90000-1234" required value="<%= isEdit ? barbeiroEdit.getTelefoneBarbeiro() : "" %>" <%= isEdit ? "readonly" : "" %> />
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Email</label>
                <input type="email" name="emailBarbeiro" placeholder="Digite o email" required value="<%= isEdit ? barbeiroEdit.getEmailBarbeiro() : "" %>" <%= isEdit ? "readonly" : "" %> />
              </div>
              <div class="field">
                <label>Data de admissao</label>
                <input
                  type="text"
                  name="dataAdmissaoBarbeiro"
                  data-date-field
                  placeholder="dd/mm/aaaa"
                  pattern="\d{2}/\d{2}/\d{4}"
                  inputmode="numeric"
                  maxlength="10"
                  required
                  value="<%= isEdit && barbeiroEdit.getDataAdmissaoBarbeiro() != null ? barbeiroEdit.getDataAdmissaoBarbeiro().format(dtf) : "" %>"
                  <%= isEdit ? "readonly" : "" %>
                />
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Comissao (%)</label>
                <input type="number" name="comissaoPercentualBarbeiro" step="0.01" min="0" value="<%= isEdit ? barbeiroEdit.getComissaoPercentualBarbeiro() : 0 %>" />
              </div>
              <div class="field">
                <label>Salario base</label>
                <input type="number" name="salarioBaseBarbeiro" step="0.01" min="0" value="<%= isEdit ? barbeiroEdit.getSalarioBaseBarbeiro() : 0 %>" />
              </div>
            </div>
            <div class="split">
              <% if (!isEdit) { %>
                <div class="field">
                  <label>Senha</label>
                  <input type="password" name="senhaBarbeiro" placeholder="Crie uma senha" required />
                </div>
                <div class="field">
                  <label>É dono?</label>
                  <select name="ehDonoBarbeiro">
                    <option value="false" selected>Nao</option>
                    <option value="true">Sim</option>
                  </select>
                </div>
              <% } %>
            </div>
            <div class="split">
              <button class="btn"><%= isEdit ? "Salvar alteracoes" : "Salvar barbeiro" %></button>
              <% if (isEdit) { %>
                <a class="btn ghost" href="barbeiros_dono.jsp">Cancelar</a>
              <% } %>
            </div>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Time atual</h3>
          <table class="table" data-barbeiro-table>
            <thead>
              <tr>
                <th><span class="th-full">Barbeiro</span><span class="th-short">Barb.</span></th>
                <th><span class="th-full">Escala</span><span class="th-short">Admis.</span></th>
                <th><span class="th-full">Comissao</span><span class="th-short">Com.</span></th>
                <th><span class="th-full">Salario base</span><span class="th-short">Sal.</span></th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (barbeiros == null || barbeiros.isEmpty()) { %>
                <tr>
                  <td colspan="4">Sem barbeiros carregados.</td>
                </tr>
              <% } else { %>
                <% for (Barbeiro barbeiro : barbeiros) { %>
                  <tr>
                    <td><%= barbeiro.getNomeBarbeiro() %></td>
                    <td><%= barbeiro.getDataAdmissaoBarbeiro() != null ? barbeiro.getDataAdmissaoBarbeiro().format(dtf) : "-" %></td>
                    <td><%= barbeiro.getComissaoPercentualBarbeiro() %>%</td>
                    <td>R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", barbeiro.getSalarioBaseBarbeiro()) %></td>
                    <td>
                      <a class="btn secondary icon-btn" href="barbeiros_dono.jsp?editId=<%= barbeiro.getIdBarbeiro() %>" aria-label="Editar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M12 20h9"/>
                          <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z"/>
                        </svg>
                      </a>
                      <form method="post" action="<%= request.getContextPath() %>/BarbeiroController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="idBarbeiro" value="<%= barbeiro.getIdBarbeiro() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este barbeiro?')" aria-label="Excluir">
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
              <% } %>
            </tbody>
          </table>
        </article>
      </section>

      <% if (isEdit) { %>
      <section class="grid cols-2" style="margin-top: 18px;">
        <article class="card" data-stagger>
          <h3>Ganhos do barbeiro (mes atual)</h3>
          <div class="form">
            <div class="field">
              <label>Atendimentos concluidos</label>
              <input type="text" value="<%= atendimentosMes %>" readonly />
            </div>
            <div class="field">
              <label>Total de servicos</label>
              <input type="text" value="R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", totalServicosMes) %>" readonly />
            </div>
            <div class="field">
              <label>Comissao do mes</label>
              <input type="text" value="R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", comissaoValor) %>" readonly />
            </div>
            <div class="field">
              <label>Salario base</label>
              <input type="text" value="R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", salarioBase) %>" readonly />
            </div>
            <div class="field">
              <label>Total estimado</label>
              <input type="text" value="R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", ganhosTotal) %>" readonly />
            </div>
          </div>
        </article>
      </section>
      <% } %>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
  <script src="assets/js/date-fields.js"></script>
</body>
</html>
