const Icons = {
  grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  bag: '<path d="M6 8h12l-1 12H7L6 8zM9 8a3 3 0 0 1 6 0"/>',
  cart: '<path d="M3 4h2l2.4 11h10l2-8H7M9 20h.01M17 20h.01"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.5-6 8-6s8 2 8 6"/>',
  shield: '<path d="M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6l8-3zM9 12l2 2 4-4"/>',
  arrow: '<path d="M5 12h14M13 6l6 6-6 6"/>',
};
const icon = (n) => `<svg class="icon" viewBox="0 0 24 24">${Icons[n]}</svg>`;
const Sidebar = {
  html: (active) => `<aside class="sidebar"><div class="logo">nova<span>store.</span><em>Admin</em></div><nav>
    ${ROUTES.map((r) => `<a class="nav${r.label === active ? " active" : ""}" href="${r.href}">${icon(r.icon)}${r.label}</a>`).join("")}
    <a class="nav back" href="${(window.APP_CONFIG && window.APP_CONFIG.STOREFRONT_URL) || "http://localhost:3000"}">${icon("arrow")}Back to storefront</a></nav>
    <p class="note">Prototype workspace. Changes last this session only.</p></aside>`,
};