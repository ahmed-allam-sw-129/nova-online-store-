/* columns: [{key,label,render?(row) -> html}] */
const DataTable = {
  html: ({ columns, rows, empty, cls = "" }) => `<div class="card table-card ${cls}"><table>
    <thead><tr>${columns.map((c) => `<th>${c.label}</th>`).join("")}</tr></thead>
    <tbody>${rows.map((r) => `<tr>${columns.map((c) => `<td>${c.render ? c.render(r) : esc(r[c.key])}</td>`).join("")}</tr>`).join("") || `<tr><td class="empty" colspan="${columns.length}">${empty}</td></tr>`}</tbody></table></div>`,
};
