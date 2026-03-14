<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="br.com.gestaobarbearia.dao.VendaDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ItemVendaDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ProdutoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Venda"%>
<%@ page import="br.com.gestaobarbearia.model.ItemVenda"%>
<%@ page import="br.com.gestaobarbearia.model.Produto"%>
<%@ page import="br.com.gestaobarbearia.model.Servico"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  String idStr = request.getParameter("id");
  int idVenda = 0;
  String role = (String) session.getAttribute("userRole");
  try { idVenda = Integer.parseInt(idStr); } catch (Exception ignored) {}
  Venda venda = null;
  List<ItemVenda> itens = java.util.Collections.emptyList();
  List<Produto> produtos = java.util.Collections.emptyList();
  List<Servico> servicos = java.util.Collections.emptyList();
  Map<Integer, Produto> produtosMap = new HashMap<>();
  Map<Integer, Servico> servicosMap = new HashMap<>();
  float totalVenda = 0f;
  int agendamentoId = 0;
  try {
    VendaDAO vendaDAO = new VendaDAO(Conexao.getConnection());
    ItemVendaDAO itemVendaDAO = new ItemVendaDAO(Conexao.getConnection());
    ProdutoDAO produtoDAO = new ProdutoDAO(Conexao.getConnection());
    ServicoDAO servicoDAO = new ServicoDAO(Conexao.getConnection());
    venda = vendaDAO.buscarVendaPorId(idVenda);
    if (venda != null && venda.getObservacoesVenda() != null) {
      java.util.regex.Matcher m = java.util.regex.Pattern.compile("Agendamento:(\\d+)").matcher(venda.getObservacoesVenda());
      if (m.find()) {
        try { agendamentoId = Integer.parseInt(m.group(1)); } catch (Exception ignored) {}
      }
    }
    itens = itemVendaDAO.listarItensPorVenda(idVenda);
    produtos = produtoDAO.listarProdutos();
    servicos = servicoDAO.listarServicos();
    for (Produto p : produtos) {
      produtosMap.put(p.getIdProduto(), p);
    }
    for (Servico s : servicos) {
      servicosMap.put(s.getIdServico(), s);
    }
    for (ItemVenda item : itens) {
      totalVenda += item.calcularSubtotal();
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Detalhe da Venda</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="vendas" data-role="<%= session.getAttribute("userRole") %>">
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
        <div class="topbar-left">
          <a class="btn secondary icon-btn" href="vendas_dono.jsp" aria-label="Voltar">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M19 12H5"/>
              <path d="M12 19l-7-7 7-7"/>
            </svg>
          </a>
          <div>
            <h1>Detalhe da venda</h1>
            <span class="tag">Total: R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", totalVenda) %></span>
          </div>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Adicionar item</h3>
          <form class="form" method="post" action="<%= request.getContextPath() %>/ItemVendaController">
            <input type="hidden" name="action" value="adicionar" />
            <input type="hidden" name="id_venda" value="<%= idVenda %>" />
            <div class="field">
              <label>Tipo</label>
              <select name="tipoItem" id="tipoItem">
                <option value="produto">Produto</option>
                <option value="servico">Servico</option>
              </select>
            </div>
            <div class="field" id="fieldProduto">
              <label>Produto</label>
              <select name="id_produto" id="idProduto">
                <option value="">Selecione</option>
                <% for (Produto p : produtos) { %>
                  <option value="<%= p.getIdProduto() %>" data-preco="<%= p.getPrecoVendaProduto() %>"><%= p.getNomeProduto() %></option>
                <% } %>
              </select>
            </div>
            <div class="field" id="fieldServico" hidden>
              <label>Servico</label>
              <select name="id_servico" id="idServico">
                <option value="">Selecione</option>
                <% for (Servico s : servicos) { %>
                  <option value="<%= s.getIdServico() %>" data-preco="<%= s.getPrecoServico() %>"><%= s.getNomeServico() %></option>
                <% } %>
              </select>
            </div>
            <div class="split">
              <div class="field">
                <label>Quantidade</label>
                <input type="number" name="quantidade" id="quantidade" min="1" value="1" required />
              </div>
              <div class="field">
                <label>Valor unitario</label>
                <input type="number" step="0.01" min="0" name="valor_unitario" id="valorUnitario" required />
              </div>
            </div>
            <button class="btn">Adicionar</button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Itens da venda</h3>
          <table class="table">
            <thead>
              <tr>
                <th>Item</th>
                <th style="white-space: nowrap;">Qtd</th>
                <th>Valor</th>
                <th>Total</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (itens == null || itens.isEmpty()) { %>
                <tr>
                  <td colspan="5">Sem itens cadastrados.</td>
                </tr>
              <% } else { %>
                <% for (ItemVenda item : itens) { %>
                  <%
                    String nomeItem = "-";
                    Integer idProduto = item.getProduto() != null ? item.getProduto().getIdProduto() : null;
                    Integer idServico = item.getServico() != null ? item.getServico().getIdServico() : null;
                    if (idProduto != null) {
                      Produto p = produtosMap.get(idProduto);
                      if (p != null) nomeItem = p.getNomeProduto();
                    } else if (idServico != null) {
                      Servico s = servicosMap.get(idServico);
                      if (s != null) nomeItem = s.getNomeServico();
                    }
                    if (agendamentoId > 0 && idServico != null) {
                      nomeItem = "Agendamento #" + agendamentoId + " (servico)";
                    }
                  %>
                  <tr>
                    <td><%= nomeItem %></td>
                    <td><%= item.getQuantidadeItemVenda() %></td>
                    <td>R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", item.getValorUnitarioItemVenda()) %></td>
                    <td>R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", item.calcularSubtotal()) %></td>
                    <td>
                      <form method="post" action="<%= request.getContextPath() %>/ItemVendaController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id_venda" value="<%= idVenda %>" />
                        <% if (idProduto != null) { %>
                          <input type="hidden" name="id_produto" value="<%= idProduto %>" />
                        <% } %>
                        <% if (idServico != null) { %>
                          <input type="hidden" name="id_servico" value="<%= idServico %>" />
                        <% } %>
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Remover item?')" aria-label="Excluir">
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
  <script>
    const tipo = document.getElementById("tipoItem");
    const fieldProduto = document.getElementById("fieldProduto");
    const fieldServico = document.getElementById("fieldServico");
    const selectProduto = document.getElementById("idProduto");
    const selectServico = document.getElementById("idServico");
    const valorUnitario = document.getElementById("valorUnitario");
    const quantidade = document.getElementById("quantidade");

    const setValor = (select) => {
      if (!select) return;
      const opt = select.options[select.selectedIndex];
      const preco = opt ? opt.getAttribute("data-preco") : "";
      if (preco !== null && preco !== "") {
        valorUnitario.value = preco;
      }
    };

    const onTipoChange = () => {
      const isProduto = tipo.value === "produto";
      fieldProduto.hidden = !isProduto;
      fieldServico.hidden = isProduto;
      if (isProduto) {
        selectServico.value = "";
        setValor(selectProduto);
      } else {
        selectProduto.value = "";
        setValor(selectServico);
      }
      if (tipo.value === "servico") {
        quantidade.value = 1;
      }
    };

    if (tipo) {
      tipo.addEventListener("change", onTipoChange);
      onTipoChange();
    }
    if (selectProduto) selectProduto.addEventListener("change", () => setValor(selectProduto));
    if (selectServico) selectServico.addEventListener("change", () => setValor(selectServico));
  </script>
</body>
</html>
