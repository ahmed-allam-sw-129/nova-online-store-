/* Demo session starts signed in, as in the design. */
const Auth = {
  user: () => JSON.parse(sessionStorage.getItem("nova_admin_user") || "null") || { name: "Nova Admin", initials: "AD" },
  async login(creds) { sessionStorage.setItem("nova_admin_user", JSON.stringify(await authApi.login(creds))); },
};
