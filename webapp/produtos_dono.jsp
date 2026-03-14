<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.ProdutoDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Produto"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  List<Produto> produtos = java.util.Collections.emptyList();
  Produto produtoEdit = null;
  try {
    ProdutoDAO produtoDAO = new ProdutoDAO(Conexao.getConnection());
    produtos = produtoDAO.listarProdutos();
    String editId = request.getParameter("editId");
    if (editId != null && !editId.isEmpty()) {
      produtoEdit = produtoDAO.buscarProdutoPorId(Integer.parseInt(editId));
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Produtos</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="produtos" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Produtos</h1>
          <span class="tag">Catalogo e custos</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo produto</h3>
          <form class="form" data-produto-form method="post" action="<%= request.getContextPath() %>/ProdutoLegacyController">
            <div class="alert" data-produto-alert hidden></div>
            <input type="hidden" name="action" value="<%= produtoEdit != null ? "editar" : "adicionar" %>" />
            <input type="hidden" name="idProduto" value="<%= produtoEdit != null ? produtoEdit.getIdProduto() : "" %>" />
            <div class="field">
              <label>Nome</label>
              <input type="text" name="nomeProduto" placeholder="Nome do produto" required value="<%= produtoEdit != null ? produtoEdit.getNomeProduto() : "" %>" />
            </div>
            <div class="field">
              <label>Descricao</label>
              <textarea name="descricaoProduto" placeholder="Descricao do produto"><%= produtoEdit != null && produtoEdit.getDescricaoProduto() != null ? produtoEdit.getDescricaoProduto() : "" %></textarea>
            </div>
            <div class="split">
              <div class="field">
                <label>Tipo</label>
                <select name="tipoProduto">
                  <option value="Venda" <%= produtoEdit != null && "Venda".equalsIgnoreCase(produtoEdit.getTipoProduto()) ? "selected" : "" %>>Venda</option>
                  <option value="Uso Interno" <%= produtoEdit != null && "Uso Interno".equalsIgnoreCase(produtoEdit.getTipoProduto()) ? "selected" : "" %>>Uso Interno</option>
                  <option value="Ambos" <%= produtoEdit != null && "Ambos".equalsIgnoreCase(produtoEdit.getTipoProduto()) ? "selected" : "" %>>Ambos</option>
                </select>
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Preco custo</label>
                <input type="number" name="precoCustoProduto" step="0.01" min="0" required value="<%= produtoEdit != null ? produtoEdit.getPrecoCustoProduto() : "" %>" />
              </div>
              <div class="field">
                <label>Preco venda</label>
                <input type="number" name="precoVendaProduto" step="0.01" min="0" value="<%= produtoEdit != null ? produtoEdit.getPrecoVendaProduto() : "" %>" />
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Estoque minimo</label>
                <input type="number" name="estoqueMinimoProduto" min="0" value="<%= produtoEdit != null ? produtoEdit.getEstoqueMinimoProduto() : 0 %>" />
              </div>
              <div class="field">
                <label>Estoque atual</label>
                <input type="number" name="estoqueAtualProduto" min="0" value="<%= produtoEdit != null ? produtoEdit.getEstoqueAtualProduto() : 0 %>" />
              </div>
            </div>
            <div class="split">
              <button class="btn"><%= produtoEdit != null ? "Salvar alteracoes" : "Salvar produto" %></button>
              <% if (produtoEdit != null) { %>
                <a class="btn ghost" href="produtos_dono.jsp">Cancelar</a>
              <% } %>
            </div>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Lista de produtos</h3>
          <table class="table" data-produtos-table>
            <thead>
              <tr>
                <th>Produto</th>
                <th>Estoque</th>
                <th>Preco</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (produtos == null || produtos.isEmpty()) { %>
                <tr>
                  <td colspan="4">Sem produtos carregados.</td>
                </tr>
              <% } else { %>
                <% for (Produto produto : produtos) { %>
                  <tr>
                    <td><%= produto.getNomeProduto() %></td>
                    <td><%= produto.getEstoqueAtualProduto() %></td>
                    <td>R$ <%= String.format(java.util.Locale.US, "%.2f", produto.getPrecoVendaProduto()) %></td>
                    <td>
                      <a class="btn secondary icon-btn" href="produtos_dono.jsp?editId=<%= produto.getIdProduto() %>" aria-label="Editar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M12 20h9"/>
                          <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z"/>
                        </svg>
                      </a>
                      <form method="post" action="<%= request.getContextPath() %>/ProdutoLegacyController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id" value="<%= produto.getIdProduto() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este produto?')" aria-label="Excluir">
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
