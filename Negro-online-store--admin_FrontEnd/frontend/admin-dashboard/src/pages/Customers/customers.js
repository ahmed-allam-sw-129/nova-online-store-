(async () => {
  await Store.load();
  const page = Layout.mount("Customers", "customers");
  const columns = [
    { key: "name", label: "Name" }, { key: "email", label: "Email" },
    { key: "phone", label: "Phone", render: (c) => esc(c.phone || "Not provided") },
    { key: "registered", label: "Registered", render: (c) => fdate(c.registered) },
    { key: "act", label: "", render: (c) => `<button class="link" data-id="${c.id}">View information</button>` },
  ];
  page.innerHTML = `<h1>Customers</h1>${DataTable.html({ columns, rows: Store.d.customers, empty: "No customers yet." })}`;
  page.onclick = (e) => {
    const c = Store.d.customers.find((x) => String(x.id) === e.target.dataset.id);
    if (!c) return;
    Modal.open(esc(c.name), `<dl class="info"><dt>Email</dt><dd>${esc(c.email)}</dd><dt>Phone</dt><dd>${esc(c.phone || "Not provided")}</dd>
      <dt>Registered</dt><dd>${fdate(c.registered)}</dd><dt>Orders</dt><dd>${Store.d.orders.filter((o) => o.customer === c.name).length}</dd></dl>
      <div class="actions"><button class="btn" id="close">Close</button></div>`, (m) => { m.querySelector("#close").onclick = Modal.close.bind(Modal); });
  };
})();
