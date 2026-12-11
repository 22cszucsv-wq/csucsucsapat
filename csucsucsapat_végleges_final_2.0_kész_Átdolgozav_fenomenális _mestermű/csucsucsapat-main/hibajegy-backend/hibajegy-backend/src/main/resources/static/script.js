const API = "/api/hibajegyek";

const lista = document.getElementById("hibajegy-lista");
const form = document.getElementById("hibajegy-form");
const uzenet = document.getElementById("uzenet");
const leiras = document.getElementById("leiras");
const kuldesGomb = document.getElementById("kuldes-gomb");

// Üzenet megjelenítése
function uzenetMutat(szoveg, tipus = "success") {
    uzenet.textContent = szoveg;
    uzenet.className = "message " + tipus;
    uzenet.hidden = false;
}

// API válasz feldolgozása
async function keres(url, beallitas = {}) {
    const valasz = await fetch(url, beallitas);
    const adat = await valasz.json();

    if (!valasz.ok) {
        throw new Error(adat.message || "Hiba történt a kérés során.");
    }

    return adat;
}

// Hibajegyek lekérése és megjelenítése
async function hibajegyekBetoltese() {
    try {
        const hibajegyek = await keres(API);
        lista.innerHTML = "";

        hibajegyek.forEach(jegy => {
            const sor = document.createElement("tr");

            const adatok = [
                "#" + jegy.id,
                jegy.helyszin,
                jegy.kategoria,
                jegy.leiras
            ];

            adatok.forEach(szoveg => {
                const cella = document.createElement("td");
                cella.textContent = szoveg;
                sor.appendChild(cella);
            });

            // Állapot
            const allapotCella = document.createElement("td");
            const allapot = document.createElement("span");
            allapot.className = "status status-" + jegy.allapot.toLowerCase();
            allapot.textContent = jegy.allapot;
            allapotCella.appendChild(allapot);
            sor.appendChild(allapotCella);

            // Művelet
            const muveletCella = document.createElement("td");

            if (jegy.allapot !== "MEGOLDVA") {
                const gomb = document.createElement("button");
                gomb.type = "button";
                gomb.className = "advance";
                gomb.dataset.id = jegy.id;
                gomb.dataset.allapot =
                    jegy.allapot === "UJ" ? "FOLYAMATBAN" : "MEGOLDVA";
                gomb.textContent =
                    jegy.allapot === "UJ" ? "Indítás →" : "Megoldás →";
                muveletCella.appendChild(gomb);
            } else {
                muveletCella.textContent = "Lezárva";
            }

            sor.appendChild(muveletCella);
            lista.appendChild(sor);
        });

        if (hibajegyek.length === 0) {
            lista.innerHTML =
                '<tr><td colspan="6" class="empty">Még nincs bejelentett hibajegy.</td></tr>';
        }

        // Statisztikák
        document.getElementById("osszes-szam").textContent = hibajegyek.length;
        document.getElementById("uj-szam").textContent =
            hibajegyek.filter(j => j.allapot === "UJ").length;
        document.getElementById("folyamatban-szam").textContent =
            hibajegyek.filter(j => j.allapot === "FOLYAMATBAN").length;
        document.getElementById("megoldva-szam").textContent =
            hibajegyek.filter(j => j.allapot === "MEGOLDVA").length;

    } catch (hiba) {
        uzenetMutat(hiba.message, "error");
        lista.innerHTML =
            '<tr><td colspan="6" class="empty">A hibajegyek nem tölthetők be.</td></tr>';
    }
}

// Új hibajegy küldése
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const ujHibajegy = {
        helyszin: document.getElementById("helyszin").value.trim(),
        kategoria: document.getElementById("kategoria").value,
        leiras: leiras.value.trim()
    };

    kuldesGomb.disabled = true;

    try {
        const ujJegy = await keres(API, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(ujHibajegy)
        });

        uzenetMutat("Sikeres bejelentés! Azonosító: #" + ujJegy.id);
        form.reset();
        document.getElementById("karakter-szam").textContent = "0 / 200";
        hibajegyekBetoltese();

    } catch (hiba) {
        uzenetMutat(hiba.message, "error");
    }

    kuldesGomb.disabled = false;
});

// Állapotváltás gombjai
lista.addEventListener("click", async function(event) {
    const gomb = event.target;

    if (!gomb.classList.contains("advance")) return;

    gomb.disabled = true;

    try {
        await keres(API + "/" + gomb.dataset.id + "/allapot", {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ allapot: gomb.dataset.allapot })
        });

        uzenetMutat("A hibajegy állapota sikeresen módosult.");
        hibajegyekBetoltese();

    } catch (hiba) {
        uzenetMutat(hiba.message, "error");
        gomb.disabled = false;
    }
});

// Frissítés gomb
document.getElementById("frissites-gomb")
    .addEventListener("click", hibajegyekBetoltese);

// Karakterszámláló
leiras.addEventListener("input", function() {
    document.getElementById("karakter-szam").textContent =
        leiras.value.length + " / 200";
});

// Induláskor betöltjük az adatokat
hibajegyekBetoltese();
