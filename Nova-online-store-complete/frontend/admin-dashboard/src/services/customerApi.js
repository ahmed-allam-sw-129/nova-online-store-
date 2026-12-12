const customerApi = {
  async list() {
    const [customers, extras] = await Promise.all([Http.get("/admin/customers"), Http.get("/admin/extras")]);
    return customers.map((c) => ({ ...c, registered: (extras.customers || {})[c.id] }));
  },
};
const authApi = {
  /* POST /api/admin/auth/login -> { token, name, email, role, ... } */
  login: (creds) => Http.api("/auth/login", { method: "POST", body: creds, useAdminPrefix: true }),
};