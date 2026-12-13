(async () => {
  await Store.load();
  const page = Layout.mount("Payments", "payments");
  const columns = [
    { key: "id", label: "Payment ID", render: (p) => `PAY-${p.id}` },
    { key: "orderId", label: "Order ID" },
    { key: "amount", label: "Amount", render: (p) => money(p.amount) },
    { key: "method", label: "Method" },
    { key: "date", label: "Date", render: (p) => fdate(p.date) },
    { key: "status", label: "Status", render: (p) => `<span class="badge">${esc(p.status)}</span>` },
    { key: "action", label: "Action", render: (p) => p.status === "PAID"
        ? `<button class="btn" data-refund="${p.id}">Refund</button>` : "" },
  ];
  const draw = () => {
    page.querySelector("#tbl").innerHTML = DataTable.html({ columns, rows: Store.d.payments, empty: "No payments yet. Place an order from the store to see transactions." });
  };
  page.innerHTML = `<h1>Payments</h1><div id="tbl"></div>`;
  draw();
  page.querySelector("#tbl").addEventListener("click", async (e) => {
    const btn = e.target.closest("button[data-refund]");
    if (!btn) return;
    if (!confirm("Refund this payment? The order will be cancelled and stock restored.")) return;
    btn.disabled = true;
    try {
      await paymentApi.refund(Number(btn.dataset.refund));
      Store.d.payments = await paymentApi.list();
      Store.d.orders = await orderApi.list();
      Store.persist();
      draw();
    } catch (err) {
      alert(err.message);
      btn.disabled = false;
    }
  });
})();
