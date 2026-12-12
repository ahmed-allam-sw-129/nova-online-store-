const Navbar = {
  html: (crumb) => { const u = Auth.user(); return `<header class="navbar"><span class="crumb">Workspace / ${crumb}</span><span class="who"><b>${esc(u.initials)}</b>${esc(u.name)}</span></header>`; },
};
