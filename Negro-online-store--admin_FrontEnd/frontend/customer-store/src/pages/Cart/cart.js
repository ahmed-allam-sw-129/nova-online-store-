(() => {
  "use strict";
  const { $, money, byId, icon, cart, modal, toast } = Nova;
  const root = $("#cart-root");
  if (!root) return;

  function render() {
    const items = cart.items();
    if (!items.length) {
      root.innerHTML = `
        <div class="cart-empty">
          <div class="ce-icon">${icon("cart")}</div>
          <h2>Your cart is empty</h2>
          <p>Nothing here yet. Browse the collection and add something you like.</p>
          <a class="btn btn-primary" href="shop.html">Start shopping ${icon("arrow")}</a>
        </div>`;
      $("#cart-count-title").textContent = "";
      return;
    }
    $("#cart-count-title").textContent = `(${items.length})`;
    const t = cart.totals();
    root.innerHTML = `
      <div class="cart-layout">
        <div>
          <div id="cart-list">${items.map(rowHTML).join("")}</div>
          <div class="cart-actions"><a class="btn btn-ghost btn-sm" href="shop.html">← Continue shopping</a></div>
        </div>
        <aside class="summary" aria-label="Order summary">
          <h2>Order summary</h2>
          <div class="sum-row"><span>Subtotal</span><span id="sum-sub">${money(t.subtotal)}</span></div>
          <div class="sum-row"><span>Shipping</span><span id="sum-ship">${t.shipping === 0 ? "Free" : money(t.shipping)}</span></div>
          <div class="sum-row total"><span>Total</span><span id="sum-total">${money(t.total)}</span></div>
          <button class="btn btn-primary btn-block" id="checkout-btn" type="button">Proceed to checkout ${icon("arrow")}</button>
          <small>Secure, simulated checkout</small>
        </aside>
      </div>`;
  }

  function rowHTML(i) {
    const p = byId(i.id);
    return `
      <div class="cart-item" data-id="${p.id}">
        <img class="ci-thumb" src="${p.image}" alt="${p.name}">
        <div>
          <a class="ci-name" href="shop.html?q=${encodeURIComponent(p.name)}">${p.name}</a>
          <div class="ci-price">${money(p.price)}</div>
          <button class="ci-remove" type="button" data-remove="${p.id}">Remove</button>
        </div>
        <div class="qty" role="group" aria-label="Quantity for ${p.name}">
          <button type="button" data-dec="${p.id}" aria-label="Decrease quantity">${icon("minus")}</button>
          <output aria-live="polite">${i.qty}</output>
          <button type="button" data-inc="${p.id}" aria-label="Increase quantity">${icon("plus")}</button>
        </div>
        <div class="ci-total">${money(p.price * i.qty)}</div>
      </div>`;
  }

  function refreshNumbers() {
    const t = cart.totals();
    cart.items().forEach((i) => {
      const row = $(`.cart-item[data-id="${i.id}"]`);
      if (!row) return;
      $("output", row).textContent = i.qty;
      $(".ci-total", row).textContent = money(byId(i.id).price * i.qty);
    });
    $("#sum-sub").textContent = money(t.subtotal);
    $("#sum-ship").textContent = t.shipping === 0 ? "Free" : money(t.shipping);
    $("#sum-total").textContent = money(t.total);
  }

  function confirmRemove(id) {
    const p = byId(id);
    modal.open({
      title: "Remove this item?",
      body: `${p.name} will be removed from your cart.`,
      actions: [
        { label: "Close" },
        { label: "Confirm", variant: "primary", onClick: () => {
            const row = $(`.cart-item[data-id="${p.id}"]`);
            const done = () => { cart.remove(p.id); render(); };
            if (row) { row.classList.add("leaving"); setTimeout(done, 230); } else done();
        } }
      ]
    });
  }

  function checkout() {
    const t = cart.totals();
    const lines = cart.items().map((i) => `<div><span>${byId(i.id).name} × ${i.qty}</span><span>${money(byId(i.id).price * i.qty)}</span></div>`).join("");
    const body = document.createElement("div");
    body.innerHTML = `
      <label class="pay-method">Payment method
        <select id="pay-method">
          <option value="card">Credit / debit card</option>
          <option value="cash_on_delivery">Cash on delivery</option>
          <option value="wallet">Wallet</option>
        </select>
      </label>
      <div class="order-lines">${lines}
        <div><span>Shipping</span><span>${t.shipping === 0 ? "Free" : money(t.shipping)}</span></div>
        <div class="t"><span>Total</span><span>${money(t.total)}</span></div></div>`;
    modal.open({
      title: "Review your order",
      body,
      actions: [
        { label: "Back" },
        { label: "Place order", variant: "primary", keepOpen: true, onClick: async (btn) => {
            btn.disabled = true; btn.classList.add("is-loading");
            try {
              const method = body.querySelector("#pay-method").value;
              const order = await NovaAPI.orders.create({ items: cart.items(), totals: t, paymentMethod: method });
              modal.close();
              cart.clear(); render();
              const note = method === "cash_on_delivery" ? " Pay when it arrives." : " Payment received.";
              toast(`Order ${order.orderReference || order.orderId || ""} placed successfully!${note}`.replace("  ", " "));
            } catch (err) {
              btn.disabled = false; btn.classList.remove("is-loading");
              toast(err.message);
            }
        } }
      ]
    });
  }

  root.addEventListener("click", (e) => {
    const t = e.target.closest("button");
    if (!t) return;
    if (t.dataset.remove) return confirmRemove(t.dataset.remove);
    if (t.dataset.inc || t.dataset.dec) {
      const id = Number(t.dataset.inc || t.dataset.dec);
      const line = cart.items().find((i) => i.id === id);
      if (!line) return;
      if (t.dataset.dec && line.qty === 1) return confirmRemove(id);
      cart.setQty(id, line.qty + (t.dataset.inc ? 1 : -1));
      refreshNumbers();
      return;
    }
    if (t.id === "checkout-btn") checkout();
  });

  window.addEventListener("storage", render);
  render();
})();
