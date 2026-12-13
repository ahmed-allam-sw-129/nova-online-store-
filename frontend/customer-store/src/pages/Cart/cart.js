(() => {
  "use strict";
  const { $, money, byId, icon, cart, modal, toast, openMyOrdersModal } = Nova;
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
          <small>Processed through Nova Payment Service</small>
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

  function paymentFieldsHTML(method) {
    if (method === "card") {
      return `
        <div class="pay-fields">
          <input class="input" id="card-holder" type="text" placeholder="Cardholder name" value="Nova Customer" required>
          <input class="input" id="card-number" type="text" placeholder="Card number" value="4242 4242 4242 4242" required>
          <div class="pay-row">
            <input class="input" id="card-exp" type="text" placeholder="MM/YY" value="12/28" required>
            <input class="input" id="card-cvv" type="text" placeholder="CVV" value="123" required>
          </div>
        </div>`;
    }
    if (method === "wallet") {
      return `
        <div class="pay-fields">
          <input class="input" id="wallet-number" type="tel" placeholder="Wallet phone / account" value="+201001234567" required>
        </div>`;
    }
    return `<p class="pay-note">Your order will be created as <strong>pending</strong> and payment stays <strong>PENDING</strong> until delivery.</p>`;
  }

  function validatePaymentFields(body, method) {
    if (method === "card") {
      const holder = body.querySelector("#card-holder").value.trim();
      const num = body.querySelector("#card-number").value.replace(/\s+/g, "");
      const exp = body.querySelector("#card-exp").value.trim();
      const cvv = body.querySelector("#card-cvv").value.trim();
      if (!holder || num.length < 12 || !exp || cvv.length < 3) {
        return "Please enter valid card details.";
      }
    } else if (method === "wallet") {
      const wallet = body.querySelector("#wallet-number").value.trim();
      if (!wallet) return "Please enter your wallet number.";
    }
    return "";
  }

  function showReceipt(order, payment) {
    const p = payment || {};
    const status = p.status || (order.status === "pending" ? "PENDING" : "PAID");
    const methodLabel = String(p.method || "CARD").replace(/_/g, " ");
    const wrap = document.createElement("div");
    wrap.innerHTML = `
      <div class="receipt-grid">
        <div><span>Order Reference</span><strong>${order.orderReference || ("ORD-" + order.orderId)}</strong></div>
        <div><span>Order Status</span><strong><span class="status-pill">${order.status}</span></strong></div>
        <div><span>Payment ID</span><strong>${p.paymentId ? "PAY-" + p.paymentId : "-"}</strong></div>
        <div><span>Payment Status</span><strong><span class="status-pill">${status}</span></strong></div>
        <div><span>Payment Method</span><strong>${methodLabel}</strong></div>
        <div><span>Gateway Reference</span><strong>${p.gatewayRef || "Pay on delivery"}</strong></div>
        <div><span>Amount Charged</span><strong>${money(p.amount ?? order.total)}</strong></div>
      </div>`;
    modal.open({
      title: "Payment Receipt",
      body: wrap,
      actions: [
        { label: "Continue shopping" },
        { label: "View My Orders & Payments", variant: "primary", keepOpen: true, onClick: () => openMyOrdersModal() }
      ]
    });
  }

  function checkout() {
    if (!localStorage.getItem("token")) {
      toast("Please log in first to place your order.");
      const loginBtn = document.getElementById("login-btn");
      if (loginBtn) loginBtn.click();
      return;
    }
    const t = cart.totals();
    const lines = cart.items().map((i) => `<div><span>${byId(i.id).name} × ${i.qty}</span><span>${money(byId(i.id).price * i.qty)}</span></div>`).join("");
    const body = document.createElement("div");
    body.innerHTML = `
      <label class="pay-method">Payment method
        <select id="pay-method">
          <option value="card">Credit / debit card</option>
          <option value="wallet">Wallet</option>
          <option value="cash_on_delivery">Cash on delivery</option>
        </select>
      </label>
      <div id="pay-details">${paymentFieldsHTML("card")}</div>
      <div class="pay-err auth-msg" id="pay-err" hidden></div>
      <div class="order-lines">${lines}
        <div><span>Shipping</span><span>${t.shipping === 0 ? "Free" : money(t.shipping)}</span></div>
        <div class="t"><span>Total</span><span>${money(t.total)}</span></div></div>`;

    const sel = body.querySelector("#pay-method");
    const detailsEl = body.querySelector("#pay-details");
    const errEl = body.querySelector("#pay-err");

    const m = modal.open({
      title: "Checkout & Payment",
      body,
      actions: [
        { label: "Back" },
        { label: "Pay & Place Order", variant: "primary", keepOpen: true, onClick: async (btn) => {
            const method = sel.value;
            const validationErr = validatePaymentFields(body, method);
            if (validationErr) {
              errEl.hidden = false;
              errEl.textContent = validationErr;
              return;
            }
            errEl.hidden = true;
            btn.disabled = true; btn.classList.add("is-loading");
            try {
              const order = await NovaAPI.orders.create({ items: cart.items(), totals: t, paymentMethod: method });
              const payments = await NovaAPI.payments.byOrder(order.orderId);
              const payment = Array.isArray(payments) && payments.length ? payments[0] : null;
              cart.clear(); render();
              await NovaAPI.products.list();
              showReceipt(order, payment);
            } catch (err) {
              btn.disabled = false; btn.classList.remove("is-loading");
              errEl.hidden = false;
              errEl.textContent = err.message;
            }
        } }
      ]
    });

    const submitBtn = m.box.querySelector(".modal-actions .btn-primary");
    sel.addEventListener("change", () => {
      detailsEl.innerHTML = paymentFieldsHTML(sel.value);
      errEl.hidden = true;
      if (submitBtn) {
        submitBtn.textContent = sel.value === "cash_on_delivery" ? "Place Order (COD)" : "Pay & Place Order";
      }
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
  window.addEventListener("nova:products", render);
  render();
})();
