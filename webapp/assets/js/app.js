(() => {
  const page = document.body.getAttribute("data-page");
  const role = document.body.getAttribute("data-role");
  if (page) {
    document.querySelectorAll(".nav a").forEach((link) => {
      if (link.getAttribute("data-page") === page) {
        link.classList.add("active");
      }
    });
  }

  if (role) {
    const nav = document.querySelectorAll(".nav a");
    const deny = new Set();

    if (role === "usuario" || role === "cliente") {
      deny.add("clientes");
      deny.add("barbeiros");
      deny.add("servicos");
      deny.add("produtos");
      deny.add("vendas");
      deny.add("estoque");
      deny.add("horarios");
      nav.forEach((link) => {
        if (link.getAttribute("data-page") === "dashboard") {
          link.setAttribute("href", "dashboard_cliente.jsp");
        }
      });
    } else if (role === "barbeiro") {
      deny.add("agendamento");
      deny.add("clientes");
      deny.add("barbeiros");
      deny.add("servicos");
      deny.add("produtos");
      deny.add("horarios");
      nav.forEach((link) => {
        if (link.getAttribute("data-page") === "dashboard") {
          link.setAttribute("href", "dashboard_barbeiro.jsp");
        }
      });
    }

    if (deny.size) {
      nav.forEach((link) => {
        const key = link.getAttribute("data-page");
        if (deny.has(key)) {
          link.style.display = "none";
        }
      });
    }
  }

  document.querySelectorAll("[data-stagger]").forEach((el, idx) => {
    el.style.animationDelay = `${idx * 0.06}s`;
  });

  const yearTarget = document.querySelector("[data-year]");
  if (yearTarget) {
    yearTarget.textContent = new Date().getFullYear();
  }

})();
