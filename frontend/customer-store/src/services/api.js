/* Nova Store — API integration points.
 *
 * Everything that would need a server lives here, separate from UI logic.
 * auth.* is connected to the customer-service backend (port 8081).
 * products, contact and orders still use the local simulation until
 * the other services are ready.
 */
const NovaAPI = (() => {
  const state = { baseURL: null };
  const wait = (ms) => new Promise((r) => setTimeout(r, ms));
  const notConnected = (what) =>
    Object.assign(new Error(`${what} needs a backend, and none is connected.`), { code: "NOT_CONNECTED" });

  const CUSTOMER_API = "http://localhost:8081/api/customers";

  async function authRequest(path, body) {
    const res = await fetch(CUSTOMER_API + path, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const firstFieldError = data.errors ? Object.values(data.errors)[0] : null;
      throw new Error(firstFieldError || data.message || `Request failed (${res.status})`);
    }
    return data;
  }

  async function request(path, options = {}) {
    const res = await fetch(state.baseURL + path, {
      headers: { "Content-Type": "application/json" },
      ...options
    });
    if (!res.ok) throw new Error(`Request failed (${res.status})`);
    return res.json();
  }

  return {
    get baseURL() { return state.baseURL; },
    set baseURL(v) { state.baseURL = v; },
    get connected() { return Boolean(state.baseURL); },

    products: {
      async list() {
        if (state.baseURL) return request("/products");
        await wait(280);
        return PRODUCTS.map((p) => ({ ...p }));
      }
    },
    contact: {
      async send(payload) {
        if (state.baseURL) return request("/contact", { method: "POST", body: JSON.stringify(payload) });
        await wait(700);
        return { simulated: true };
      }
    },
    orders: {
      async create(order) {
        if (state.baseURL) return request("/orders", { method: "POST", body: JSON.stringify(order) });
        await wait(700);
        return { simulated: true, id: "NOVA-" + Math.floor(100000 + Math.random() * 900000) };
      }
    },
    auth: {
      async login(credentials) {
        const data = await authRequest("/login", credentials);
        localStorage.setItem("token", data.token);
        localStorage.setItem("customer", JSON.stringify(data.customer));
        return data;
      },
      async register(details) {
        await authRequest("", details);
        return this.login({ email: details.email, password: details.password });
      }
    }
  };
})();