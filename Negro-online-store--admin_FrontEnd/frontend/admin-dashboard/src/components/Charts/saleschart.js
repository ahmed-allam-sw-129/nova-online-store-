const SalesChart = {
  html(data) {
    const max = Math.max(...data.map((d) => d.value), 1);
    return `<div class="chart">${data.map((d) => `<div class="col"><div class="plot"><span class="val">${money(d.value)}</span><i style="height:${Math.max(3, (d.value / max) * 100)}%"></i></div><span class="day">${d.label}</span></div>`).join("")}</div>`;
  },
};
