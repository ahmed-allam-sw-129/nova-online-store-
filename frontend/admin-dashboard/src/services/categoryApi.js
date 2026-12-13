(function () {
    const client = window.Http || window.http;
    const toUi = (c) => ({ id: c.categoryId, name: c.name, imageUrl: c.imageUrl });
    const toReq = (c) => ({ name: String(c.name || "").trim(), imageUrl: c.imageUrl || null });

    const api = {
        async list() {
            const rows = await client.get("/admin/categories");
            return (Array.isArray(rows) ? rows : []).map(toUi);
        },
        async get(id) { return toUi(await client.get(`/admin/categories/${id}`)); },
        async create(c) { return toUi(await client.post("/admin/categories", toReq(c))); },
        async update(id, c) { return toUi(await client.put(`/admin/categories/${id}`, toReq(c))); },
        remove(id) { return client.delete(`/admin/categories/${id}`); },
    };
    window.categoryApi = api;
})();
