/* Sidebar + navbar shell. Returns the <main> element each page fills in. */
const Layout = {
  mount(active, crumb) {
    document.getElementById("app").innerHTML = `<div class="app">${Sidebar.html(active)}<div class="main">${Navbar.html(crumb)}<main class="page" id="page"></main></div></div>`;
    return document.getElementById("page");
  },
};
