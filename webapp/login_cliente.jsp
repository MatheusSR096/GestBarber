<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>GestBarber - Acesso Cliente</title>
  <meta name="app-context" content="<%= request.getContextPath() %>" />
  <link rel="stylesheet" href="assets/css/app.css" />
</head>
<body>
  <main class="login-page">
    <section class="card login-card" data-stagger>
      <div class="logo">GestBarber</div>
      <h1>Cliente</h1>
      <p>Entre ou crie sua conta para agendar.</p>

      <div class="auth-switch" role="tablist" aria-label="Acesso">
        <button class="auth-tab is-active" type="button" data-auth-tab="login">Entrar</button>
        <button class="auth-tab" type="button" data-auth-tab="signup">Cadastrar</button>
      </div>

      <div class="auth-panel is-active" data-auth-panel="login">
        <form class="form" data-login-form method="post" action="<%= request.getContextPath() %>/LoginController">
          <div class="field">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" placeholder="cliente@email.com" required />
          </div>
          <div class="field">
            <label for="senha">Senha</label>
            <input type="password" id="senha" name="senha" placeholder="********" required />
          </div>
          <div class="alert" data-login-alert hidden></div>
          <button class="btn" type="submit" data-login-button>Entrar</button>
        </form>
      </div>

      <div class="auth-panel" data-auth-panel="signup">
        <form class="form" data-signup-form method="post" action="<%= request.getContextPath() %>/ClienteController">
          <input type="hidden" name="action" value="adicionar" />
          <div class="split">
            <div class="field">
              <label for="nome">Nome completo</label>
              <input type="text" id="nome" name="nomeCliente" placeholder="Ex: Joao Fernandes" required />
            </div>
            <div class="field">
              <label for="telefone">Telefone</label>
              <input type="tel" id="telefone" name="telefoneCliente" placeholder="(11) 99999-0000" required />
            </div>
          </div>
          <div class="field">
            <label for="emailCadastro">Email</label>
            <input type="email" id="emailCadastro" name="emailCliente" placeholder="joao@email.com" required />
          </div>
          <div class="split">
            <div class="field">
              <label for="senhaCadastro">Senha</label>
              <input type="password" id="senhaCadastro" name="senhaCliente" placeholder="Crie uma senha" required />
            </div>
            <div class="field">
              <label for="senhaConfirmacao">Confirmar senha</label>
              <input type="password" id="senhaConfirmacao" name="senhaConfirmacao" placeholder="Repita a senha" required />
            </div>
          </div>
          <div class="alert" data-signup-alert hidden></div>
          <button class="btn" type="submit">Criar conta</button>
        </form>
      </div>
    </section>
  </main>

  <script src="assets/js/login.js?v=4" defer></script>
</body>
</html>
