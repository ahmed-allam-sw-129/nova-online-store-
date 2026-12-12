const customerApi = Http.crud("/customers", seedCustomers);
const authApi = {

  login: (creds) => (Http.connected ? Http.api("/auth/login", { method: "POST", body: creds }) : Promise.resolve({ name: "Nova Admin", initials: "AD" })),
};
