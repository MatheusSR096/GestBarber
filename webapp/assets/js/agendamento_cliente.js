(() => {
  const form = document.querySelector("[data-agendamento-form]");
  const alertBox = document.querySelector("[data-agendamento-alert]");
  const barbeirosSelect = document.querySelector('[name="id_barbeiro"]');
  const servicosList = document.querySelector("[data-servicos-lista]");
  const dataEscolhida = document.querySelector("[data-data-escolhida]");
  const grid = document.querySelector("[data-disponibilidade-grid]");
  const inputData = form?.querySelector('input[name="data"]');
  const inputHora = form?.querySelector('input[name="hora"]');
  const inputHoraFim = form?.querySelector('input[name="hora_fim"]');

  const context =
    document.querySelector('meta[name="app-context"]')?.getAttribute("content") || "";
  const basePath = context === "/" ? "" : context;

  const showAlert = (message) => {
    if (!alertBox) return;
    alertBox.textContent = message;
    alertBox.hidden = false;
  };

  const clearAlert = () => {
    if (!alertBox) return;
    alertBox.hidden = true;
  };

  const formatBr = (iso) => {
    if (!iso || !iso.includes("-")) return "";
    const [y, m, d] = iso.split("-");
    return `${d}/${m}/${y}`;
  };

  const renderEmpty = (message) => {
    if (!grid) return;
    grid.innerHTML = `<div class="time-slot"><span>${message}</span><span class="badge">--</span></div>`;
  };

  const renderSlots = (dias) => {
    if (!grid) return;
    if (!Array.isArray(dias) || dias.length === 0) {
      renderEmpty("Sem horarios disponiveis.");
      return;
    }

    const pickedIso = getPickedIso();
    const diasFiltrados = pickedIso ? dias.filter((d) => d.data === pickedIso) : [];

    if (!pickedIso) {
      renderEmpty("Escolha uma data para ver os horarios.");
      return;
    }

    if (diasFiltrados.length === 0) {
      renderEmpty("Sem horarios para a data escolhida.");
      return;
    }

    const dia = diasFiltrados[0];
    const dataBr = formatBr(dia.data);
    const slots = Array.isArray(dia.slots) ? dia.slots : [];
    if (slots.length === 0) {
      renderEmpty(`Sem horarios em ${dataBr}.`);
      return;
    }

    grid.innerHTML = `
      <div class="time-slot">
        <strong>${dataBr} (${dia.diaSemana})</strong>
        <div class="slot-grid">
          ${slots
            .map(
              (s) => `
                <button type="button" class="btn ghost" data-slot data-date="${dia.data}" data-inicio="${s.horaInicio}" data-fim="${s.horaFim}">
                  ${s.horaInicio} - ${s.horaFim}
                </button>`
            )
            .join("")}
        </div>
      </div>
    `;
  };

  const toIso = (value) => {
    if (!value) return "";
    if (value.includes("-")) return value;
    const m = value.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
    if (!m) return "";
    return `${m[3]}-${m[2]}-${m[1]}`;
  };

  const getPickedIso = () => {
    if (!dataEscolhida) return "";
    if (dataEscolhida.type === "date" && dataEscolhida.valueAsDate) {
      return dataEscolhida.valueAsDate.toISOString().slice(0, 10);
    }
    return toIso(dataEscolhida.value || "");
  };

  let disponibilidadeCache = [];

  const carregarDisponibilidade = async () => {
    clearAlert();
    const idBarbeiro = barbeirosSelect?.value;
    const servicosIds = servicosList
      ? Array.from(servicosList.querySelectorAll('input[name="servicoIds"]:checked'))
          .map((o) => o.value)
          .filter(Boolean)
      : [];
    if (!idBarbeiro) {
      renderEmpty("Selecione um barbeiro para ver os horarios.");
      return;
    }
    if (servicosIds.length === 0) {
      renderEmpty("Selecione ao menos um servico para ver os horarios.");
      return;
    }
    try {
      const response = await fetch(
        `${basePath}/DisponibilidadeController?barbeiroId=${idBarbeiro}&servicoIds=${encodeURIComponent(
          servicosIds.join(",")
        )}&dias=7`
      );
      if (!response.ok) {
        renderEmpty("Falha ao carregar horarios.");
        return;
      }
      const data = await response.json();
      disponibilidadeCache = Array.isArray(data) ? data : [];
      renderSlots(disponibilidadeCache);
    } catch (err) {
      renderEmpty("Falha ao carregar horarios.");
    }
  };

  if (barbeirosSelect) {
    barbeirosSelect.addEventListener("change", carregarDisponibilidade);
  }
  if (servicosList) {
    servicosList.addEventListener("change", carregarDisponibilidade);
  }
  if (dataEscolhida) {
    const onDateChange = () => {
      const iso = getPickedIso();
      if (inputData) inputData.value = iso || "";
      renderSlots(disponibilidadeCache);
    };
    dataEscolhida.addEventListener("input", onDateChange);
    dataEscolhida.addEventListener("change", onDateChange);
  }

  if (grid) {
    grid.addEventListener("click", (event) => {
      const btn = event.target.closest("[data-slot]");
      if (!btn) return;
      const data = btn.getAttribute("data-date");
      const inicio = btn.getAttribute("data-inicio");
      const fim = btn.getAttribute("data-fim");
      if (dataEscolhida) dataEscolhida.value = data || "";
      if (inputData) inputData.value = data || "";
      if (inputHora) inputHora.value = inicio || "";
      if (inputHoraFim) inputHoraFim.value = fim || "";
      grid.querySelectorAll("[data-slot]").forEach((el) => el.classList.remove("is-active"));
      btn.classList.add("is-active");
    });
  }

  if (form) {
    form.addEventListener("submit", (event) => {
      clearAlert();
      if (!dataEscolhida?.value || !inputHora?.value) {
        event.preventDefault();
        showAlert("Selecione um horario disponivel antes de continuar.");
      }
    });
  }

  carregarDisponibilidade();
})();
