<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.ServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Servico"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  List<Servico> servicos = java.util.Collections.emptyList();
  Servico servicoEdit = null;
  try {
    ServicoDAO servicoDAO = new ServicoDAO(Conexao.getConnection());
    servicos = servicoDAO.listarServicos();
    String editId = request.getParameter("editId");
    if (editId != null && !editId.isEmpty()) {
      servicoEdit = servicoDAO.buscarServicoPorId(Integer.parseInt(editId));
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Servicos</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="servicos" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Servicos oferecidos</h1>
          <span class="tag">Produtos e tempos</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo servico</h3>
          <form class="form" data-servico-form method="post" action="<%= request.getContextPath() %>/ServicoController">
            <div class="alert" data-servico-alert hidden></div>
            <input type="hidden" name="action" value="<%= servicoEdit != null ? "editar" : "adicionar" %>" />
            <input type="hidden" name="idServico" value="<%= servicoEdit != null ? servicoEdit.getIdServico() : "" %>" />
            <div class="field">
              <label>Nome do servico</label>
              <input type="text" name="nomeServico" placeholder="Digite o nome do servico" required value="<%= servicoEdit != null ? servicoEdit.getNomeServico() : "" %>" />
            </div>
            <div class="split">
              <div class="field">
                <label>Tempo estimado</label>
                <input type="number" name="duracaoMinutosServico" min="1" placeholder="Em minutos" required value="<%= servicoEdit != null ? servicoEdit.getDuracaoMinutosServico() : "" %>" />
              </div>
              <div class="field">
                <label>Valor</label>
                <input type="number" name="precoServico" step="0.01" min="0" placeholder="0.00" required value="<%= servicoEdit != null ? servicoEdit.getPrecoServico() : "" %>" />
              </div>
            </div>
            <div class="field">
              <label>Descricao</label>
              <textarea name="descricaoServico" placeholder="Descricao do servico"><%= servicoEdit != null && servicoEdit.getDescricaoServico() != null ? servicoEdit.getDescricaoServico() : "" %></textarea>
            </div>
            <div class="split">
              <button class="btn"><%= servicoEdit != null ? "Salvar alteracoes" : "Salvar servico" %></button>
              <% if (servicoEdit != null) { %>
                <a class="btn ghost" href="servicos_dono.jsp">Cancelar</a>
              <% } %>
            </div>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Lista de servicos</h3>
          <table class="table" data-servicos-table>
            <thead>
              <tr>
                <th>Servico</th>
                <th>Tempo</th>
                <th>Valor</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (servicos == null || servicos.isEmpty()) { %>
                <tr>
                  <td colspan="4">Sem servicos carregados.</td>
                </tr>
              <% } else { %>
                <% for (Servico servico : servicos) { %>
                  <tr>
                    <td><%= servico.getNomeServico() %></td>
                    <td><%= servico.getDuracaoMinutosServico() %> min</td>
                    <td>R$ <%= String.format(java.util.Locale.US, "%.2f", servico.getPrecoServico()) %></td>
                    <td>
                      <a class="btn secondary icon-btn" href="servicos_dono.jsp?editId=<%= servico.getIdServico() %>" aria-label="Editar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M12 20h9"/>
                          <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z"/>
                        </svg>
                      </a>
                      <form method="post" action="<%= request.getContextPath() %>/ServicoController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="idServico" value="<%= servico.getIdServico() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este servico?')" aria-label="Excluir">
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
    </main>
  </div>

  <script src="assets/js/app.js"></script>
</body>
</html>
