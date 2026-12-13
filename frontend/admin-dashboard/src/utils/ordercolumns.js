const orderColumns = [
  { key: "id", label: "Order ID" }, { key: "customer", label: "Customer" },
  { key: "date", label: "Date", render: (o) => fdate(o.date) },
  { key: "total", label: "Total", render: (o) => money(o.total) },
  { key: "payment", label: "Payment" },
  { key: "status", label: "Status", render: (o) => `<span class="badge">${esc(o.status)}</span>` },
];
