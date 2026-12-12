(async () => {
  await Store.load();
  const page = Layout.mount("Orders", "orders");
  const statuses = ["All", "Pending", "Paid", "Shipped", "Delivered", "Cancelled"];
  page.innerHTML = `<h1>Orders</h1><div class="inline"><input class="field" id="q" placeholder="Search order reference…">
    <select class="field" id="s">${statuses.map((s) => `<option>${s}</option>`).join("")}</select></div><div id="tbl"></div>`;
  const draw = () => {
    const q = page.querySelector("#q").value.toLowerCase(), s = page.querySelector("#s").value;
    const rows = Store.d.orders.filter((o) => String(o.id).toLowerCase().includes(q) && (s === "All" || o.status === s));
    page.querySelector("#tbl").innerHTML = DataTable.html({ columns: orderColumns, rows, empty: "No orders yet. Prototype orders appear here after checkout." });
  };
  page.querySelector("#q").oninput = draw;
  page.querySelector("#s").onchange = draw;
  draw();
})();
