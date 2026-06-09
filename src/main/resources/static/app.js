const revealObserver = new IntersectionObserver((entries) => {
  for (const entry of entries) {
    if (entry.isIntersecting) entry.target.classList.add("visible");
  }
}, { threshold: 0.16 });

document.querySelectorAll(".reveal").forEach((el) => revealObserver.observe(el));

const menuButton = document.querySelector("[data-menu-button]");
const nav = document.querySelector("[data-nav]");
menuButton?.addEventListener("click", () => nav?.classList.toggle("open"));

const favoritesKey = "f1-hof-java-favorites";
const readFavorites = () => JSON.parse(localStorage.getItem(favoritesKey) || "[]");
const writeFavorites = (ids) => localStorage.setItem(favoritesKey, JSON.stringify(ids));

function syncFavorites() {
  const ids = readFavorites();
  document.querySelectorAll("[data-favorite]").forEach((button) => {
    const active = ids.includes(button.dataset.favorite);
    button.classList.toggle("active", active);
    button.textContent = active ? "Saved" : "Save";
  });
}

document.addEventListener("click", async (event) => {
  const favorite = event.target.closest("[data-favorite]");
  if (favorite) {
    event.preventDefault();
    const ids = new Set(readFavorites());
    ids.has(favorite.dataset.favorite) ? ids.delete(favorite.dataset.favorite) : ids.add(favorite.dataset.favorite);
    writeFavorites([...ids]);
    syncFavorites();
  }

  const modalButton = event.target.closest("[data-open-modal]");
  if (modalButton) {
    const card = modalButton.closest(".card");
    const modal = document.querySelector("[data-modal]");
    const body = document.querySelector("[data-modal-body]");
    body.innerHTML = `
      <img src="${card.dataset.image}" alt="${card.dataset.name}">
      <div class="modal-body">
        <p class="eyebrow">${card.dataset.category} / ${card.dataset.era}</p>
        <h2>${card.dataset.name}</h2>
        <p class="section-copy">${card.dataset.bio}</p>
      </div>`;
    modal.showModal();
  }

  const close = event.target.closest("[data-close]");
  if (close) close.closest("dialog").close();

  const del = event.target.closest("[data-delete]");
  if (del && confirm("Delete this profile from the mock database?")) {
    await fetch(`/api/legends/${del.dataset.delete}`, { method: "DELETE" });
    location.reload();
  }
});

const search = document.querySelector("[data-search]");
const category = document.querySelector("[data-category]");
const sort = document.querySelector("[data-sort]");
const grid = document.querySelector("[data-legend-grid]");

function filterCards() {
  if (!grid) return;
  const term = (search?.value || "").toLowerCase();
  const selected = category?.value || "All";
  const cards = [...grid.querySelectorAll(".card")];
  cards.sort((a, b) => (a.dataset[sort?.value || "name"] || "").localeCompare(b.dataset[sort?.value || "name"] || ""));
  cards.forEach((card) => {
    const matchesText = `${card.dataset.name} ${card.dataset.summary}`.toLowerCase().includes(term);
    const matchesCategory = selected === "All" || card.dataset.category === selected;
    card.style.display = matchesText && matchesCategory ? "" : "none";
    grid.appendChild(card);
  });
}

[search, category, sort].forEach((input) => input?.addEventListener("input", filterCards));
syncFavorites();
