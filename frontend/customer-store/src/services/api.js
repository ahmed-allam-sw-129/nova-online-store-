const NovaAPI = (() => {
  const GATEWAY_API = "http://localhost:8080";
  const CUSTOMER_API = GATEWAY_API + "/api/customers";
  const PRODUCTS_API = GATEWAY_API + "/api/admin/products";
  const CATEGORIES_API = GATEWAY_API + "/api/admin/categories";
  const ORDERS_API = GATEWAY_API + "/api/orders";
  const PAYMENTS_API = GATEWAY_API + "/api/payments";

  const wait = (ms) => new Promise((r) => setTimeout(r, ms));
  let catalogLoaded = false;

  function authHeaders() {
    const headers = { "Content-Type": "application/json" };
    const token = localStorage.getItem("token");
    if (token) headers["Authorization"] = `Bearer ${token}`;
    return headers;
  }

  async function apiFetch(url, options = {}) {
    const res = await fetch(url, {
      ...options,
      headers: {
        ...authHeaders(),
        ...(options.headers || {})
      }
    });
    if (res.status === 204) return null;
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const firstFieldError = data && data.errors ? Object.values(data.errors)[0] : null;
      throw new Error(firstFieldError || (data && data.message) || `Request failed (${res.status})`);
    }
    return data;
  }

  function mapProduct(p) {
    const stock = Number(p.stockQuantity ?? p.stock ?? 0);
    return {
      id: p.productId ?? p.id,
      name: p.name,
      category: p.categoryName || p.category || "General",
      price: Number(p.price),
      oldPrice: p.oldPrice != null ? Number(p.oldPrice) : null,
      image: p.imageUrl || p.image || "src/assets/images/headphones.jpg",
      rating: 4.8,
      reviews: 24,
      badge: stock <= 0 ? "Sold out" : (p.badge || ""),
      stock,
      inStock: stock > 0 && p.isActive !== false,
      createdAt: p.createdAt || new Date().toISOString(),
      description: p.description || ""
    };
  }

  return {
    get baseURL() { return GATEWAY_API; },
    get connected() { return true; },

    products: {
      async list() {
        try {
          const rows = await apiFetch(`${PRODUCTS_API}?activeOnly=true`, { method: "GET" });
          const mapped = (Array.isArray(rows) ? rows : []).map(mapProduct);
          if (typeof PRODUCTS !== "undefined" && Array.isArray(PRODUCTS)) {
            PRODUCTS.splice(0, PRODUCTS.length, ...mapped);
            catalogLoaded = true;
            window.dispatchEvent(new CustomEvent("nova:products"));
          }
          return mapped;
        } catch (err) {
          console.warn("Falling back to local product seed:", err.message);
          return typeof PRODUCTS !== "undefined" ? PRODUCTS.map((p) => ({ ...p })) : [];
        }
      },
      isLoaded() { return catalogLoaded; }
    },

    categories: {
      async list() {
        try {
          return await apiFetch(CATEGORIES_API, { method: "GET" });
        } catch {
          return [];
        }
      }
    },

    contact: {
      async send() {
        await wait(400);
        return { simulated: true };
      }
    },

    orders: {
      async create(order) {
        if (!localStorage.getItem("token")) {
          throw new Error("Please log in first before placing an order.");
        }
        const payload = {
          addressId: order.addressId ?? 1,
          paymentMethod: order.paymentMethod ?? "card",
          items: (order.items || []).map((i) => ({
            productId: Number(i.productId ?? i.id),
            quantity: Number(i.quantity ?? i.qty)
          }))
        };
        return apiFetch(ORDERS_API, {
          method: "POST",
          body: JSON.stringify(payload)
        });
      },
      myOrders() {
        return apiFetch(`${ORDERS_API}/my-orders`, { method: "GET" });
      },
      getById(orderId) {
        return apiFetch(`${ORDERS_API}/${orderId}`, { method: "GET" });
      },
      cancel(orderId) {
        return apiFetch(`${ORDERS_API}/${orderId}/cancel`, { method: "PUT" });
      }
    },

    payments: {
      mine() {
        return apiFetch(`${PAYMENTS_API}/my-payments`, { method: "GET" });
      },
      async byOrder(orderId) {
        try {
          return await apiFetch(`${PAYMENTS_API}/order/${orderId}`, { method: "GET" });
        } catch {
          return [];
        }
      }
    },

    auth: {
      async login(credentials) {
        const data = await apiFetch(`${CUSTOMER_API}/login`, {
          method: "POST",
          body: JSON.stringify(credentials)
        });
        localStorage.setItem("token", data.token);
        localStorage.setItem("customer", JSON.stringify(data.customer));
        return data;
      },
      async register(details) {
        await apiFetch(CUSTOMER_API, {
          method: "POST",
          body: JSON.stringify(details)
        });
        return this.login({ email: details.email, password: details.password });
      },
      me() {
        return apiFetch(`${CUSTOMER_API}/me`, { method: "GET" });
      },
      async updateProfile(id, payload) {
        const updated = await apiFetch(`${CUSTOMER_API}/${id}`, {
          method: "PUT",
          body: JSON.stringify(payload)
        });
        localStorage.setItem("customer", JSON.stringify(updated));
        return updated;
      },
      changePassword(id, payload) {
        return apiFetch(`${CUSTOMER_API}/${id}/password`, {
          method: "PATCH",
          body: JSON.stringify(payload)
        });
      }
    }
  };
})();
