(async () => {
  await Store.load();
  const page = Layout.mount("Categories", "categories");
  const find = (id) => Store.d.categories.find((c) => String(c.id) === id);
  function draw() {
    const { categories, products } = Store.d;
    page.innerHTML = `<h1>Categories</h1>
      <form class="inline" id="add"><input class="field" name="name" placeholder="New category name"><button class="btn">Add category</button></form>
      <div class="card list">${categories.map((c) => `<div class="item"><div><b>${esc(c.name)}</b><small>${plural(products.filter((p) => p.category === c.name).length, "product")}</small></div>
        <div><button class="btn ghost sm" data-edit="${c.id}">Edit</button><button class="link danger" data-del="${c.id}">Delete</button></div></div>`).join("")}</div>`;
    page.querySelector("#add").onsubmit = async (e) => {
      e.preventDefault();
      const name = e.target.name.value.trim();
      if (!name) return;
      try {
        await Store.addCategory(name);
        draw();
      } catch (err) {
        alert(err.message);
      }
    };
    page.querySelector(".list").onclick = async (e) => {
      const ed = e.target.dataset.edit, de = e.target.dataset.del;
      if (ed) rename(find(ed));
      if (de && confirm(`Delete “${find(de).name}”?`)) {
        try {
          await Store.deleteCategory(find(de).id);
          draw();
        } catch (err) {
          alert(err.message);
        }
      }
    };
  }
  function rename(c) {
    Modal.open("Edit category", `<form id="f"><label>Name<input class="field" name="name" value="${esc(c.name)}"></label>
      <div class="actions"><button type="button" class="btn ghost" id="cancel">Cancel</button><button class="btn">Save</button></div></form>`, (m) => {
      m.querySelector("[name=name]").focus();
      m.querySelector("#cancel").onclick = Modal.close.bind(Modal);
      m.querySelector("#f").onsubmit = async (e) => {
        e.preventDefault();
        const name = e.target.name.value.trim();
        try {
          if (name) await Store.renameCategory(c, name);
          Modal.close(); draw();
        } catch (err) {
          alert(err.message);
        }
      };
    });
  }
  draw();
})();
