/* Real calls when CONFIG.API_URL is set, otherwise local demo data. */
const Http = {
  connected: Boolean(CONFIG.API_URL),
  async api(path, opt = {}) {
    const r = await fetch(CONFIG.API_URL + path, { headers: { "Content-Type": "application/json" }, ...opt, body: opt.body && JSON.stringify(opt.body) });
    if (!r.ok) throw new Error(`Request failed (${r.status})`);
    return r.status === 204 ? null : r.json();
  },
  crud(path, seed = []) {
    const c = Http.connected;
    return {
      list: () => (c ? Http.api(path) : Promise.resolve(seed.map((x) => ({ ...x })))),
      create: (d) => (c ? Http.api(path, { method: "POST", body: d }) : Promise.resolve(d)),
      update: (id, d) => (c ? Http.api(`${path}/${id}`, { method: "PUT", body: d }) : Promise.resolve(d)),
      remove: (id) => (c ? Http.api(`${path}/${id}`, { method: "DELETE" }) : Promise.resolve()),
    };
  },
};
