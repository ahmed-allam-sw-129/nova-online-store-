/* Shared data for every page. Without a backend it lives in sessionStorage ("changes last this session only"). */
const Store = {
  d: { products: [], categories: [], orders: [], payments: [], customers: [] },
  async load() {
    const c = sessionStorage.getItem("nova_admin_data");
    if (c && !Http.connected) { this.d = JSON.parse(c); return; }

    const safe = (promise) => promise.catch(() => []);
    const [products, categories, orders, payments, customers] = await Promise.all([
      safe(productApi.list()),
      safe(categoryApi.list()),
      safe(orderApi.list()),
      safe(paymentApi.list()),
      safe(customerApi.list()),
    ]);

    this.d = {
      products: Array.isArray(products) ? products : (products?.content || []),
      categories: Array.isArray(categories) ? categories : (categories?.content || []),
      orders: Array.isArray(orders) ? orders : [],
      payments: Array.isArray(payments) ? payments : [],
      customers: Array.isArray(customers) ? customers : [],
    };
    this.persist();
  },
  persist() { sessionStorage.setItem("nova_admin_data", JSON.stringify(this.d)); },
  async save(key, api, item) {
    const isNew = !item.id, n = isNew ? { ...item, id: Date.now() } : item;
    const m = { ...n, ...(isNew ? await api.create(n) : await api.update(n.id, n)) };
    this.d[key] = isNew ? [...this.d[key], m] : this.d[key].map((x) => (x.id === n.id ? m : x));
    this.persist();
  },
  async del(key, api, id) { await api.remove(id); this.d[key] = this.d[key].filter((x) => x.id !== id); this.persist(); },
  saveProduct(p) { return this.save("products", productApi, p); },
  deleteProduct(id) { return this.del("products", productApi, id); },
  addCategory(name) { return this.save("categories", categoryApi, { name }); },
  deleteCategory(id) { return this.del("categories", categoryApi, id); },
  async renameCategory(c, name) {
    await this.save("categories", categoryApi, { ...c, name });
    this.d.products = this.d.products.map((p) => (p.category === c.name ? { ...p, category: name } : p));
    this.persist();
  },
};