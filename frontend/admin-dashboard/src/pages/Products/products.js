(async () => {
  await Store.load();
  const page = Layout.mount("Products", "products");
  let q = "";
  const columns = [
    { key: "name", label: "Product", render: (p) => `<span class="prod"><img src="${esc(p.image)}" alt="">${esc(p.name)}</span>` },
    { key: "category", label: "Category", render: (p) => esc(p.category) },
    { key: "price", label: "Price", render: (p) => money(p.price) },
    { key: "stock", label: "Stock" },
    { key: "av", label: "Availability", render: (p) => `<span class="badge ${p.stock ? "ok" : "bad"}">${p.stock ? "In stock" : "Out of stock"}</span>` },
    { key: "act", label: "Actions", render: (p) => `<button class="link" data-edit="${p.id}">Edit</button><button class="link danger" data-del="${p.id}">Delete</button>` },
  ];
  const find = (id) => Store.d.products.find((p) => String(p.id) === id);

  function table() {
    const rows = Store.d.products.filter((p) => p.name.toLowerCase().includes(q.toLowerCase()));
    page.querySelector("#tbl").innerHTML = DataTable.html({ columns, rows, empty: "No products found.", cls: "products" });
  }
  function draw() {
    page.innerHTML = `<div class="head"><div><h1>Products</h1><p class="sub">${plural(Store.d.products.length, "product")} in your catalog</p></div><button class="btn big" id="add">+ Add product</button></div>
      <input class="field search" id="q" placeholder="Search products…" value="${esc(q)}"><div id="tbl"></div>`;
    page.querySelector("#q").oninput = (e) => { q = e.target.value; table(); };
    page.querySelector("#add").onclick = () => form();
    page.querySelector("#tbl").onclick = async (e) => {
      const ed = e.target.dataset.edit, de = e.target.dataset.del;
      if (ed) form(find(ed));
      if (de && confirm(`Delete “${find(de).name}”?`)) {
        try { await Store.deleteProduct(find(de).id); draw(); }
        catch (err) { alert(err.message); }
      }
    };
    table();
  }
  function form(p = { name: "", category: Store.d.categories[0]?.name || "", price: "", stock: "", image: "" }) {
    Modal.open(p.id ? "Edit product" : "Add product", `<form id="f">
      <label>Name<input class="field" name="name" required value="${esc(p.name)}"></label>
      <label>Category<select class="field" name="category">${Store.d.categories.map((c) => `<option${c.name === p.category ? " selected" : ""}>${esc(c.name)}</option>`).join("")}</select></label>
      <div class="two"><label>Price ($)<input class="field" name="price" type="number" min="0" step="0.01" required value="${p.price}"></label>
      <label>Stock<input class="field" name="stock" type="number" min="0" step="1" required value="${p.stock}"></label></div>
      <label>Image URL (optional)<input class="field" name="image" value="${esc(p.image)}"></label>
      <div class="actions"><button type="button" class="btn ghost" id="cancel">Cancel</button><button class="btn">Save</button></div></form>`, (m) => {
      m.querySelector("#cancel").onclick = Modal.close.bind(Modal);
      m.querySelector("#f").onsubmit = async (e) => {
        e.preventDefault();
        const f = Object.fromEntries(new FormData(e.target));
        try {
          await Store.saveProduct({ ...p, ...f, price: +f.price, stock: +f.stock });
          Modal.close(); draw();
        } catch (err) {
          alert(err.message);
        }
      };
    });
  }
  draw();
})();
