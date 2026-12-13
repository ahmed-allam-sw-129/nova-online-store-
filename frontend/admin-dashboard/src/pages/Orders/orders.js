(async () => {
  await Store.load();
  const page = Layout.mount("Orders", "orders");
  const statuses = ["All", "Pending", "Paid", "Shipped", "Delivered", "Cancelled"];
  const statusOptions = [
    { value: "pending", label: "Pending" },
    { value: "processing", label: "Paid (Processing)" },
    { value: "shipped", label: "Shipped" },
    { value: "delivered", label: "Delivered" },
    { value: "cancelled", label: "Cancelled" },
  ];

  const columns = [
    ...orderColumns,
    {
      key: "action",
      label: "Update Status",
      render: (o) => `
        <select class="field" data-order-id="${o.dbId}" style="min-width:150px;padding:4px 8px;">
          ${statusOptions
            .map((opt) => `<option value="${opt.value}" ${o.rawStatus === opt.value ? "selected" : ""}>${opt.label}</option>`)
            .join("")}
        </select>`,
    },
  ];

  page.innerHTML = `<h1>Orders</h1><div class="inline"><input class="field" id="q" placeholder="Search order reference…">
    <select class="field" id="s">${statuses.map((s) => `<option>${s}</option>`).join("")}</select></div><div id="tbl"></div>`;

  const draw = () => {
    const q = page.querySelector("#q").value.toLowerCase(), s = page.querySelector("#s").value;
    const rows = Store.d.orders.filter((o) => String(o.id).toLowerCase().includes(q) && (s === "All" || o.status === s));
    page.querySelector("#tbl").innerHTML = DataTable.html({ columns, rows, empty: "No orders yet. Prototype orders appear here after checkout." });
  };

  page.querySelector("#tbl").addEventListener("change", async (e) => {
    const sel = e.target.closest("select[data-order-id]");
    if (!sel) return;
    const orderId = Number(sel.dataset.orderId);
    const newStatus = sel.value;
    sel.disabled = true;
    try {
      const existing = Store.d.orders.find((o) => o.dbId === orderId) || null;
      const updated = await orderApi.updateStatus(orderId, newStatus, existing);
      Store.d.orders = Store.d.orders.map((o) => (o.dbId === orderId ? updated : o));
      Store.persist();
      draw();
    } catch (err) {
      alert(err.message);
      draw();
    }
  });

  page.querySelector("#q").oninput = draw;
  page.querySelector("#s").onchange = draw;
  draw();
})();
