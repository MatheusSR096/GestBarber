<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.MovimentacaoEstoqueDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ProdutoDAO"%>
<%@ page import="br.com.gestaobarbearia.model.MovimentacaoEstoque"%>
<%@ page import="br.com.gestaobarbearia.model.Produto"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  String role = (String) session.getAttribute("userRole");
  List<MovimentacaoEstoque> movimentacoes = java.util.Collections.emptyList();
  List<Produto> produtos = java.util.Collections.emptyList();
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  try {
    MovimentacaoEstoqueDAO movDAO = new MovimentacaoEstoqueDAO(Conexao.getConnection());
    ProdutoDAO produtoDAO = new ProdutoDAO(Conexao.getConnection());
    movimentacoes = movDAO.listarMovimentacoes();
    produtos = produtoDAO.listarProdutos();
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Estoque</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="estoque" data-role="<%= session.getAttribute("userRole") %>">
  <div class="app">
    <aside class="sidebar">
      <div class="logo">GestBarber</div>
      <nav class="nav">
        <% if ("barbeiro".equals(role)) { %>
          <a href="dashboard_barbeiro.jsp" data-page="dashboard-barbeiro">Meu painel</a>
          <a href="vendas_dono.jsp" data-page="vendas">Vendas</a>
          <a href="estoque_dono.jsp" data-page="estoque">Estoque</a>
        <% } else { %>
          <a href="dashboard_dono.jsp" data-page="dashboard">Dashboard</a>
          <a href="agendamento_dono.jsp" data-page="agendamento">Agendamentos</a>
          <a href="clientes_dono.jsp" data-page="clientes">Clientes</a>
          <a href="barbeiros_dono.jsp" data-page="barbeiros">Barbeiros</a>
          <a href="servicos_dono.jsp" data-page="servicos">Servicos</a>
          <a href="produtos_dono.jsp" data-page="produtos">Produtos</a>
          <a href="vendas_dono.jsp" data-page="vendas">Vendas</a>
          <a href="estoque_dono.jsp" data-page="estoque">Estoque</a>
          <a href="horarios_dono.jsp" data-page="horarios">Horarios</a>
        <% } %>
        <a href="LogoutController">Sair</a>
      </nav>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <h1>Movimentacoes de estoque</h1>
          <span class="tag">Controle diario</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Nova movimentacao</h3>
          <form class="form" data-estoque-form method="post" action="<%= request.getContextPath() %>/MovimentacaoEstoqueLegacyController">
            <div class="alert" data-estoque-alert hidden></div>
            <input type="hidden" name="action" value="adicionar" />
            <div class="field">
              <label>Produto</label>
              <select name="id_produto" required>
                <option value="">Selecione</option>
                <% for (Produto produto : produtos) { %>
                  <option value="<%= produto.getIdProduto() %>"><%= produto.getNomeProduto() %></option>
                <% } %>
              </select>
            </div>
            <div class="split">
              <div class="field">
                <label>Tipo</label>
                <select name="tipo">
                  <option value="Entrada">Entrada</option>
                  <option value="Saida">Saida</option>
                  <option value="Ajuste">Ajuste</option>
                  <option value="Perda">Perda</option>
                </select>
              </div>
              <div class="field">
                <label>Quantidade</label>
                <input type="number" name="quantidade" min="1" required />
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Motivo</label>
                <input type="text" name="motivo" placeholder="Opcional" />
              </div>
            </div>
            <button class="btn">Salvar movimentacao</button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Historico</h3>
          <table class="table" data-estoque-table>
            <thead>
              <tr>
                <th>Data</th>
                <th>Produto</th>
                <th>Tipo</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (movimentacoes == null || movimentacoes.isEmpty()) { %>
                <tr>
                  <td colspan="4">Sem movimentacoes carregadas.</td>
                </tr>
              <% } else { %>
                <% for (MovimentacaoEstoque mov : movimentacoes) { %>
                  <tr>
                    <td><%= mov.getDataMovimentacaoEstoque() != null ? mov.getDataMovimentacaoEstoque().toLocalDate().format(dtf) : "" %></td>
                    <td><%= mov.getProduto() != null ? mov.getProduto().getNomeProduto() : "" %></td>
                    <td><%= mov.getTipoMovimentacaoEstoque() %></td>
                    <td>
                      <form method="post" action="<%= request.getContextPath() %>/MovimentacaoEstoqueLegacyController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id" value="<%= mov.getIdMovimentacaoEstoque() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir esta movimentacao?')" aria-label="Excluir">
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
