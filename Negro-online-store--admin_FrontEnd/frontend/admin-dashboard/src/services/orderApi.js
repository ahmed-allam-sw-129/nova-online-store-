/* status "processing" بيتعرض "Paid" عشان يطابق قايمة الفلتر في صفحة Orders */
const ORDER_STATUS = {
  pending: "Pending",
  processing: "Paid",
  shipped: "Shipped",
  delivered: "Delivered",
  cancelled: "Cancelled",
};

function getAdminOrderHeaders() {
  let adminId = "99";
  const headers = {
    "Content-Type": "application/json",
    "X-User-Id": adminId,
    "X-User-Role": "admin",
  };
  try {
    const u = JSON.parse(sessionStorage.getItem("nova_admin_user") || "null");
    if (u && (u.adminId || u.id)) headers["X-User-Id"] = String(u.adminId || u.id);
    if (u && u.token) headers["Authorization"] = "Bearer " + u.token;
  } catch { /* demo session */ }
  return headers;
}

function mapOrder(o) {
  const firstItem = Array.isArray(o.items) && o.items.length ? o.items[0] : null;
  const totalQty = Array.isArray(o.items) ? o.items.reduce((sum, i) => sum + (i.quantity || 0), 0) : 0;
  const payment =
    o.status === "cancelled" ? "Refunded" :
    o.status === "pending" ? "Pending" : "Paid";

  return {
    id: o.orderReference || `ORD-${o.orderId}`,
    dbId: o.orderId,
    customer: `Customer #${o.customerId}`,
    date: o.createdAt,
    total: o.total,
    payment,
    status: ORDER_STATUS[o.status] || o.status,
    rawStatus: o.status,
    productName: firstItem ? firstItem.productName : "-",
    quantity: totalQty,
  };
}

const orderApi = {
  async list() {
    if (!CONFIG.ORDERS_API_URL) return [];
    const res = await fetch(CONFIG.ORDERS_API_URL, {
      method: "GET",
      headers: getAdminOrderHeaders(),
    });
    const data = await res.json().catch(() => ([]));
    if (!res.ok) throw new Error((data && data.message) || `Failed to load orders (${res.status})`);
    const list = Array.isArray(data) ? data : (data.data || []);
    return list.map(mapOrder);
  },

  async updateStatus(orderId, status) {
    const res = await fetch(`${CONFIG.ORDERS_API_URL}/${orderId}/status`, {
      method: "PUT",
      headers: getAdminOrderHeaders(),
      body: JSON.stringify({ status }),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error((data && data.message) || `Failed to update status (${res.status})`);
    return mapOrder(data);
  },
};