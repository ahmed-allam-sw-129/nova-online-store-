/* Nova Store — API integration points.
 *
 * Everything that would need a server lives here, separate from UI logic.
 * Set NovaAPI.baseURL (e.g. "https://api.example.com") and replace the
 * `notConnected` branches with real fetch() calls to go live.
 *
 * With no baseURL:
 *   - products.list()  → resolves the local catalogue
 *   - contact.send()   → resolves a SIMULATED receipt (nothing is sent)
 *   - orders.create()  → resolves a SIMULATED order (no payment, nothing stored)
 *   - auth.*           → rejects with NOT_CONNECTED (no fake sign-in)
 */
const NovaAPI = (() => {
  const state = { baseURL: null };
  const wait = (ms) => new Promise((r) => setTimeout(r, ms));
  const notConnected = (what) =>
    Object.assign(new Error(`${what} needs a backend, and none is connected.`), { code: "NOT_CONNECTED" });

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
        if (state.baseURL) return request("/auth/login", { method: "POST", body: JSON.stringify(credentials) });
        throw notConnected("Signing in");
      },
      async register(details) {
        if (state.baseURL) return request("/auth/register", { method: "POST", body: JSON.stringify(details) });
        throw notConnected("Creating an account");
      }
    }
  };
})();
