const customerApi = Http.crud("/customers", seedCustomers);
const authApi = {
  // No backend: opens the prototype workspace. With one: POST /auth/login.
  login: (creds) => (Http.connected ? Http.api("/auth/login", { method: "POST", body: creds }) : Promise.resolve({ name: "Nova Admin", initials: "AD" })),
};
