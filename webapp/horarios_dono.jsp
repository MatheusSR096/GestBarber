<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List"%>
<%@ page import="br.com.gestaobarbearia.dao.HorarioDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BarbeiroDAO"%>
<%@ page import="br.com.gestaobarbearia.dao.BloqueioHorarioDAO"%>
<%@ page import="br.com.gestaobarbearia.model.Horario"%>
<%@ page import="br.com.gestaobarbearia.model.Barbeiro"%>
<%@ page import="br.com.gestaobarbearia.model.BloqueioHorario"%>
<%@ page import="br.com.gestaobarbearia.utils.Conexao"%>
<%
      String role = (String) session.getAttribute("userRole");
      List<Horario> horarios = java.util.Collections.emptyList();
      List<Barbeiro> barbeiros = java.util.Collections.emptyList();
      List<BloqueioHorario> bloqueios = java.util.Collections.emptyList();
      java.util.Map<Integer, String> barbeiroNomes = new java.util.HashMap<>();
      java.util.Map<Integer, java.util.Map<String, java.util.List<String>>> grade = new java.util.HashMap<>();
      java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
      try {
        HorarioDAO horarioDAO = new HorarioDAO(Conexao.getConnection());
        BarbeiroDAO barbeiroDAO = new BarbeiroDAO(Conexao.getConnection());
        BloqueioHorarioDAO bloqueioDAO = new BloqueioHorarioDAO(Conexao.getConnection());
        horarios = horarioDAO.listarHorarios();
        barbeiros = barbeiroDAO.listarTodosBarbeiros();
        bloqueios = bloqueioDAO.listarBloqueios();
        for (Barbeiro b : barbeiros) {
          barbeiroNomes.put(b.getIdBarbeiro(), b.getNomeBarbeiro());
          grade.put(b.getIdBarbeiro(), new java.util.HashMap<>());
        }
        for (Horario h : horarios) {
          int bid = h.getBarbeiro() != null ? h.getBarbeiro().getIdBarbeiro() : 0;
          if (!grade.containsKey(bid)) {
            grade.put(bid, new java.util.HashMap<>());
          }
          String dia = h.getDiaSemanaHorario();
          grade.get(bid).computeIfAbsent(dia, k -> new java.util.ArrayList<>());
          grade.get(bid).get(dia).add(h.getHoraInicioHorario() + " - " + h.getHoraFimHorario());
        }
      } catch (Exception ignored) {
      }
%>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Horarios</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body data-page="horarios" data-role="<%= session.getAttribute("userRole") %>">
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
          <h1>Horarios de funcionamento</h1>
          <span class="tag">Gerencie a grade da equipe</span>
        </div>
      </header>

      <section class="grid cols-2">
        <article class="card" data-stagger>
          <h3>Novo horario</h3>
          <form class="form" data-horario-form method="post" action="<%= request.getContextPath() %>/HorarioLegacyController">
            <div class="alert" data-horario-alert hidden></div>
            <input type="hidden" name="action" value="adicionar" />
            <div class="field">
              <label>Barbeiro</label>
              <select name="id_barbeiro" required>
                <option value="">Selecione</option>
                <% for (Barbeiro barbeiro : barbeiros) { %>
                  <option value="<%= barbeiro.getIdBarbeiro() %>"><%= barbeiro.getNomeBarbeiro() %></option>
                <% } %>
              </select>
            </div>
            <div class="split">
              <div class="field">
                <label>Dia da semana</label>
                <select name="dia_semana" required>
                  <option value="Segunda">Segunda</option>
                  <option value="Terca">Terca</option>
                  <option value="Quarta">Quarta</option>
                  <option value="Quinta">Quinta</option>
                  <option value="Sexta">Sexta</option>
                  <option value="Sabado">Sabado</option>
                  <option value="Domingo">Domingo</option>
                </select>
              </div>
              <div class="field">
                <label>Ativo</label>
                <select name="ativo">
                  <option value="true" selected>Sim</option>
                  <option value="false">Nao</option>
                </select>
              </div>
            </div>
            <div class="field">
              <label>Aplicar para varios dias (opcional)</label>
              <div class="split" style="gap: 8px; align-items: center;">
                <button type="button" class="btn ghost" onclick="document.querySelectorAll('[name=&quot;diasSemana&quot;]').forEach(el=>{el.checked = ['Segunda','Terca','Quarta','Quinta','Sexta','Sabado'].includes(el.value);})">
                  Segunda a Sabado
                </button>
                <button type="button" class="btn ghost" onclick="document.querySelectorAll('[name=&quot;diasSemana&quot;]').forEach(el=>{el.checked = ['Segunda','Terca','Quarta','Quinta','Sexta'].includes(el.value);})">
                  Segunda a Sexta
                </button>
              </div>
              <div class="grid" style="margin-top: 10px;">
                <label><input type="checkbox" name="diasSemana" value="Segunda" /> Segunda</label>
                <label><input type="checkbox" name="diasSemana" value="Terca" /> Terca</label>
                <label><input type="checkbox" name="diasSemana" value="Quarta" /> Quarta</label>
                <label><input type="checkbox" name="diasSemana" value="Quinta" /> Quinta</label>
                <label><input type="checkbox" name="diasSemana" value="Sexta" /> Sexta</label>
                <label><input type="checkbox" name="diasSemana" value="Sabado" /> Sabado</label>
                <label><input type="checkbox" name="diasSemana" value="Domingo" /> Domingo</label>
              </div>
              <small>Se marcar dias acima, o "Dia da semana" sera ignorado.</small>
            </div>
            <div class="split">
              <div class="field">
                <label>Hora inicio</label>
                <input type="time" name="hora_inicio" required />
              </div>
              <div class="field">
                <label>Hora fim</label>
                <input type="time" name="hora_fim" required />
              </div>
            </div>
            <button class="btn">Salvar horario</button>
          </form>
        </article>

        <article class="card" data-stagger>
          <h3>Grade cadastrada</h3>
          <table class="table" data-horario-table>
            <thead>
              <tr>
                <th>Barbeiro</th>
                <th>Dia</th>
                <th>Inicio</th>
                <th>Fim</th>
                <th>Acoes</th>
              </tr>
            </thead>
            <tbody>
              <% if (horarios == null || horarios.isEmpty()) { %>
                <tr>
                  <td colspan="5">Sem horarios cadastrados.</td>
                </tr>
              <% } else { %>
                <% for (Horario horario : horarios) { %>
                  <tr>
                    <td><%= horario.getBarbeiro() != null ? barbeiroNomes.getOrDefault(horario.getBarbeiro().getIdBarbeiro(), "Barbeiro") : "-" %></td>
                    <td><%= horario.getDiaSemanaHorario() %></td>
                    <td><%= horario.getHoraInicioHorario() %></td>
                    <td><%= horario.getHoraFimHorario() %></td>
                    <td>
                      <form method="post" action="<%= request.getContextPath() %>/HorarioLegacyController" style="display:inline;">
                        <input type="hidden" name="action" value="deletar" />
                        <input type="hidden" name="id" value="<%= horario.getIdHorario() %>" />
                        <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este horario?')" aria-label="Excluir">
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
          <h3>Grade semanal por barbeiro</h3>
          <table class="table">
            <thead>
              <tr>
                <th>Barbeiro</th>
                <th>Seg</th>
                <th>Ter</th>
                <th>Qua</th>
                <th>Qui</th>
                <th>Sex</th>
                <th>Sab</th>
                <th>Dom</th>
              </tr>
            </thead>
            <tbody>
              <% if (barbeiros == null || barbeiros.isEmpty()) { %>
                <tr>
                  <td colspan="8">Sem barbeiros cadastrados.</td>
                </tr>
              <% } else { %>
                <% for (Barbeiro b : barbeiros) { %>
                  <tr>
                    <td><%= b.getNomeBarbeiro() %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Segunda", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Terca", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Quarta", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Quinta", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Sexta", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Sabado", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                    <td><%= grade.get(b.getIdBarbeiro()).getOrDefault("Domingo", java.util.Collections.emptyList()).toString().replace("[","").replace("]","") %></td>
                  </tr>
                <% } %>
              <% } %>
            </tbody>
          </table>
        </article>
        <% if ("dono".equals(role)) { %>
        <article class="card" data-stagger>
          <h3>Bloquear horarios</h3>
          <form class="form" method="post" action="<%= request.getContextPath() %>/BloqueioHorarioController">
            <input type="hidden" name="action" value="adicionar" />
            <div class="field">
              <label>Barbeiro</label>
              <select name="id_barbeiro" required>
                <option value="">Selecione</option>
                <% for (Barbeiro barbeiro : barbeiros) { %>
                  <option value="<%= barbeiro.getIdBarbeiro() %>"><%= barbeiro.getNomeBarbeiro() %></option>
                <% } %>
              </select>
            </div>
            <div class="field">
              <label>Data</label>
              <input
                type="date"
                name="data_display"
                data-bloqueio-data
                lang="pt-BR"
                required
              />
              <input type="hidden" name="data" />
            </div>
            <div class="field recorrente-field">
              <label class="recorrente-label">
                <input type="checkbox" name="recorrente" value="true" />
                Bloqueio recorrente (todos os dias)
              </label>
            </div>
            <div class="split">
              <div class="field">
                <label>Hora inicio</label>
                <input type="time" name="hora_inicio" required />
              </div>
              <div class="field">
                <label>Hora fim</label>
                <input type="time" name="hora_fim" required />
              </div>
            </div>
            <button class="btn">Salvar bloqueio</button>
          </form>
          <div style="margin-top: 16px;">
            <h4 style="margin-bottom: 8px;">Bloqueios cadastrados</h4>
            <table class="table">
              <thead>
                <tr>
                  <th>Barbeiro</th>
                  <th>Data</th>
                  <th>Inicio</th>
                  <th>Fim</th>
                  <th>Acoes</th>
                </tr>
              </thead>
              <tbody>
                <% if (bloqueios == null || bloqueios.isEmpty()) { %>
                  <tr>
                    <td colspan="5">Sem bloqueios cadastrados.</td>
                  </tr>
                <% } else { %>
                  <% for (BloqueioHorario b : bloqueios) { %>
                    <tr>
                      <td><%= b.getBarbeiro() != null ? barbeiroNomes.getOrDefault(b.getBarbeiro().getIdBarbeiro(), "Barbeiro") : "-" %></td>
                    <td><%= b.getDataBloqueioHorario() != null ? b.getDataBloqueioHorario().format(dtf) : "Recorrente" %></td>
                      <td><%= b.getHoraInicioBloqueioHorario() %></td>
                      <td><%= b.getHoraFimBloqueioHorario() %></td>
                      <td>
                        <form method="post" action="<%= request.getContextPath() %>/BloqueioHorarioController" style="display:inline;">
                          <input type="hidden" name="action" value="deletar" />
                          <input type="hidden" name="id" value="<%= b.getIdBloqueioHorario() %>" />
                          <button class="btn ghost icon-btn" type="submit" onclick="return confirm('Deseja excluir este bloqueio?')" aria-label="Excluir">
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
          </div>
        </article>
        <% } %>
      </section>
    </main>
  </div>

  <script src="assets/js/app.js"></script>
  <script>
    const bloqueioDate = document.querySelector("[data-bloqueio-data]");
    const bloqueioHidden = document.querySelector('input[name="data"]');
    const bloqueioRecorrente = document.querySelector('input[name="recorrente"]');
    if (bloqueioDate && bloqueioHidden) {
      const syncDate = () => {
        if (bloqueioRecorrente && bloqueioRecorrente.checked) {
          bloqueioHidden.value = "";
          bloqueioDate.value = "";
          bloqueioDate.disabled = true;
          bloqueioDate.required = false;
          return;
        }
        bloqueioDate.disabled = false;
        bloqueioDate.required = true;
        bloqueioHidden.value = bloqueioDate.value || "";
      };
      bloqueioDate.addEventListener("change", syncDate);
      bloqueioDate.addEventListener("input", syncDate);
      if (bloqueioRecorrente) {
        bloqueioRecorrente.addEventListener("change", syncDate);
      }
      syncDate();
    }
  </script>
</body>
</html>
