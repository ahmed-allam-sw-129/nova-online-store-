(async () => {
  await Store.load();
  const page = Layout.mount("Payments", "payments");
  const columns = [
    { key: "id", label: "Payment ID" }, { key: "orderId", label: "Order ID" },
    { key: "amount", label: "Amount", render: (p) => money(p.amount) }, { key: "method", label: "Method" },
    { key: "date", label: "Date", render: (p) => fdate(p.date) },
    { key: "status", label: "Status", render: (p) => `<span class="badge">${esc(p.status)}</span>` },
  ];
  page.innerHTML = `<h1>Payments</h1>${DataTable.html({ columns, rows: Store.d.payments, empty: "No payments yet. Complete a simulated checkout to see transactions." })}`;
})();
