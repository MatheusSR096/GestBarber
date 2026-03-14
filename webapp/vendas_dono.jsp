<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.VendaDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.AgendamentoServicoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ProdutoDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.ClienteDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Venda"%>
<%@ page import="br.com.gestaobarbearia.model.Agendamento"%>
<%@ page import="br.com.gestaobarbearia.model.AgendamentoServico"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.Produto"%>
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  String role = (String) session.getAttribute("userRole");
  Integer sessionId = (Integer) session.getAttribute("userId");
  List<Venda> vendas = java.util.Collections.emptyList();
  List<Agendamento> agendamentos = java.util.Collections.emptyList();
  java.util.Map<Integer, Float> totalAgendamento = new java.util.HashMap<>();
  java.util.Set<Integer> agendamentosVendidos = new java.util.HashSet<>();
  java.util.Map<Integer, String> clienteNomes = new java.util.HashMap<>();
  java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
  try {
    VendaDAO vendaDAO = new VendaDAO(Conexao.getConnection());
    AgendamentoDAO agendamentoDAO = new AgendamentoDAO(Conexao.getConnection());
    AgendamentoServicoDAO agendamentoServicoDAO = new AgendamentoServicoDAO(Conexao.getConnection());
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    vendas = vendaDAO.listarVendas();
    agendamentos = agendamentoDAO.listarTodosAgendamentos();
    java.util.List<Cliente> clientes = clienteDAO.listarClientes();
    for (Cliente c : clientes) {
      clienteNomes.put(c.getIdCliente(), c.getNomeCliente());
    }
    java.util.List<Integer> ids = new java.util.ArrayList<>();
    for (Agendamento a : agendamentos) {
      ids.add(a.getIdAgendamento());
    }
    java.util.List<AgendamentoServico> itens = agendamentoServicoDAO.listarPorAgendamentos(ids);
    for (AgendamentoServico item : itens) {
      int idAg = item.getAgendamento().getIdAgendamento();
      totalAgendamento.put(idAg, totalAgendamento.getOrDefault(idAg, 0f) + item.getValor());
    }
    for (Venda v : vendas) {
      String obs = v.getObservacoesVenda();
      if (obs != null) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("Agendamento:(\\d+)").matcher(obs);
        while (m.find()) {
          try { agendamentosVendidos.add(Integer.parseInt(m.group(1))); } catch (Exception ignored) {}
        }
      }
    }
    if ("barbeiro".equals(role) && sessionId != null) {
      java.util.List<Agendamento> filtro = new java.util.ArrayList<>();
      for (Agendamento a : agendamentos) {
        if (a.getIdBarbeiro() == sessionId) {
          filtro.add(a);
        }
      }
      agendamentos = filtro;
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Vendas</title>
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
        <div>
          <h1>Vendas</h1>
          <span class="tag">Registro de vendas</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Nova venda</h3>
          <form class="form" method="post" action="<%= request.getContextPath() %>/VendaController">
            <input type="hidden" name="action" value="criarComItens" />
            <div class="field">
              <label>Forma de pagamento</label>
              <select name="formaPagamento">
                <option value="Dinheiro">Dinheiro</option>
                <option value="Debito">Debito</option>
                <option value="Credito">Credito</option>
                <option value="PIX">PIX</option>
                <option value="Transferencia">Transferencia</option>
              </select>
            </div>
            <div class="field">
              <label>Categoria</label>
              <select name="categoria">
                <option value="Servico">Servico</option>
                <option value="Produto">Produto</option>
                <option value="Misto">Misto</option>
              </select>
            </div>
            <div class="field">
              <label>Observacoes</label>
              <textarea name="observacoes" placeholder="Opcional"></textarea>
            </div>
            <div class="field">
              <label>Agendamento (opcional)</label>
              <select name="id_agendamento" id="idAgendamento">
                <option value="">Selecione</option>
                <% for (Agendamento a : agendamentos) { %>
                  <% if (a.getStatusAgendamento() == null) { continue; } %>
                  <% if (!"Agendado".equalsIgnoreCase(a.getStatusAgendamento()) && !"Concluido".equalsIgnoreCase(a.getStatusAgendamento()) && !"Concluído".equalsIgnoreCase(a.getStatusAgendamento())) { continue; } %>
                  <% if (agendamentosVendidos.contains(a.getIdAgendamento())) { continue; } %>
                  <% float total = totalAgendamento.getOrDefault(a.getIdAgendamento(), 0f); %>
                  <% if (total <= 0f) { continue; } %>
                  <option value="<%= a.getIdAgendamento() %>">
                    <%= clienteNomes.getOrDefault(a.getIdCliente(), "Cliente") %>
                    - <%= a.getDataAgendamento() != null ? a.getDataAgendamento().format(dtf) : "" %>
                    <%= a.getHoraInicioAgendamento() != null ? " " + a.getHoraInicioAgendamento() : "" %>
                    (R$ <%= String.format(new java.util.Locale("pt", "BR"), "%.2f", total) %>)
                  </option>
                <% } %>
              </select>
              <small>Selecionar agendamento adiciona o total do servico.</small>
            </div>
            <div class="field">
              <label>Produto (opcional)</label>
              <select name="id_produto" id="idProduto">
                <option value="">Selecione</option>
                <%
                  br.com.gestaobarbearia.dao.ProdutoDAO produtoDAO = null;
                  java.util.List<Produto> produtos = java.util.Collections.emptyList();
                  try {
                    produtoDAO = new br.com.gestaobarbearia.dao.ProdutoDAO(Conexao.getConnection());
                    produtos = produtoDAO.listarProdutos();
                  } catch (Exception ignored) {}
                  for (Produto p : produtos) {
                %>
                  <option value="<%= p.getIdProduto() %>" data-preco="<%= p.getPrecoVendaProduto() %>"><%= p.getNomeProduto() %></option>
                <% } %>
              </select>
            </div>
            <div class="split">
              <div class="field">
                <label>Quantidade</label>
                <input type="number" name="quantidade" id="quantidade" min="1" step="1" value="1" inputmode="numeric" />
              </div>
              <div class="field">
                <label>Valor unitario</label>
                <input type="number" step="0.01" min="0" name="valor_unitario" id="valorUnitario" />
              </div>
            </div>
            <button class="btn">Criar venda</button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Lista de vendas</h3>
          <table class="table">
            <thead>
              <tr>
                <th>Forma</th>
                <th>Categoria</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (vendas == null || vendas.isEmpty()) { %>
                <tr>
                  <td colspan="3">Sem vendas cadastradas.</td>
                </tr>
              <% } else { %>
                <% for (Venda v : vendas) { %>
                  <tr>
                    <td><%= v.getFormaPagamentoVenda() != null ? v.getFormaPagamentoVenda() : "-" %></td>
                    <td><%= v.getCategoriaVenda() != null ? v.getCategoriaVenda() : "-" %></td>
                    <td>
                      <a class="btn secondary icon-btn" href="venda_detalhe.jsp?id=<%= v.getIdVenda() %>" aria-label="Detalhes">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <circle cx="12" cy="12" r="3"/>
                          <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6z"/>
                        </svg>
                      </a>
                      <form method="post" action="<%= request.getContextPath() %>/VendaController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id" value="<%= v.getIdVenda() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir esta venda?')" aria-label="Excluir">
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
    const selectProduto = document.getElementById("idProduto");
    const valorUnitario = document.getElementById("valorUnitario");
    if (selectProduto && valorUnitario) {
      selectProduto.addEventListener("change", () => {
        const opt = selectProduto.options[selectProduto.selectedIndex];
        const preco = opt ? opt.getAttribute("data-preco") : "";
        if (preco) {
          valorUnitario.value = preco;
        }
      });
    }
  </script>
</body>
</html>
