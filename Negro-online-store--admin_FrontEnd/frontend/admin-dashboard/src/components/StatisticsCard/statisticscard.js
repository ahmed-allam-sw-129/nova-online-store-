const StatisticsCard = {
  html: (label, value, hint, ic) => `<div class="card stat"><div class="stat-top"><span>${label}</span>${icon(ic)}</div><strong>${value}</strong><small>${hint}</small></div>`,
};
