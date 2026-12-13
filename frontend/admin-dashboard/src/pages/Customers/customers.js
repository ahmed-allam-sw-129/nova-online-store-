(async () => {
  await Store.load();
  const page = Layout.mount("Customers", "customers");
  const columns = [
    { key: "name", label: "Name" },
    { key: "email", label: "Email" },
    { key: "phone", label: "Phone", render: (c) => esc(c.phone || "Not provided") },
    { key: "active", label: "Status", render: (c) => `<span class="badge">${c.active === false ? "Inactive" : "Active"}</span>` },
    { key: "registered", label: "Registered", render: (c) => fdate(c.registered) },
    { key: "act", label: "", render: (c) => `<button class="link" data-id="${c.id}">View information</button>` },
  ];
  const draw = () => {
    page.innerHTML = `<h1>Customers</h1>${DataTable.html({ columns, rows: Store.d.customers, empty: "No customers yet." })}`;
  };
  draw();
  page.onclick = (e) => {
    const c = Store.d.customers.find((x) => String(x.id) === e.target.dataset.id);
    if (!c) return;
    const toggleBtn = c.active !== false
      ? `<button class="btn" id="deact">Deactivate</button>`
      : `<button class="btn" id="act">Activate</button>`;
    Modal.open(esc(c.name), `<dl class="info"><dt>Email</dt><dd>${esc(c.email)}</dd><dt>Phone</dt><dd>${esc(c.phone || "Not provided")}</dd>
      <dt>Status</dt><dd>${c.active === false ? "Inactive" : "Active"}</dd>
      <dt>Registered</dt><dd>${fdate(c.registered)}</dd><dt>Orders</dt><dd>${Store.d.orders.filter((o) => o.customer === c.name).length}</dd></dl>
      <div class="actions">${toggleBtn}<button class="btn" id="close">Close</button></div>`, (m) => {
      m.querySelector("#close").onclick = Modal.close.bind(Modal);
      const deact = m.querySelector("#deact");
      if (deact) {
        deact.onclick = async () => {
          deact.disabled = true;
          try {
            await customerApi.deactivate(c.id);
            Store.d.customers = await customerApi.list();
            Store.persist();
            Modal.close();
            draw();
          } catch (err) {
            alert(err.message);
            deact.disabled = false;
          }
        };
      }
      const act = m.querySelector("#act");
      if (act) {
        act.onclick = async () => {
          act.disabled = true;
          try {
            await customerApi.activate(c.id);
            Store.d.customers = await customerApi.list();
            Store.persist();
            Modal.close();
            draw();
          } catch (err) {
            alert(err.message);
            act.disabled = false;
          }
        };
      }
    });
  };
})();
