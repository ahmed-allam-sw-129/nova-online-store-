const customerApi = {
  async list() {
    const customers = await Http.get("/customers");
    return (Array.isArray(customers) ? customers : []).map((c) => ({
      ...c,
      registered: c.createdAt,
    }));
  },
  deactivate(id) {
    return Http.delete(`/customers/${id}`);
  },
  activate(id) {
    return Http.patch(`/customers/${id}/activate`);
  },
};

const authApi = {
  login: (creds) => Http.api("/auth/login", { method: "POST", body: creds, useAdminPrefix: true }),
};
