/* Nova Store — shop / categories page. */
(() => {
  "use strict";
  const { $, renderGrid, bindProductGrid } = Nova;
  const grid = $("#product-grid");
  if (!grid) return;

  const els = {
    q: $("#f-search"), cat: $("#f-category"), min: $("#f-min"), max: $("#f-max"),
    stock: $("#f-stock"), sort: $("#f-sort"), reset: $("#f-reset"),
    count: $("#result-count"), crumb: $("#crumb-current"),
    panel: $("#filters"), toggle: $("#filters-toggle")
  };
  let catalogue = [];

  /* ---- State <-> URL ---- */
  function readURL() {
    const p = new URLSearchParams(location.search);
    els.q.value = p.get("q") || "";
    const c = p.get("category");
    els.cat.value = CATEGORIES.some((x) => x.id === c) ? c : "all";
    els.min.value = p.get("min") || "";
    els.max.value = p.get("max") || "";
    els.stock.checked = p.get("stock") === "1";
    els.sort.value = ["featured", "price-asc", "price-desc", "newest"].includes(p.get("sort")) ? p.get("sort") : "featured";
    els.crumb.textContent = p.get("view") === "categories" || p.get("category") ? "Categories" : "Shop all";
  }
  function writeURL() {
    const p = new URLSearchParams(location.search);
    const set = (k, v, empty) => (v === empty ? p.delete(k) : p.set(k, v));
    set("q", els.q.value.trim(), "");
    set("category", els.cat.value, "all");
    set("min", els.min.value, "");
    set("max", els.max.value, "");
    set("stock", els.stock.checked ? "1" : "", "");
    set("sort", els.sort.value, "featured");
    const qs = p.toString();
    history.replaceState(null, "", location.pathname + (qs ? "?" + qs : ""));
  }

  /* ---- Filtering + sorting ---- */
  function apply() {
    const q = els.q.value.trim().toLowerCase();
    const min = els.min.value === "" ? -Infinity : Number(els.min.value);
    const max = els.max.value === "" ? Infinity : Number(els.max.value);
    let list = catalogue.filter((p) =>
      (!q || p.name.toLowerCase().includes(q)) &&
      (els.cat.value === "all" || p.category === els.cat.value) &&
      p.price >= min && p.price <= max &&
      (!els.stock.checked || p.inStock));

    const sorters = {
      "price-asc": (a, b) => a.price - b.price,
      "price-desc": (a, b) => b.price - a.price,
      newest: (a, b) => new Date(b.createdAt) - new Date(a.createdAt),
      featured: (a, b) => a.id - b.id
    };
    list = list.slice().sort(sorters[els.sort.value]);

    els.count.textContent = `${list.length} ${list.length === 1 ? "product" : "products"}`;
    if (!list.length) {
      grid.innerHTML = `<div class="empty"><h3>No products match your filters</h3><p>Try a different search or widen the price range.</p><button class="btn btn-ghost btn-sm" type="button" id="empty-reset">Reset filters</button></div>`;
    } else {
      renderGrid(grid, list);
    }
    writeURL();
  }

  function resetFilters() {
    els.q.value = ""; els.cat.value = "all"; els.min.value = ""; els.max.value = "";
    els.stock.checked = false; els.sort.value = "featured";
    apply();
  }

  function skeleton() {
    grid.innerHTML = Array.from({ length: 6 }, () =>
      `<div class="product-card skeleton" aria-hidden="true"><div class="pc-media"></div><div class="sk-line"></div><div class="sk-line short"></div></div>`).join("");
  }

  /* ---- Wire up ---- */
  els.cat.innerHTML = '<option value="all">All</option>' + CATEGORIES.map((c) => `<option value="${c.id}">${c.id}</option>`).join("");
  let timer;
  const debounced = () => { clearTimeout(timer); timer = setTimeout(apply, 120); };
  els.q.addEventListener("input", debounced);
  els.min.addEventListener("input", debounced);
  els.max.addEventListener("input", debounced);
  [els.cat, els.stock, els.sort].forEach((el) => el.addEventListener("change", apply));
  els.reset.addEventListener("click", resetFilters);
  grid.addEventListener("click", (e) => { if (e.target.id === "empty-reset") resetFilters(); });
  els.toggle.addEventListener("click", () => {
    const open = els.panel.classList.toggle("open");
    els.toggle.setAttribute("aria-expanded", open);
  });
  bindProductGrid(grid);

  readURL();
  skeleton();
  NovaAPI.products.list()
    .then((list) => { catalogue = list; apply(); })
    .catch(() => {
      grid.innerHTML = `<div class="empty"><h3>We couldn't load the products</h3><p>Please check your connection and try again.</p><button class="btn btn-ghost btn-sm" onclick="location.reload()">Reload</button></div>`;
    });
})();
