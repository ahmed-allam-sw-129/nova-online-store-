const Modal = {
  el: null,
  open(title, body, onMount) {
    this.close();
    const o = document.createElement("div");
    o.className = "overlay";
    o.innerHTML = `<div class="modal"><h3>${title}</h3>${body}</div>`;
    o.addEventListener("mousedown", (e) => { if (e.target === o) Modal.close(); });
    document.body.appendChild(o);
    this.el = o;
    if (onMount) onMount(o.querySelector(".modal"));
  },
  close() { if (this.el) this.el.remove(); this.el = null; },
};
