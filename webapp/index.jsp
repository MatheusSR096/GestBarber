<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Login</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body>
  <main class="login-page">
    <section class="card login-card" data-stagger>
      <div class="logo">GestBarber</div>
      <h1>Bem-vindo</h1>
      <p>Escolha o tipo de acesso para continuar.</p>

      <div style="display: grid; gap: 12px; margin-top: 16px;">
        <a class="btn" href="login_cliente.jsp">Entrar como cliente</a>
        <a class="btn secondary" href="login_barbeiro.jsp">Entrar como barbeiro</a>
      </div>

      <div class="quick-links" style="margin-top: 16px;">
        <span class="badge">Acesso seguro</span>
        <span class="badge">Agenda inteligente</span>
        <span class="badge">Controle financeiro</span>
      </div>
    </section>
  </main>
</body>
</html>
