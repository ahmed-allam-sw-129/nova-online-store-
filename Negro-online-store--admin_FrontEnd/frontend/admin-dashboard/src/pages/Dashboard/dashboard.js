(async () => {
  await Store.load();
  const page = Layout.mount("Overview", "Overview");
  const { products, orders, customers } = Store.d;
  const paid = orders.filter((o) => o.payment === "Paid");
  const days = Array.from({ length: 7 }, (_, i) => {
    const d = new Date(); d.setDate(d.getDate() - 6 + i);
    return { label: d.toLocaleDateString("en-US", { weekday: "short" }), value: paid.filter((o) => new Date(o.date).toDateString() === d.toDateString()).reduce((s, o) => s + o.total, 0) };
  });
  const low = products.filter((p) => p.stock <= 10);
  const hint = "Current demo session";
  page.innerHTML = `<h1 class="hello">A good day to grow.</h1><p class="sub">Here’s what’s happening at Nova Store today.</p>
  <section class="stats">
    ${StatisticsCard.html("Total sales", money(paid.reduce((s, o) => s + o.total, 0)), hint, "shield")}
    ${StatisticsCard.html("Total orders", orders.length, hint, "cart")}
    ${StatisticsCard.html("Total products", products.length, hint, "bag")}
    ${StatisticsCard.html("Total customers", customers.length, hint, "user")}
  </section>
  <section class="split">
    <div class="card pad"><h2>Sales overview</h2><p class="sub">Successful orders, last 7 days</p>${SalesChart.html(days)}</div>
    <div class="card pad"><h2>Low stock alerts</h2>${low.map((p) => `<a href="products.html" class="alert"><img src="${esc(p.image)}" alt=""><div><div>${esc(p.name)}</div><small class="bad-text">${p.stock ? p.stock + " remaining" : "Out of stock"}</small></div><span>↗</span></a>`).join("")}</div>
  </section>
  <div class="row-head"><h2>Recent orders</h2><a href="orders.html" class="link">View all →</a></div>
  ${DataTable.html({ columns: orderColumns, rows: orders.slice(0, 5), empty: "No orders yet. Prototype orders appear here after checkout." })}`;
})();
