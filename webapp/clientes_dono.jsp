<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.ClienteDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Cliente"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
  List<Cliente> clientes = java.util.Collections.emptyList();
  Cliente clienteView = null;
  try {
    ClienteDAO clienteDAO = new ClienteDAO(Conexao.getConnection());
    clientes = clienteDAO.listarClientes();
    String viewId = request.getParameter("viewId");
    if (viewId != null && !viewId.isEmpty()) {
      try {
        clienteView = clienteDAO.buscarClientePorId(Integer.parseInt(viewId));
      } catch (Exception ignored) {
      }
    }
  } catch (Exception ignored) {
  }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Clientes</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="clientes" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Cadastro de clientes</h1>
          <span class="tag">Perfil e historico</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo cliente</h3>
          <form class="form" data-cliente-form method="post" action="<%= request.getContextPath() %>/ClienteController">
            <div class="alert" data-cliente-alert hidden></div>
            <input type="hidden" name="action" value="adicionar" />
            <div class="split">
              <div class="field">
                <label>Nome completo</label>
                <input type="text" name="nomeCliente" placeholder="Digite o nome completo" required />
              </div>
              <div class="field">
                <label>Telefone</label>
                <input type="tel" name="telefoneCliente" placeholder="(11) 99999-0000" required />
              </div>
            </div>
            <div class="split">
              <div class="field">
                <label>Email</label>
                <input type="email" name="emailCliente" placeholder="Digite o email" required />
              </div>
              <div class="field">
                <label>Senha</label>
                <input type="password" name="senhaCliente" placeholder="Crie uma senha" required />
              </div>
            </div>
            <div class="field">
              <label>Status</label>
              <select name="ativoCliente">
                <option value="true" selected>Ativo</option>
                <option value="false">Inativo</option>
              </select>
            </div>
            <div class="split">
              <button class="btn">Salvar cliente</button>
            </div>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Clientes recentes</h3>
          <table class="table" data-clientes-table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>Telefone</th>
                <th>Status</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (clientes == null || clientes.isEmpty()) { %>
                <tr>
                  <td colspan="4">Sem clientes carregados.</td>
                </tr>
              <% } else { %>
                <% for (Cliente cliente : clientes) { %>
                  <tr>
                    <td><%= cliente.getNomeCliente() %></td>
                    <td><%= cliente.getTelefoneCliente() %></td>
                    <td><%= cliente.isAtivoCliente() ? "Ativo" : "Inativo" %></td>
                    <td>
                      <a class="btn secondary icon-btn" href="clientes_dono.jsp?viewId=<%= cliente.getIdCliente() %>" aria-label="Detalhes">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <circle cx="12" cy="12" r="3"/>
                          <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6z"/>
                        </svg>
                      </a>
                      <form method="post" action="<%= request.getContextPath() %>/ClienteController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="idCliente" value="<%= cliente.getIdCliente() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este cliente?')" aria-label="Excluir">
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

        <article class="card" data-stagger>
          <h3>Detalhes do cliente</h3>
          <% if (clienteView == null) { %>
            <p>Selecione um cliente na lista para ver os detalhes.</p>
          <% } else { %>
            <div class="form">
              <div class="field">
                <label>Nome</label>
                <input type="text" value="<%= clienteView.getNomeCliente() %>" readonly />
              </div>
              <div class="field">
                <label>Telefone</label>
                <input type="text" value="<%= clienteView.getTelefoneCliente() %>" readonly />
              </div>
              <div class="field">
                <label>Email</label>
                <input type="text" value="<%= clienteView.getEmailCliente() %>" readonly />
              </div>
              <div class="field">
                <label>Status</label>
                <input type="text" value="<%= clienteView.isAtivoCliente() ? "Ativo" : "Inativo" %>" readonly />
              </div>
            </div>
          <% } %>
        </article>
      </section>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
</body>
</html>
