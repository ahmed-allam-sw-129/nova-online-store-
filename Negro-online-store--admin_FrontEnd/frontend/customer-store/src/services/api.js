const NovaAPI = (() => {
  const state = { baseURL: null };
  const wait = (ms) => new Promise((r) => setTimeout(r, ms));

  const CUSTOMER_API = "http://localhost:8081/api/customers";

  const GATEWAY_API = "http://localhost:8080";
  const ORDERS_API = GATEWAY_API + "/api/orders";
  const PAYMENTS_API = GATEWAY_API + "/api/payments";

  function getOrderHeaders(role = "customer") {
    let userId = "1";
    try {
      const saved = JSON.parse(localStorage.getItem("customer") || "null");
      if (saved && (saved.customerId || saved.id)) {
        userId = String(saved.customerId || saved.id);
      }
    } catch (_) {}

    const headers = {
      "Content-Type": "application/json",
      "X-User-Id": userId,
      "X-User-Role": role
    };
    const token = localStorage.getItem("token");
    if (token) headers["Authorization"] = `Bearer ${token}`;
    return headers;
  }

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

  async function orderRequest(path, options = {}, role = "customer") {
    const res = await fetch(ORDERS_API + path, {
      ...options,
      headers: {
        ...getOrderHeaders(role),
        ...(options.headers || {})
      }
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const firstFieldError = data.errors ? Object.values(data.errors)[0] : null;
      throw new Error(firstFieldError || data.message || `Request failed (${res.status})`);
    }
    return data;
  }

  async function paymentRequest(path, options = {}) {
    const res = await fetch(PAYMENTS_API + path, {
      ...options,
      headers: {
        ...getOrderHeaders("customer"),
        ...(options.headers || {})
      }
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
        const payload = {
          addressId: order.addressId ?? 3,
          paymentMethod: order.paymentMethod ?? "card",
          items: (order.items || []).map((i) => ({
            productId: Number(i.productId ?? i.id),
            quantity: Number(i.quantity ?? i.qty)
          }))
        };
        return orderRequest("", {
          method: "POST",
          body: JSON.stringify(payload)
        });
      },
      async myOrders() {
        return orderRequest("/my-orders", { method: "GET" });
      },
      async getById(orderId) {
        return orderRequest(`/${orderId}`, { method: "GET" });
      },
      async cancel(orderId) {
        return orderRequest(`/${orderId}/cancel`, { method: "PUT" });
      }
    },
    payments: {

      async mine() {
        return paymentRequest("/my-payments", { method: "GET" });
      },

      async byOrder(orderId) {
        try {
          return await paymentRequest(`/order/${orderId}`, { method: "GET" });
        } catch (err) {
          return [];
        }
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