(() => {
  const displayRegex = /^(\d{2})\/(\d{2})\/(\d{4})$/;
  const isoRegex = /^(\d{4})-(\d{2})-(\d{2})$/;

  const digitsOnly = (value = "") => value.replace(/\D/g, "").slice(0, 8);

  const formatFriendly = (value) => {
    const digits = digitsOnly(value);
    if (digits.length <= 2) return digits;
    if (digits.length <= 4) return `${digits.slice(0, 2)}/${digits.slice(2)}`;
    return `${digits.slice(0, 2)}/${digits.slice(2, 4)}/${digits.slice(4)}`;
  };

  const isoFromDisplay = (value = "") => {
    const match = value.trim().match(displayRegex);
    if (!match) return "";
    return `${match[3]}-${match[2]}-${match[1]}`;
  };

  const displayFromIso = (value = "") => {
    const match = value.trim().match(isoRegex);
    if (!match) return "";
    return `${match[3]}/${match[2]}/${match[1]}`;
  };

  const forms = new Map();

  const handleSubmit = (event) => {
    const form = event.currentTarget;
    const inputs = forms.get(form);
    if (!inputs?.size) return;

    let mutated = false;
    inputs.forEach((input) => {
      const iso = isoFromDisplay(input.value);
      if (!iso) return;
      mutated = true;
      input.dataset.dateFieldsOriginal = input.value;
      input.value = iso;
      input.dataset.dateFieldsWasFormatted = "true";
    });

    if (!mutated) return;

    setTimeout(() => {
      inputs.forEach((input) => {
        if (input.dataset.dateFieldsWasFormatted !== "true") return;
        input.value =
          displayFromIso(input.value) || formatFriendly(input.dataset.dateFieldsOriginal || "");
        delete input.dataset.dateFieldsWasFormatted;
        delete input.dataset.dateFieldsOriginal;
      });
    }, 0);
  };

  const ensureForm = (input) => {
    const form = input.form;
    if (!form) return null;
    if (!forms.has(form)) {
      forms.set(form, new Set());
      form.addEventListener("submit", handleSubmit, true);
    }
    return forms.get(form);
  };

  const registerField = (input) => {
    ensureForm(input)?.add(input);

    const applyMask = () => {
      const formatted = formatFriendly(input.value);
      if (formatted === input.value) return;
      const cursor = input.selectionStart;
      input.value = formatted;
      if (cursor !== null) {
        const position = Math.min(cursor, formatted.length);
        input.setSelectionRange(position, position);
      }
    };

    input.addEventListener("input", applyMask);
    input.addEventListener("blur", () => {
      const iso = isoFromDisplay(input.value);
      input.value = iso ? displayFromIso(iso) : formatFriendly(input.value);
    });

    const initial = displayFromIso(input.value) || formatFriendly(input.value);
    if (initial && initial !== input.value) {
      input.value = initial;
    }
  };

  document.querySelectorAll("[data-date-field]").forEach(registerField);

  window.dateFields = {
    isoFromDisplay,
    displayFromIso,
    formatForDisplay: formatFriendly,
  };
})();
