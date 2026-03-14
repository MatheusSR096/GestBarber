(() => {
  const form = document.querySelector("[data-login-form]");
  const signupForm = document.querySelector("[data-signup-form]");
  const alertBox = document.querySelector("[data-login-alert]");
  const signupAlert = document.querySelector("[data-signup-alert]");
  const button = document.querySelector("[data-login-button]");
  const ownerToggle = document.querySelector("#isOwner");
  const ownerFields = document.querySelectorAll("[data-owner-only]");
  const tabs = document.querySelectorAll("[data-auth-tab]");
  const panels = document.querySelectorAll("[data-auth-panel]");

  const setActivePanel = (panelName) => {
    tabs.forEach((tab) => {
      tab.classList.toggle("is-active", tab.dataset.authTab === panelName);
    });
    panels.forEach((panel) => {
      panel.classList.toggle("is-active", panel.dataset.authPanel === panelName);
    });
  };

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => setActivePanel(tab.dataset.authTab));
  });

  if (ownerToggle && ownerFields.length) {
    const syncOwnerFields = () => {
      ownerFields.forEach((el) => {
        el.hidden = !ownerToggle.checked;
      });
    };
    ownerToggle.addEventListener("change", syncOwnerFields);
    syncOwnerFields();
  }

  if (!form) return;

  const showAlert = (message) => {
    if (!alertBox) return;
    alertBox.textContent = message;
    alertBox.hidden = false;
  };

  const showSignupAlert = (message) => {
    if (!signupAlert) return;
    signupAlert.textContent = message;
    signupAlert.hidden = false;
  };

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (alertBox) alertBox.hidden = true;

    const email = form.querySelector("#email").value.trim();
    const senha = form.querySelector("#senha").value.trim();

    if (!email || !senha) {
      showAlert("Preencha email e senha para continuar.");
      return;
    }

    button.disabled = true;
    button.textContent = "Entrando...";

    try {
      const formAction = form.getAttribute("action") || "";
      const context =
        document.querySelector('meta[name="app-context"]')?.getAttribute("content") || "";
      const basePath = context === "/" ? "" : context;
      const loginUrl = formAction || `${basePath}/LoginController`;
      const response = await fetch(loginUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, senha }),
      });

      const rawText = await response.text();
      let payload = {};
      try {
        payload = rawText ? JSON.parse(rawText) : {};
      } catch (err) {
        payload = {};
      }

      if (!response.ok) {
        const fallback = rawText
          ? "Falha ao autenticar. Verifique o endpoint e o servlet."
          : "Nao foi possivel autenticar.";
        showAlert(payload.message || fallback);
        return;
      }

      const userType = payload.userType || "usuario";
      const redirectMap = {
        dono: "dashboard_dono.jsp",
        barbeiro: "dashboard_barbeiro.jsp",
        cliente: "dashboard_cliente.jsp",
        usuario: "dashboard_cliente.jsp",
      };
      window.location.href = redirectMap[userType] || "dashboard_dono.jsp";
    } catch (err) {
      showAlert("Falha de conexao. Tente novamente.");
    } finally {
      button.disabled = false;
      button.textContent = "Entrar";
    }
  });

  if (!signupForm) return;

  signupForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (signupAlert) signupAlert.hidden = true;

    const formData = new FormData(signupForm);
    const nome = signupForm.querySelector("#nome")?.value.trim();
    const telefone = signupForm.querySelector("#telefone")?.value.trim();
    const email = signupForm.querySelector("#emailCadastro")?.value.trim();
    const senha = signupForm.querySelector("#senhaCadastro")?.value.trim();
    const senhaConfirmacao = signupForm.querySelector("#senhaConfirmacao")?.value.trim();
    const isOwner =
      signupForm.dataset.ownerSignup === "true" ||
      (ownerToggle && ownerToggle.checked) ||
      formData.get("isOwner") === "true";
    const isBarberSignup = signupForm.dataset.barbeiroSignup === "true";
    const dataAdmissaoRaw = signupForm.querySelector("#dataAdmissao")?.value || "";
    const dataAdmissao = dataAdmissaoRaw.includes("/")
      ? dataAdmissaoRaw.split("/").reverse().join("-")
      : dataAdmissaoRaw;

    if (!nome || !telefone || !email || !senha || !senhaConfirmacao) {
      showSignupAlert("Preencha todos os campos para continuar.");
      return;
    }
    if ((isOwner || isBarberSignup) && !dataAdmissao) {
      showSignupAlert("Informe a data de admissao.");
      return;
    }

    if (senha !== senhaConfirmacao) {
      showSignupAlert("As senhas não conferem.");
      return;
    }

    try {
      const formAction = signupForm.getAttribute("action") || "";
      const context =
        document.querySelector('meta[name="app-context"]')?.getAttribute("content") || "";
      const basePath = context === "/" ? "" : context;
      const signupUrl = isOwner || isBarberSignup
        ? `${basePath}/BarbeiroController`
        : formAction || `${basePath}/ClienteController`;
      const response = await fetch(signupUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(
          isOwner || isBarberSignup
            ? {
                nome,
                telefone,
                email,
                senha,
                dataAdmissao,
                ehDono: isOwner,
                ativo: true,
              }
            : {
                nome,
                telefone,
                email,
                senha,
                ativo: true,
              }
        ),
      });

      const rawText = await response.text();
      let payload = {};
      try {
        payload = rawText ? JSON.parse(rawText) : {};
      } catch (err) {
        payload = {};
      }

      if (!response.ok) {
        const fallback = rawText
          ? "Falha ao cadastrar. Verifique o endpoint e o servlet."
          : "Nao foi possivel cadastrar.";
        showSignupAlert(payload.message || fallback);
        return;
      }

      showSignupAlert("Cadastro realizado. Faça login para continuar.");
      signupForm.reset();
      setTimeout(() => {
        setActivePanel("login");
        form?.querySelector("#email")?.focus();
      }, 500);
    } catch (err) {
      showSignupAlert("Falha de conexao. Tente novamente.");
    }
  });
})();
