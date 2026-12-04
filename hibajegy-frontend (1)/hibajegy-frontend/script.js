const API_URL = "/api/hibajegyek";
const lista = document.getElementById("hibajegy-lista");
const form = document.getElementById("hibajegy-form");
const uzenet = document.getElementById("uzenet");
const kuldesGomb = document.getElementById("kuldes-gomb");
const leirasMezo = document.getElementById("leiras");
let hibajegyek = [];

function uzenetMutat(szoveg, tipus) {
  uzenet.textContent = szoveg;
  uzenet.className = `message ${tipus}`;
  uzenet.hidden = false;
}
function uzenetElrejt() {
  uzenet.hidden = true;
}
function kovetkezoAllapot(allapot) {
  if (allapot === "UJ") return "FOLYAMATBAN";
  if (allapot === "FOLYAMATBAN") return "MEGOLDVA";
  return null;
}
function statisztikaFrissit() {
  document.getElementById("osszes-szam").textContent = hibajegyek.length;
  document.getElementById("uj-szam").textContent = hibajegyek.filter(
    (j) => j.allapot === "UJ",
  ).length;
  document.getElementById("folyamatban-szam").textContent = hibajegyek.filter(
    (j) => j.allapot === "FOLYAMATBAN",
  ).length;
  document.getElementById("megoldva-szam").textContent = hibajegyek.filter(
    (j) => j.allapot === "MEGOLDVA",
  ).length;
}
function listaMegjelenit() {
  lista.replaceChildren();
  if (!hibajegyek.length) {
    const tr = document.createElement("tr"),
      td = document.createElement("td");
    td.colSpan = 6;
    td.className = "empty";
    td.textContent = "Még nincs bejelentett hibajegy.";
    tr.appendChild(td);
    lista.appendChild(tr);
    statisztikaFrissit();
    return;
  }
  hibajegyek.forEach((jegy) => {
    const tr = document.createElement("tr");
    const cell = (value, cls = "") => {
      const td = document.createElement("td");
      td.textContent = value;
      td.className = cls;
      return td;
    };
    const catCell = document.createElement("td"),
      cat = document.createElement("span");
    cat.className = "category";
    cat.textContent = jegy.kategoria;
    catCell.appendChild(cat);
    const stateCell = document.createElement("td"),
      state = document.createElement("span");
    state.className = `status status-${String(jegy.allapot).toLowerCase()}`;
    state.textContent = jegy.allapot === "UJ" ? "ÚJ" : jegy.allapot;
    stateCell.appendChild(state);
    const action = document.createElement("td"),
      next = kovetkezoAllapot(jegy.allapot);
    if (next) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "advance";
      btn.textContent = next === "FOLYAMATBAN" ? "Indítás →" : "Megoldás →";
      btn.addEventListener("click", () => allapotValtas(jegy.id, next, btn));
      action.appendChild(btn);
    } else action.textContent = "Lezárva";
    tr.append(
      cell("#" + jegy.id, "id"),
      cell(jegy.helyszin),
      catCell,
      cell(jegy.leiras),
      stateCell,
      action,
    );
    lista.appendChild(tr);
  });
  statisztikaFrissit();
}
async function hibajegyekBetoltese() {
  try {
    const response = await fetch(API_URL);
    if (!response.ok) throw new Error(`Lekérési hiba: ${response.status}`);
    hibajegyek = await response.json();
    listaMegjelenit();
    uzenetElrejt();
  } catch (error) {
    uzenetMutat(
      "Nem sikerült kapcsolódni a szerverhez. Ellenőrizd, hogy fut-e a Spring Boot alkalmazás.",
      "error",
    );
    if (!hibajegyek.length)
      lista.innerHTML =
        '<tr><td colspan="6" class="empty">A hibajegyek most nem tölthetők be.</td></tr>';
  }
}
form.addEventListener("submit", async (event) => {
  event.preventDefault();
  uzenetElrejt();
  const ujJegy = {
    helyszin: document.getElementById("helyszin").value.trim(),
    kategoria: document.getElementById("kategoria").value,
    leiras: leirasMezo.value.trim(),
  };
  kuldesGomb.disabled = true;
  kuldesGomb.textContent = "Mentés...";
  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(ujJegy),
    });
    const data = await response.json();
    if (!response.ok)
      throw new Error(data.message || `Mentési hiba: ${response.status}`);
    hibajegyek.push(data);
    listaMegjelenit();
    form.reset();
    document.getElementById("karakter-szam").textContent = "0 / 200";
    uzenetMutat(
      `A hibajegy sikeresen létrejött. Azonosító: #${data.id}`,
      "success",
    );
  } catch (error) {
    uzenetMutat(error.message || "Nem sikerült menteni a hibajegyet.", "error");
  } finally {
    kuldesGomb.disabled = false;
    kuldesGomb.textContent = "Hibajegy beküldése →";
  }
});
async function allapotValtas(id, allapot, button) {
  uzenetElrejt();
  button.disabled = true;
  try {
    const response = await fetch(`${API_URL}/${id}/allapot`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ allapot }),
    });
    const data = await response.json();
    if (!response.ok)
      throw new Error(data.message || `Módosítási hiba: ${response.status}`);
    const index = hibajegyek.findIndex((j) => j.id === id);
    if (index !== -1) hibajegyek[index] = data;
    listaMegjelenit();
    uzenetMutat(
      `A #${id} hibajegy állapota módosult: ${data.allapot}.`,
      "success",
    );
  } catch (error) {
    button.disabled = false;
    uzenetMutat(
      error.message || "Nem sikerült módosítani az állapotot.",
      "error",
    );
  }
}
document
  .getElementById("frissites-gomb")
  .addEventListener("click", hibajegyekBetoltese);
leirasMezo.addEventListener("input", () => {
  document.getElementById("karakter-szam").textContent =
    `${leirasMezo.value.length} / 200`;
});
hibajegyekBetoltese();
