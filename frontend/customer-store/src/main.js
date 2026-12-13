const Nova = (() => {
  "use strict";
  document.documentElement.classList.add("js");

  const $ = (sel, root = document) => root.querySelector(sel);
  const $$ = (sel, root = document) => [...root.querySelectorAll(sel)];
  const money = (n) => "$" + Number(n).toFixed(2);
  const byId = (id) => PRODUCTS.find((p) => p.id === Number(id));
  const FREE_SHIPPING_FROM = 75;
  const FLAT_SHIPPING = 5;

  const ICONS = {
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
    cart: '<circle cx="9" cy="20" r="1.2"/><circle cx="18" cy="20" r="1.2"/><path d="M2.5 3.5h2.6l2.3 11.2a1.6 1.6 0 0 0 1.6 1.3h8.1a1.6 1.6 0 0 0 1.6-1.2L20.5 8H6"/>',
    user: '<circle cx="12" cy="8" r="3.6"/><path d="M5 20c.6-3.6 3.6-5.6 7-5.6s6.4 2 7 5.6"/>',
    arrow: '<path d="M5 12h14"/><path d="m13 6 6 6-6 6"/>',
    arrowUpRight: '<path d="M7 17 17 7"/><path d="M8 7h9v9"/>',
    truck: '<path d="M2 6h11v10H2z"/><path d="M13 9h4l3 3v4h-7"/><circle cx="6.5" cy="17.5" r="1.8"/><circle cx="16.5" cy="17.5" r="1.8"/>',
    shield: '<path d="M12 3 4.5 6v5.5c0 4.4 3 8 7.5 9.5 4.5-1.5 7.5-5.1 7.5-9.5V6z"/><path d="m8.8 12 2.4 2.4 4.2-4.6"/>',
    returns: '<path d="M3 12a9 9 0 1 0 3-6.7L3 8"/><path d="M3 3v5h5"/>',
    headset: '<path d="M4 15v-3a8 8 0 0 1 16 0v3"/><rect x="3" y="14" width="4" height="6" rx="1.5"/><rect x="17" y="14" width="4" height="6" rx="1.5"/>',
    x: '<path d="M6 6l12 12M18 6 6 18"/>',
    menu: '<path d="M4 7h16M4 12h16M4 17h16"/>',
    heart: '<path d="M12 20s-7.5-4.6-7.5-10A4.4 4.4 0 0 1 12 7.2 4.4 4.4 0 0 1 19.5 10c0 5.4-7.5 10-7.5 10z"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    minus: '<path d="M5 12h14"/>'
  };
  const icon = (name) => `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">${ICONS[name]}</svg>`;

  const store = {
    read(key, fallback) {
      try { const v = JSON.parse(localStorage.getItem(key)); return v ?? fallback; } catch { return fallback; }
    },
    write(key, value) { try { localStorage.setItem(key, JSON.stringify(value)); } catch {  } }
  };
  const emit = (name) => window.dispatchEvent(new CustomEvent(name));

  const cart = {
    items() {
      const raw = store.read("nova.cart", []);
      return Array.isArray(raw)
        ? raw.filter((i) => i && byId(i.id) && Number.isInteger(i.qty) && i.qty > 0)
        : [];
    },
    save(items) { store.write("nova.cart", items); emit("nova:cart"); },
    add(id, qty = 1) {
      const p = byId(id);
      if (!p || !p.inStock) return false;
      const items = this.items();
      const line = items.find((i) => i.id === p.id);
      if (line) line.qty = Math.min(99, line.qty + qty); else items.push({ id: p.id, qty });
      this.save(items);
      return true;
    },
    setQty(id, qty) {
      const items = this.items();
      const line = items.find((i) => i.id === Number(id));
      if (!line) return;
      line.qty = Math.max(1, Math.min(99, qty));
      this.save(items);
    },
    remove(id) { this.save(this.items().filter((i) => i.id !== Number(id))); },
    clear() { this.save([]); },
    count() { return this.items().reduce((n, i) => n + i.qty, 0); },
    totals() {
      const subtotal = this.items().reduce((s, i) => s + byId(i.id).price * i.qty, 0);
      const shipping = subtotal === 0 || subtotal >= FREE_SHIPPING_FROM ? 0 : FLAT_SHIPPING;
      return { subtotal, shipping, total: subtotal + shipping };
    }
  };

  const wishlist = {
    ids() { const r = store.read("nova.wishlist", []); return Array.isArray(r) ? r.filter((id) => byId(id)) : []; },
    has(id) { return this.ids().includes(Number(id)); },
    toggle(id) {
      id = Number(id);
      const ids = this.ids();
      const next = ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id];
      store.write("nova.wishlist", next);
      emit("nova:wishlist");
      return next.includes(id);
    }
  };

  function toast(message) {
    let region = $(".toast-region");
    if (!region) {
      region = document.createElement("div");
      region.className = "toast-region";
      region.setAttribute("role", "status");
      region.setAttribute("aria-live", "polite");
      document.body.appendChild(region);
    }
    const el = document.createElement("div");
    el.className = "toast";
    const text = document.createElement("span");
    text.textContent = message;
    const close = document.createElement("button");
    close.type = "button";
    close.setAttribute("aria-label", "Dismiss");
    close.innerHTML = icon("x");
    el.append(text, close);
    region.appendChild(el);
    while (region.children.length > 3) region.firstChild.remove();
    const dismiss = () => { el.classList.add("out"); setTimeout(() => el.remove(), 250); };
    close.addEventListener("click", dismiss);
    setTimeout(dismiss, 3200);
  }

  const modal = (() => {
    let overlay = null, lastFocus = null, closing = false;

    function close() {
      if (!overlay || closing) return;
      closing = true;
      const el = overlay;
      el.classList.remove("open");
      document.removeEventListener("keydown", onKey);
      setTimeout(() => {
        el.remove();
        if (overlay === el) overlay = null;
        closing = false;
        document.body.classList.remove("modal-open");
        lastFocus && lastFocus.focus && lastFocus.focus();
      }, 260);
    }
    function onKey(e) {
      if (e.key === "Escape") return close();
      if (e.key !== "Tab" || !overlay) return;
      const f = $$('button:not([disabled]), a[href], input, select, textarea', overlay).filter((n) => n.offsetParent !== null);
      if (!f.length) return;
      const first = f[0], last = f[f.length - 1];
      if (e.shiftKey && document.activeElement === first) { e.preventDefault(); last.focus(); }
      else if (!e.shiftKey && document.activeElement === last) { e.preventDefault(); first.focus(); }
    }

    function open({ title = "", body = "", actions = [], wide = false, bare = false } = {}) {
      if (overlay) { overlay.remove(); overlay = null; closing = false; }
      lastFocus = document.activeElement;
      overlay = document.createElement("div");
      overlay.className = "modal-overlay";
      const box = document.createElement("div");
      box.className = "modal" + (wide ? " wide" : "");
      box.setAttribute("role", "dialog");
      box.setAttribute("aria-modal", "true");
      if (title) { box.setAttribute("aria-label", title); }
      if (!bare) {
        const h = document.createElement("h2");
        h.textContent = title;
        box.appendChild(h);
      }
      const content = document.createElement("div");
      if (!bare) content.className = "modal-body";
      if (typeof body === "string") content.innerHTML = body; else content.appendChild(body);
      box.appendChild(content);
      if (actions.length) {
        const bar = document.createElement("div");
        bar.className = "modal-actions";
        actions.forEach((a) => {
          const b = document.createElement("button");
          b.type = "button";
          b.className = "btn btn-sm " + (a.variant === "primary" ? "btn-primary" : "btn-ghost");
          b.textContent = a.label;
          b.addEventListener("click", () => { a.onClick && a.onClick(b); if (!a.keepOpen) close(); });
          bar.appendChild(b);
        });
        box.appendChild(bar);
      }
      if (bare) {
        const x = document.createElement("button");
        x.type = "button"; x.className = "modal-close"; x.setAttribute("aria-label", "Close"); x.innerHTML = icon("x");
        x.addEventListener("click", close);
        box.style.position = "relative";
        box.appendChild(x);
      }
      overlay.appendChild(box);
      overlay.addEventListener("mousedown", (e) => { if (e.target === overlay) close(); });
      document.body.appendChild(overlay);
      document.body.classList.add("modal-open");
      document.addEventListener("keydown", onKey);
      requestAnimationFrame(() => requestAnimationFrame(() => overlay && overlay.classList.add("open")));
      const focusTarget = $(".btn-primary", box) || $("input", box) || $("button", box);
      setTimeout(() => focusTarget && focusTarget.focus(), 60);
      return { close, box };
    }
    return { open, close };
  })();

  function badgeHTML(p) {
    if (!p.badge) return "";
    return `<span class="badge${p.badge === "Sale" ? " badge-sale" : ""}">${p.badge}</span>`;
  }
  function productCard(p, i = 0) {
    const old = p.oldPrice ? `<s>${money(p.oldPrice)}</s>` : "";
    return `
      <article class="product-card" data-id="${p.id}" style="animation-delay:${Math.min(i, 8) * 45}ms">
        <div class="pc-media" data-open="${p.id}">
          <img src="${p.image}" alt="${p.name}" loading="lazy" width="290" height="258">
          ${badgeHTML(p)}
          <button class="pc-open" type="button" data-open="${p.id}" aria-label="View ${p.name}">${icon("arrow")}</button>
        </div>
        <div class="pc-meta"><span>${p.category}</span><span class="rating"><span class="star">★</span>${p.rating} (${p.reviews})</span></div>
        <h3 class="pc-name"><a href="#" data-open="${p.id}">${p.name}</a></h3>
        <div class="pc-foot">
          <div class="price"><strong>${money(p.price)}</strong>${old}</div>
          <button class="pc-cart" type="button" data-add="${p.id}" ${p.inStock ? "" : "disabled"} aria-label="${p.inStock ? "Add " + p.name + " to cart" : p.name + " is sold out"}">${icon("cart")}</button>
        </div>
      </article>`;
  }
  function renderGrid(el, list) {
    el.innerHTML = list.map(productCard).join("");
  }
  function addToCart(id, btn) {
    const p = byId(id);
    if (!p) return;
    if (!cart.add(p.id)) { toast(`${p.name} is sold out`); return; }
    toast(`${p.name} added to your cart`);
    if (btn && btn.classList.contains("pc-cart")) {
      btn.classList.add("added");
      setTimeout(() => btn.classList.remove("added"), 900);
    }
  }

  function bindProductGrid(el) {
    el.addEventListener("click", (e) => {
      const add = e.target.closest("[data-add]");
      if (add) { addToCart(add.dataset.add, add); return; }
      const open = e.target.closest("[data-open]");
      if (open) { e.preventDefault(); quickView(open.dataset.open); }
    });
  }

  function quickView(id) {
    const p = byId(id);
    if (!p) return;
    const wrap = document.createElement("div");
    const price = `<div class="price"><strong style="font-size:22px">${money(p.price)}</strong>${p.oldPrice ? `<s>${money(p.oldPrice)}</s>` : ""}</div>`;
    wrap.innerHTML = `
      <div class="qv">
        <div class="qv-media"><img src="${p.image}" alt="${p.name}"></div>
        <div class="qv-info">
          <span class="cat">${p.category}</span>
          <h2>${p.name}</h2>
          <span class="rating"><span class="star">★</span> ${p.rating} (${p.reviews} reviews)</span>
          ${price}
          <p class="desc">${p.description}</p>
          <span class="stock ${p.inStock ? "" : "out"}">${p.inStock ? "In stock" : "Sold out"}</span>
          <div class="qv-actions">
            <button type="button" class="btn btn-primary" data-qv-add ${p.inStock ? "" : "disabled"}>${p.inStock ? "Add to cart" : "Sold out"}</button>
            <button type="button" class="btn btn-ghost heart-btn ${wishlist.has(p.id) ? "active" : ""}" data-qv-wish aria-label="Toggle wishlist" aria-pressed="${wishlist.has(p.id)}">${icon("heart")}</button>
          </div>
        </div>
      </div>`;
    const m = modal.open({ title: p.name, body: wrap, wide: true, bare: true });
    $("[data-qv-add]", wrap).addEventListener("click", () => { addToCart(p.id); });
    const heart = $("[data-qv-wish]", wrap);
    heart.addEventListener("click", () => {
      const on = wishlist.toggle(p.id);
      heart.classList.toggle("active", on);
      heart.setAttribute("aria-pressed", on);
      toast(on ? `${p.name} saved to your wishlist` : `${p.name} removed from your wishlist`);
    });
    return m;
  }

  function wishlistModal() {
    const ids = wishlist.ids();
    const wrap = document.createElement("div");
    if (!ids.length) { wrap.textContent = "Nothing saved yet. Open a product and tap the heart to save it."; }
    else {
      wrap.className = "list-rows";
      ids.map(byId).forEach((p) => {
        const row = document.createElement("div");
        row.className = "list-row";
        row.innerHTML = `<img src="${p.image}" alt=""><div><strong>${p.name}</strong><span>${money(p.price)}</span></div>
          <div class="row-actions"><button class="btn btn-primary btn-sm" data-a="add" ${p.inStock ? "" : "disabled"}>Add</button><button class="btn btn-ghost btn-sm" data-a="rm">Remove</button></div>`;
        $('[data-a="add"]', row).addEventListener("click", () => addToCart(p.id));
        $('[data-a="rm"]', row).addEventListener("click", () => { wishlist.toggle(p.id); row.remove(); if (!wishlist.ids().length) modal.close(); });
        wrap.appendChild(row);
      });
    }
    modal.open({ title: "Your wishlist", body: wrap, actions: [{ label: "Close" }] });
  }

  function authModal(mode = "login") {
    const wrap = document.createElement("div");
    const isLogin = mode === "login";
    wrap.innerHTML = `
      <form class="auth-form" novalidate>
        ${isLogin ? "" : '<input class="input" name="name" type="text" placeholder="Full name" autocomplete="name" required>'}
        <input class="input" name="email" type="email" placeholder="Email" autocomplete="email" required>
        <input class="input" name="password" type="password" placeholder="Password" autocomplete="${isLogin ? "current-password" : "new-password"}" required>
        <button class="btn btn-primary btn-block" type="submit">${isLogin ? "Log in" : "Create account"}</button>
      </form>
      <div class="auth-msg" hidden></div>
      <p class="auth-switch">${isLogin ? "New to Nova?" : "Already have an account?"} <button type="button" data-switch>${isLogin ? "Sign up" : "Log in"}</button></p>`;
    modal.open({ title: isLogin ? "Welcome back" : "Create your account", body: wrap });
    const form = $("form", wrap), msg = $(".auth-msg", wrap);
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(form));
      if (!data.email || !data.password || (!isLogin && !data.name)) { msg.hidden = false; msg.textContent = "Please fill in every field."; return; }
      try {
        await (isLogin ? NovaAPI.auth.login(data) : NovaAPI.auth.register(data));
        location.reload();
      } catch (err) {
        msg.hidden = false;
        msg.textContent = err.code === "NOT_CONNECTED"
          ? "This frontend has no account backend yet, so sign-in isn't available. Connect NovaAPI.auth to enable it."
          : err.message;
      }
    });
    $("[data-switch]", wrap).addEventListener("click", () => authModal(isLogin ? "signup" : "login"));
  }
  function notice(title, text) { modal.open({ title, body: text, actions: [{ label: "Got it", variant: "primary" }] }); }

  const LOGO_MARK = `<svg class="logo-mark" viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="8" fill="#1d59f2"/><path d="M7.5 22v-8.5l4.2 4.7 4.2-4.7V22" fill="none" stroke="#fff" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/><path d="M23 9.5l1.1 3 3 1.1-3 1.1L23 17.7l-1.1-3-3-1.1 3-1.1z" fill="#fff"/></svg>`;

  function activeKey() {
    const page = document.body.dataset.page;
    if (page === "shop") {
      const q = new URLSearchParams(location.search);
      return q.get("view") === "categories" || q.get("category") ? "categories" : "products";
    }
    return page;
  }

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

  function authButtonsHTML() {
    let customer = null;
    try { customer = JSON.parse(localStorage.getItem("customer")); } catch (e) {}

    if (localStorage.getItem("token") && customer) {
      return `<button class="login-btn" id="my-orders-btn" type="button">My orders</button>
            <button class="login-btn" id="profile-btn" type="button">${icon("user")}<span>${esc(customer.name)}</span></button>
            <button class="signup-btn" id="logout-btn" type="button">Log out</button>`;
    }
    return `<button class="login-btn" id="login-btn" type="button">${icon("user")}<span>Log in</span></button>
            <button class="signup-btn" id="signup-btn" type="button">Sign up</button>`;
  }

  function headerHTML() {
    const links = [["home", "index.html", "Home"], ["products", "shop.html", "Products"], ["categories", "shop.html?view=categories", "Categories"], ["about", "about.html", "About"], ["contact", "contact.html", "Contact"]];
    const active = activeKey();
    return `
      <div class="topbar"><a href="shop.html"><span>A little more joy, delivered.</span><span>Free shipping on orders over $75 ${icon("arrowUpRight")}</span></a></div>
      <header class="site-header">
        <div class="container header-inner">
          <a class="logo" href="index.html" aria-label="Nova Store home">${LOGO_MARK}<span class="logo-word"><b>nova</b> store</span><sup>*</sup></a>
          <nav class="nav" id="main-nav" aria-label="Main">
            ${links.map(([k, href, label]) => `<a href="${href}" class="${k === active ? "active" : ""}" ${k === active ? 'aria-current="page"' : ""}>${label}</a>`).join("")}
          </nav>
          <div class="header-actions">
            <button class="icon-btn" id="search-toggle" type="button" aria-label="Search" aria-expanded="false">${icon("search")}</button>
            <button class="icon-btn" id="wishlist-btn" type="button" aria-label="Wishlist" hidden>${icon("heart")}<span class="badge-count" id="wish-count">0</span></button>
            <span class="header-divider"></span>
            <a class="icon-btn" href="cart.html" aria-label="Shopping cart">${icon("cart")}<span class="badge-count" id="cart-count" hidden>0</span></a>
            ${authButtonsHTML()}
            <button class="icon-btn menu-toggle" id="menu-toggle" type="button" aria-label="Menu" aria-expanded="false" aria-controls="main-nav">${icon("menu")}</button>
          </div>
        </div>
        <div class="search-panel" id="search-panel"><div class="container"><form id="search-form" role="search"><input type="search" id="search-input" placeholder="What are you looking for?" aria-label="Search products" autocomplete="off"><button class="btn btn-primary" type="submit">Search</button></form></div></div>
      </header>`;
  }

  function footerHTML() {
    return `
      <footer class="site-footer">
        <div class="container">
          <div class="footer-grid">
            <div class="footer-brand">
              <div class="f-logo"><b>nova</b>store<span>.</span></div>
              <p>Thoughtfully selected. Honestly priced.<br>A little better, every day.</p>
              <div class="socials">
                <a href="https://www.instagram.com" target="_blank" rel="noopener" aria-label="Instagram">ig</a>
                <a href="https://www.facebook.com" target="_blank" rel="noopener" aria-label="Facebook">f</a>
                <a href="https://www.linkedin.com" target="_blank" rel="noopener" aria-label="LinkedIn">in</a>
              </div>
            </div>
            <div class="footer-col"><h3>Explore</h3><ul>
              <li><a href="shop.html">Products</a></li><li><a href="shop.html?view=categories">Categories</a></li>
              <li><a href="about.html">About</a></li><li><a href="contact.html">Contact</a></li><li><a href="http://localhost:5173" target="_blank" rel="noopener">Admin</a></li></ul></div>
            <div class="footer-col"><h3>Your Nova</h3><ul>
              <li><a href="#" data-auth="login">My account</a></li><li><a href="#" data-notice="orders">My orders</a></li>
              <li><a href="cart.html">Shopping cart</a></li><li><a href="#" data-notice="admin">Admin workspace</a></li></ul></div>
            <div class="footer-col"><h3>Let’s stay in touch</h3><ul>
              <li><a href="mailto:hello@novastore.com">hello@novastore.com</a></li><li><a href="tel:+15550123456">+1 (555) 012-3456</a></li><li>Mon–Fri, 9am–6pm</li></ul></div>
          </div>
          <div class="footer-bottom"><span>© ${new Date().getFullYear()} Nova Store. All rights reserved.</span><span>Nova Online Store — Microservices Platform.</span></div>
        </div>
      </footer>`;
  }

  function updateBadges() {
    const n = cart.count(), badge = $("#cart-count");
    if (badge) {
      const changed = badge.textContent !== String(n);
      badge.textContent = n; badge.hidden = n === 0;
      if (changed && n > 0) { badge.classList.add("bump"); setTimeout(() => badge.classList.remove("bump"), 250); }
    }
    const w = wishlist.ids().length, wb = $("#wishlist-btn");
    if (wb) { wb.hidden = w === 0; $("#wish-count").textContent = w; }
  }

  function mountLayout() {
    const h = $("#site-header"), f = $("#site-footer");
    if (h) h.innerHTML = headerHTML();
    if (f) f.innerHTML = footerHTML();

    const menu = $("#menu-toggle"), nav = $("#main-nav");
    menu && menu.addEventListener("click", () => {
      const open = nav.classList.toggle("open");
      menu.setAttribute("aria-expanded", open);
    });
    const st = $("#search-toggle"), sp = $("#search-panel");
    st && st.addEventListener("click", () => {
      const open = sp.classList.toggle("open");
      st.setAttribute("aria-expanded", open);
      if (open) $("#search-input").focus();
    });
    const sf = $("#search-form");
    sf && sf.addEventListener("submit", (e) => {
      e.preventDefault();
      const q = $("#search-input").value.trim();
      location.href = "shop.html" + (q ? "?q=" + encodeURIComponent(q) : "");
    });
    $("#login-btn") && $("#login-btn").addEventListener("click", () => authModal("login"));
    $("#signup-btn") && $("#signup-btn").addEventListener("click", () => authModal("signup"));
    $("#my-orders-btn") && $("#my-orders-btn").addEventListener("click", openMyOrdersModal);
    $("#profile-btn") && $("#profile-btn").addEventListener("click", openProfileModal);
        $("#logout-btn") && $("#logout-btn").addEventListener("click", () => {
      localStorage.removeItem("token");
      localStorage.removeItem("customer");
      location.reload();
    });
    $("#wishlist-btn") && $("#wishlist-btn").addEventListener("click", wishlistModal);

    document.addEventListener("click", (e) => {
      const a = e.target.closest("[data-auth]");
      if (a) { e.preventDefault(); authModal(a.dataset.auth); return; }
      const n = e.target.closest("[data-notice]");
      if (n) {
        e.preventDefault();
        if (n.dataset.notice === "orders") { openMyOrdersModal(); }
        else window.open("http://localhost:5173", "_blank", "noopener");
        return;
      }

      const link = e.target.closest("a[href]");
      if (link && !e.defaultPrevented && !e.metaKey && !e.ctrlKey && !e.shiftKey && link.target !== "_blank") {
        const url = new URL(link.href, location.href);
        if (url.origin === location.origin && url.pathname !== location.pathname) {
          e.preventDefault();
          document.body.classList.add("is-leaving");
          setTimeout(() => { location.href = url.href; }, 150);
        }
      }
    });
    window.addEventListener("pageshow", () => document.body.classList.remove("is-leaving"));
    window.addEventListener("nova:cart", updateBadges);
    window.addEventListener("nova:wishlist", updateBadges);
    window.addEventListener("storage", updateBadges);
    updateBadges();
  }

  function initReveal() {
    const els = $$("[data-reveal]");
    if (!("IntersectionObserver" in window)) { els.forEach((e) => e.classList.add("in")); return; }
    const io = new IntersectionObserver((entries) => entries.forEach((en) => {
      if (en.isIntersecting) { en.target.classList.add("in"); io.unobserve(en.target); }
    }), { threshold: 0.08 });
    els.forEach((e) => io.observe(e));
  }

  async function openMyOrdersModal() {
    if (!localStorage.getItem("token")) {
      authModal("login");
      return;
    }
    const wrap = document.createElement("div");
    wrap.textContent = "Loading your orders and payments...";
    modal.open({ title: "My Orders & Payments", body: wrap, wide: true, actions: [{ label: "Close" }] });
    try {
      const [orders, payments] = await Promise.all([
        NovaAPI.orders.myOrders(),
        NovaAPI.payments.mine().catch(() => [])
      ]);
      const payByOrder = new Map();
      (Array.isArray(payments) ? payments : []).forEach((p) => {
        if (!payByOrder.has(p.orderId)) payByOrder.set(p.orderId, p);
      });

      const renderOrdersTab = () => {
        if (!orders || !orders.length) {
          return `<p class="pay-note">You haven't placed any orders yet.</p>`;
        }
        return `<div class="order-list">${orders.map((o) => {
          const canCancel = o.status === "pending" || o.status === "processing";
          const p = payByOrder.get(o.orderId);
          const payInfo = p
            ? `${esc(p.status)} · ${esc(String(p.method || "").replace(/_/g, " "))}${p.gatewayRef ? " · " + esc(p.gatewayRef) : ""}`
            : "No payment record";
          return `<div class="order-card" data-order-row="${o.orderId}">
            <div class="order-card-main">
              <div class="order-card-head"><strong>${esc(o.orderReference || ("ORD-" + o.orderId))}</strong><span class="status-pill">${esc(o.status)}</span></div>
              <div class="order-card-meta">Total: ${money(o.total)} · ${(o.items || []).map((i) => `${esc(i.productName)} ×${i.quantity}`).join(", ")}</div>
              <div class="order-card-meta">Payment: ${payInfo}</div>
            </div>
            <div class="row-actions">
              ${canCancel ? `<button class="btn btn-ghost btn-sm" data-cancel-order="${o.orderId}">Cancel</button>` : ""}
            </div>
          </div>`;
        }).join("")}</div>`;
      };

      const renderPaymentsTab = () => {
        if (!payments || !payments.length) {
          return `<p class="pay-note">No payments recorded yet.</p>`;
        }
        return `<div class="order-list">${payments.map((p) => `
          <div class="order-card">
            <div class="order-card-main">
              <div class="order-card-head"><strong>PAY-${p.paymentId}</strong><span class="status-pill">${esc(p.status)}</span></div>
              <div class="order-card-meta">Order #${p.orderId} · ${esc(String(p.method || "").replace(/_/g, " "))} · ${money(p.amount)}</div>
              <div class="order-card-meta">Ref: ${esc(p.gatewayRef || "Pay on delivery")}</div>
            </div>
          </div>`).join("")}</div>`;
      };

      wrap.innerHTML = `
        <div class="tab-bar">
          <button type="button" class="tab-btn active" data-tab="orders">Orders (${(orders || []).length})</button>
          <button type="button" class="tab-btn" data-tab="payments">Payments (${(payments || []).length})</button>
        </div>
        <div id="orders-tab-panel">${renderOrdersTab()}</div>`;

      const panel = wrap.querySelector("#orders-tab-panel");
      wrap.addEventListener("click", async (ev) => {
        const tabBtn = ev.target.closest("[data-tab]");
        if (tabBtn) {
          wrap.querySelectorAll(".tab-btn").forEach((b) => b.classList.toggle("active", b === tabBtn));
          panel.innerHTML = tabBtn.dataset.tab === "payments" ? renderPaymentsTab() : renderOrdersTab();
          return;
        }
        const btn = ev.target.closest("[data-cancel-order]");
        if (!btn) return;
        btn.disabled = true;
        try {
          await NovaAPI.orders.cancel(Number(btn.dataset.cancelOrder));
          toast("Order cancelled and stock restored");
          await NovaAPI.products.list();
          openMyOrdersModal();
        } catch (err) {
          toast(err.message);
          btn.disabled = false;
        }
      });
    } catch (err) {
      wrap.textContent = err.message;
    }
  }

  async function openProfileModal() {
    if (!localStorage.getItem("token")) {
      authModal("login");
      return;
    }
    const wrap = document.createElement("div");
    wrap.textContent = "Loading profile...";
    modal.open({ title: "My Profile", body: wrap, actions: [{ label: "Close" }] });
    try {
      const me = await NovaAPI.auth.me();
      wrap.innerHTML = `
        <form class="auth-form" id="profile-form" novalidate>
          <input class="input" name="name" type="text" placeholder="Full name" value="${esc(me.name)}" required>
          <input class="input" name="email" type="email" placeholder="Email" value="${esc(me.email)}" required>
          <input class="input" name="phone" type="tel" placeholder="Phone" value="${esc(me.phone || "")}">
          <button class="btn btn-primary btn-block" type="submit">Save Profile</button>
          <div class="auth-msg" id="prof-msg" hidden></div>
        </form>
        <hr class="modal-sep">
        <form class="auth-form" id="pass-form" novalidate>
          <input class="input" name="currentPassword" type="password" placeholder="Current password" required>
          <input class="input" name="newPassword" type="password" placeholder="New password (min 8 chars)" required>
          <button class="btn btn-ghost btn-block" type="submit">Change Password</button>
          <div class="auth-msg" id="pass-msg" hidden></div>
        </form>`;

      wrap.querySelector("#profile-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        const msg = wrap.querySelector("#prof-msg");
        const data = Object.fromEntries(new FormData(e.target));
        try {
          const updated = await NovaAPI.auth.updateProfile(me.id, data);
          msg.hidden = false;
          msg.textContent = "Profile updated.";
          const span = $("#profile-btn span");
          if (span) span.textContent = updated.name;
        } catch (err) {
          msg.hidden = false;
          msg.textContent = err.message;
        }
      });

      wrap.querySelector("#pass-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        const msg = wrap.querySelector("#pass-msg");
        const data = Object.fromEntries(new FormData(e.target));
        try {
          await NovaAPI.auth.changePassword(me.id, data);
          msg.hidden = false;
          msg.textContent = "Password changed successfully.";
          e.target.reset();
        } catch (err) {
          msg.hidden = false;
          msg.textContent = err.message;
        }
      });
    } catch (err) {
      wrap.textContent = err.message;
    }
  }

  async function initHome() {
    const cats = $("#category-grid");
    if (cats) {
      cats.innerHTML = CATEGORIES.map((c) => `
        <a class="category-card" href="shop.html?category=${encodeURIComponent(c.id)}" style="background:${c.bg}">
          <div class="cc-text"><div><strong>${c.id}</strong><small>${c.count} products</small></div>${icon("arrowUpRight")}</div>
          <div class="cc-img"><img src="${c.image}" alt="" loading="lazy"></div>
        </a>`).join("");
    }
    const list = await NovaAPI.products.list();
    updateBadges();
    const featured = $("#featured-grid"), more = $("#more-grid");
    if (featured) { renderGrid(featured, list.slice(0, 4)); bindProductGrid(featured); }
    if (more) { renderGrid(more, list.slice(4, 8)); bindProductGrid(more); }
    const card = $("#hero-card");
    card && card.addEventListener("click", () => quickView((list[0] && list[0].id) || 1));
  }

  document.addEventListener("DOMContentLoaded", () => {
    mountLayout();
    initReveal();
    if (document.body.dataset.page === "home") initHome();
    else if (typeof NovaAPI !== "undefined" && document.body.dataset.page !== "shop") {
      NovaAPI.products.list().then(updateBadges);
    }
  });

  return { $, $$, money, byId, icon, cart, wishlist, toast, modal, productCard, renderGrid, bindProductGrid, quickView, addToCart, openMyOrdersModal, FREE_SHIPPING_FROM, FLAT_SHIPPING };
})();
