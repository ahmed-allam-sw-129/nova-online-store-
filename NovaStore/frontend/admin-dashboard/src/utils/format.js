const money = (n) => `$${Number(n || 0).toFixed(2)}`;
const fdate = (d) => new Date(d).toLocaleDateString("en-GB");
const plural = (n, w) => `${n} ${w}${n === 1 ? "" : "s"}`;
const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
