(function () {
  const client = window.Http || window.http;
  const PLACEHOLDER = "https://placehold.co/400x400?text=Nova";

  /* backend -> shape the pages expect */
  const toUi = (p) => ({
    id: p.productId, name: p.name, category: p.categoryName, categoryId: p.categoryId,
    price: Number(p.price), oldPrice: p.oldPrice, stock: p.stockQuantity,
    image: p.imageUrl, description: p.description, badge: p.badge, isActive: p.isActive,
  });

  /* page form -> backend ProductRequest (category is sent by name, so look up its id) */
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
      imageUrl: (p.image && String(p.image).trim()) || PLACEHOLDER,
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