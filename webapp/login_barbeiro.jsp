<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Acesso Barbeiro</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body>
  <main class="login-page">
    <section class="card login-card" data-stagger>
      <div class="logo">GestBarber</div>
      <h1>Barbeiro</h1>
      <p>Entre com sua conta de barbeiro.</p>

      <div class="auth-panel is-active" data-auth-panel="login">
        <form class="form" data-login-form method="post" action="<%= request.getContextPath() %>/LoginController">
          <div class="field">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" placeholder="barbeiro@gestbarber.com" required />
          </div>
          <div class="field">
            <label for="senha">Senha</label>
            <input type="password" id="senha" name="senha" placeholder="********" required />
          </div>
          <div class="alert" data-login-alert hidden></div>
          <button class="btn" type="submit" data-login-button>Entrar</button>
        </form>
      </div>

    </section>
  </main>
  <script src="assets/js/login.js?v=4" defer></script>
</body>
</html>
