/* Real admin session: token comes from POST /api/admin/auth/login and is sent by http.js */
const Auth = {
  TOKEN_KEY: "nova_admin_token",
  token: () => localStorage.getItem("nova_admin_token") || "",
  isLoggedIn() { return !!this.token(); },
  user() {
    const u = JSON.parse(sessionStorage.getItem("nova_admin_user") || "null");
    if (!u) return { name: "Admin", initials: "AD" };
    const initials = u.initials || String(u.name || "AD").split(/\s+/).map((w) => w[0]).join("").slice(0, 2).toUpperCase();
    return { ...u, initials };
  },
  async login(creds) {
    const res = await authApi.login(creds);
    if (!res || !res.token) throw new Error("Login failed: no token returned");
    localStorage.setItem("nova_admin_token", res.token);
    sessionStorage.setItem("nova_admin_user", JSON.stringify(res));
  },
  logout() {
    localStorage.removeItem("nova_admin_token");
    sessionStorage.removeItem("nova_admin_user");
    sessionStorage.removeItem("nova_admin_data");
    location.href = "login.html";
  },
  /* Redirect to the login page when there is no token (every page except login.html). */
  guard() {
    const onLogin = location.pathname.endsWith("login.html");
    if (!onLogin && !this.isLoggedIn()) location.replace("login.html");
  },
};
Auth.guard();