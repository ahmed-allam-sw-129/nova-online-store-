const Navbar = {
  html: (crumb) => { const u = Auth.user(); return `<header class="navbar"><span class="crumb">Workspace / ${crumb}</span><span class="who"><b>${esc(u.initials)}</b>${esc(u.name)}<button class="link" style="margin-left:12px" onclick="Auth.logout()">Logout</button></span></header>`; },
};
