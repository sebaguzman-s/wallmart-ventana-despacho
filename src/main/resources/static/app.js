/* app.js - Frontend "igual al PDF" consumiendo tu backend Spring Boot */

const API = {
  dates: (postalCode) => `/availability/dates?postalCode=${encodeURIComponent(postalCode)}`,
  windows: (postalCode, date) =>
    `/availability/windows?postalCode=${encodeURIComponent(postalCode)}&date=${encodeURIComponent(date)}`,
  reserve: () => `/reservations`,
};

const state = {
  postalCode: null,
  addressLine: "",
  customerName: "Pedro Perez",
  dates: [],
  selectedDate: null,
  windows: [],
  selectedWindowId: null,
  busy: false,
};

const els = {
  // Header buttons
  btnBack: document.getElementById("btnBack"),
  btnClose: document.getElementById("btnClose"),

  // Tabs
  tabPickup: document.getElementById("tabPickup"),
  tabDelivery: document.getElementById("tabDelivery"),

  // Address summary
  customerName: document.getElementById("customerName"),
  addressLineText: document.getElementById("addressLineText"),
  btnChangeAddress: document.getElementById("btnChangeAddress"),

  // Dates / slots
  datesRow: document.getElementById("datesRow"),
  slotsList: document.getElementById("slotsList"),

  // Bottom
  btnReserve: document.getElementById("btnReserve"),
  bottomMsg: document.getElementById("bottomMsg"),

  // Modal
  modal: document.getElementById("modal"),
  modalBackdrop: document.getElementById("modalBackdrop"),
  modalClose: document.getElementById("modalClose"),
  btnCancelModal: document.getElementById("btnCancelModal"),
  btnSaveAddress: document.getElementById("btnSaveAddress"),
  modalError: document.getElementById("modalError"),

  // Modal fields
  postalCodeInput: document.getElementById("postalCodeInput"),
  addressLineInput: document.getElementById("addressLineInput"),
  customerNameInput: document.getElementById("customerNameInput"),
};

// ------------------------- Helpers -------------------------

function $(v) {
  return v === null || v === undefined ? "" : String(v);
}

function setBusy(isBusy, msg = "") {
  state.busy = isBusy;
  els.btnReserve.disabled = isBusy || !state.selectedWindowId;
  els.bottomMsg.textContent = msg;
}

function formatCLP(value) {
  const n = Number(value);
  if (Number.isNaN(n)) return "$0";
  return new Intl.NumberFormat("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 }).format(n);
}

function parseISODate(iso) {
  // iso: YYYY-MM-DD
  const [y, m, d] = iso.split("-").map(Number);
  return new Date(y, m - 1, d);
}

function pad2(n) {
  return String(n).padStart(2, "0");
}

function toISODate(d) {
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
}

function dowShortEs(d) {
  // lun, mar, mié, jue, vie, sáb, dom
  const map = ["dom", "lun", "mar", "mié", "jue", "vie", "sáb"];
  return map[d.getDay()];
}

function monthShortEs(d) {
  const map = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"];
  return map[d.getMonth()];
}

function clearSelection() {
  state.selectedWindowId = null;
  els.btnReserve.disabled = true;
}

function showModal(open) {
  if (open) {
    els.modal.classList.add("open");
    els.modal.setAttribute("aria-hidden", "false");
    els.modalError.textContent = "";

    // precargar valores actuales
    els.postalCodeInput.value = state.postalCode ?? "";
    els.addressLineInput.value = state.addressLine ?? "";
    els.customerNameInput.value = state.customerName ?? "Pedro Perez";

    setTimeout(() => els.postalCodeInput.focus(), 50);
  } else {
    els.modal.classList.remove("open");
    els.modal.setAttribute("aria-hidden", "true");
    els.modalError.textContent = "";
  }
}

function saveToLocalStorage() {
  const payload = {
    postalCode: state.postalCode,
    addressLine: state.addressLine,
    customerName: state.customerName,
  };
  localStorage.setItem("walmart_ui_state", JSON.stringify(payload));
}

function loadFromLocalStorage() {
  try {
    const raw = localStorage.getItem("walmart_ui_state");
    if (!raw) return;
    const payload = JSON.parse(raw);
    if (payload && typeof payload === "object") {
      if (payload.postalCode !== undefined) state.postalCode = payload.postalCode;
      if (payload.addressLine !== undefined) state.addressLine = payload.addressLine;
      if (payload.customerName !== undefined) state.customerName = payload.customerName;
    }
  } catch {
    // ignore
  }
}

async function apiFetch(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });

  const contentType = res.headers.get("content-type") || "";
  let body = null;

  if (contentType.includes("application/json")) {
    body = await res.json().catch(() => null);
  } else {
    body = await res.text().catch(() => "");
  }

  if (!res.ok) {
    const err = new Error("HTTP_ERROR");
    err.status = res.status;
    err.body = body;
    throw err;
  }

  return body;
}

// ------------------------- Rendering -------------------------

function renderHeaderAddress() {
  els.customerName.textContent = state.customerName || "Pedro Perez";
  els.addressLineText.textContent = state.addressLine || "Ingresa una dirección para comenzar";
}

function renderDates() {
  els.datesRow.innerHTML = "";

  if (!state.dates || state.dates.length === 0) {
    els.datesRow.innerHTML = `<div class="muted" style="padding:10px 12px;">No hay fechas disponibles.</div>`;
    return;
  }

  state.dates.forEach((iso) => {
    const d = parseISODate(iso);
    const chip = document.createElement("button");
    chip.type = "button";
    chip.className = "daychip" + (state.selectedDate === iso ? " selected" : "");
    chip.dataset.date = iso;

    chip.innerHTML = `
      <div class="dow">${dowShortEs(d)}</div>
      <div class="day">${d.getDate()}</div>
      <div class="month">${monthShortEs(d)}</div>
    `;

    chip.addEventListener("click", () => onSelectDate(iso));
    els.datesRow.appendChild(chip);
  });
}

function renderSlots() {
  els.slotsList.innerHTML = "";

  if (!state.selectedDate) {
    els.slotsList.innerHTML = `<div class="muted">Selecciona un día para ver horarios.</div>`;
    return;
  }

  if (!state.windows || state.windows.length === 0) {
    els.slotsList.innerHTML = `<div class="muted">No hay horarios disponibles para este día.</div>`;
    return;
  }

  state.windows.forEach((w) => {
    const el = document.createElement("div");
    const selected = state.selectedWindowId === w.id;
    el.className = "slot" + (selected ? " selected" : "");
    el.dataset.windowId = w.id;

    // w.start / w.end vienen como "HH:mm:ss" o "HH:mm"
    const start = $(w.start).slice(0, 5);
    const end = $(w.end).slice(0, 5);
    const price = formatCLP(w.price);

    el.innerHTML = `
      <div class="radio"></div>
      <div class="slot-main">
        <div class="slot-time">${start} - ${end}</div>
        <div class="slot-sub">Disponible</div>
      </div>
      <div class="slot-price">${price}</div>
    `;

    el.addEventListener("click", () => {
      state.selectedWindowId = w.id;
      els.btnReserve.disabled = state.busy ? true : false;
      els.bottomMsg.textContent = "";
      // re-render selection
      renderSlots();
      els.btnReserve.disabled = state.busy || !state.selectedWindowId;
    });

    els.slotsList.appendChild(el);
  });

  els.btnReserve.disabled = state.busy || !state.selectedWindowId;
}

// ------------------------- Actions -------------------------

async function loadDates() {
  if (!Number.isInteger(state.postalCode)) {
    els.bottomMsg.textContent = "Ingresa un código postal válido.";
    return;
  }

  setBusy(true, "Cargando fechas disponibles…");
  clearSelection();
  state.selectedDate = null;
  state.windows = [];
  renderSlots();

  try {
    const dates = await apiFetch(API.dates(state.postalCode));
    state.dates = Array.isArray(dates) ? dates : [];
    // seleccionamos la primera fecha por UX (como el PDF)
    state.selectedDate = state.dates[0] || null;

    renderDates();

    if (state.selectedDate) {
      await loadWindowsForSelectedDate();
    } else {
      renderSlots();
      setBusy(false, "No hay fechas disponibles para esa dirección.");
    }
  } catch (e) {
    const msg = mapErrorToMessage(e);
    state.dates = [];
    state.selectedDate = null;
    renderDates();
    renderSlots();
    setBusy(false, msg);
  }

  setBusy(false, "");
}

async function onSelectDate(iso) {
  if (state.busy) return;
  state.selectedDate = iso;
  clearSelection();
  renderDates();
  await loadWindowsForSelectedDate();
}

async function loadWindowsForSelectedDate() {
  if (!state.selectedDate || !Number.isInteger(state.postalCode)) return;

  setBusy(true, "Cargando horarios…");
  clearSelection();

  try {
    const windows = await apiFetch(API.windows(state.postalCode, state.selectedDate));
    state.windows = Array.isArray(windows) ? windows : [];
    renderSlots();
    setBusy(false, "");
  } catch (e) {
    state.windows = [];
    renderSlots();
    setBusy(false, mapErrorToMessage(e));
  }
}

async function reserveSelected() {
  if (!state.selectedWindowId) {
    els.bottomMsg.textContent = "Selecciona un horario antes de reservar.";
    return;
  }
  if (!Number.isInteger(state.postalCode)) {
    els.bottomMsg.textContent = "Ingresa un código postal válido.";
    return;
  }

  setBusy(true, "Reservando…");

  try {
    const body = {
      windowId: state.selectedWindowId,
      postalCode: state.postalCode,
      addressLine: state.addressLine || "",
    };

    const reservation = await apiFetch(API.reserve(), {
      method: "POST",
      body: JSON.stringify(body),
    });

    els.bottomMsg.textContent = `Reserva creada ✅ (id: ${reservation.id})`;
    // refrescamos horarios para reflejar cupos actualizados
    await loadWindowsForSelectedDate();
    clearSelection();
    renderSlots();
  } catch (e) {
    els.bottomMsg.textContent = mapErrorToMessage(e);
  } finally {
    setBusy(false, "");
    els.btnReserve.disabled = !state.selectedWindowId;
  }
}

function mapErrorToMessage(e) {
  // Manejo con lo que devuelve tu ApiExceptionHandler
  if (!e || !e.status) return "Error inesperado.";

  if (e.status === 400) {
    // sin cobertura o bad request
    const msg = e.body?.message ? String(e.body.message) : "";
    if (msg.includes("No coverage")) return "No hay cobertura para ese código postal.";
    return "Solicitud inválida (revisa los datos).";
  }

  if (e.status === 404) {
    return "La ventana ya no existe (recarga disponibilidad).";
  }

  if (e.status === 409) {
    const code = e.body?.error;
    if (code === "ZONE_SOLD_OUT") return "Ese horario se agotó para tu zona. Elige otro.";
    if (code === "WINDOW_SOLD_OUT") return "Ese horario se agotó. Elige otro.";
    return "Conflicto al reservar (posible agotamiento).";
  }

  return `Error ${e.status}.`;
}

// ------------------------- Events -------------------------

function wireEvents() {
  // Tabs (por ahora solo visual)
  els.tabPickup.addEventListener("click", () => {
    els.bottomMsg.textContent = "Pickup no implementado en esta entrega (solo Despacho a domicilio).";
    els.tabPickup.classList.add("active");
    els.tabDelivery.classList.remove("active");
    setTimeout(() => {
      els.tabPickup.classList.remove("active");
      els.tabDelivery.classList.add("active");
      els.bottomMsg.textContent = "";
    }, 1200);
  });

  // address modal
  els.btnChangeAddress.addEventListener("click", () => showModal(true));
  els.modalBackdrop.addEventListener("click", () => showModal(false));
  els.modalClose.addEventListener("click", () => showModal(false));
  els.btnCancelModal.addEventListener("click", () => showModal(false));

  els.btnSaveAddress.addEventListener("click", async () => {
    els.modalError.textContent = "";

    const postal = Number(els.postalCodeInput.value);
    const address = els.addressLineInput.value.trim();
    const name = els.customerNameInput.value.trim();

    if (!Number.isInteger(postal) || postal < 0 || postal > 99999) {
      els.modalError.textContent = "Código postal inválido (0 a 99999).";
      return;
    }
    if (!address) {
      els.modalError.textContent = "Ingresa una dirección.";
      return;
    }

    state.postalCode = postal;
    state.addressLine = address;
    state.customerName = name || "Pedro Perez";

    saveToLocalStorage();
    renderHeaderAddress();
    showModal(false);

    // Auto-cargar fechas al guardar, como UX del PDF
    await loadDates();
  });

  // reservar
  els.btnReserve.addEventListener("click", reserveSelected);

  // botones header (solo UX)
  els.btnBack.addEventListener("click", () => (els.bottomMsg.textContent = "Volver (no implementado)"));
  els.btnClose.addEventListener("click", () => (els.bottomMsg.textContent = "Cerrar (no implementado)"));
}

// ------------------------- Init -------------------------

function init() {
  loadFromLocalStorage();
  renderHeaderAddress();
  wireEvents();

  // Si ya hay datos guardados, autoload
  if (Number.isInteger(state.postalCode) && state.addressLine) {
    loadDates();
  } else {
    // abre modal para que quede igual “flujo app”
    showModal(true);
  }
}

init();
