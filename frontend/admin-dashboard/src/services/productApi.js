(function () {
  const client = window.Http || window.http;
  const PLACEHOLDER = "https://placehold.co/400x400?text=Nova";
  const storefrontBase = () => ((window.APP_CONFIG && window.APP_CONFIG.STOREFRONT_URL) || "http://localhost:3000").replace(/\/+$/, "");

  const resolveImage = (url) => {
    if (!url) return PLACEHOLDER;
    if (/^https?:\/\//i.test(url)) return url;
    return `${storefrontBase()}/${String(url).replace(/^\/+/, "")}`;
  };

  const toStoredImage = (url) => {
    const raw = (url && String(url).trim()) || "";
    if (!raw) return PLACEHOLDER;
    const prefix = `${storefrontBase()}/`;
    return raw.startsWith(prefix) ? raw.slice(prefix.length) : raw;
  };

  const toUi = (p) => ({
    id: p.productId, name: p.name, category: p.categoryName, categoryId: p.categoryId,
    price: Number(p.price), oldPrice: p.oldPrice, stock: p.stockQuantity,
    image: resolveImage(p.imageUrl), description: p.description, badge: p.badge, isActive: p.isActive,
  });

  async function toReq(p) {
    const cats = await client.get("/admin/categories");
    const cat = cats.find((c) => c.name === p.category) || cats.find((c) => c.categoryId === p.categoryId);
    if (!cat) throw new Error("Please choose a valid category");
    return {
      categoryId: cat.categoryId,
      name: p.name,
      description: p.description || null,
      price: p.price,
      oldPrice: p.oldPrice || null,
      imageUrl: toStoredImage(p.image),
      badge: p.badge || null,
      stockQuantity: p.stock,
      isActive: p.isActive == null ? true : p.isActive,
    };
  }

  const api = {
    async list(params = {}) {
      const qs = new URLSearchParams(Object.fromEntries(Object.entries(params).filter(([, v]) => v != null))).toString();
      const rows = await client.get(`/admin/products${qs ? `?${qs}` : ""}`);
      return (Array.isArray(rows) ? rows : []).map(toUi);
    },
    async get(id) { return toUi(await client.get(`/admin/products/${id}`)); },
    async create(p) { return toUi(await client.post("/admin/products", await toReq(p))); },
    async update(id, p) { return toUi(await client.put(`/admin/products/${id}`, await toReq(p))); },
    remove(id) { return client.delete(`/admin/products/${id}`); },
  };
  window.productApi = api;
})();
