const ORDER_STATUS = {
  pending: "Pending",
  processing: "Paid",
  shipped: "Shipped",
  delivered: "Delivered",
  cancelled: "Cancelled",
};

const PAY_LABELS = {
  PAID: "Paid",
  PENDING: "Pending",
  REFUNDED: "Refunded",
  FAILED: "Failed",
};

function mapOrder(o, customersById = {}, paymentsByOrderId = {}) {
  const firstItem = Array.isArray(o.items) && o.items.length ? o.items[0] : null;
  const totalQty = Array.isArray(o.items) ? o.items.reduce((sum, i) => sum + (i.quantity || 0), 0) : 0;
  const p = paymentsByOrderId[o.orderId];
  const payment = p
    ? (PAY_LABELS[p.status] || p.status)
    : (o.status === "cancelled" ? "Refunded" : o.status === "pending" ? "Pending" : "Paid");
  const customer = customersById[o.customerId];

  return {
    id: o.orderReference || `ORD-${o.orderId}`,
    dbId: o.orderId,
    customerId: o.customerId,
    customer: customer ? customer.name : `Customer #${o.customerId}`,
    date: o.createdAt,
    total: Number(o.total || 0),
    payment,
    status: ORDER_STATUS[o.status] || o.status,
    rawStatus: o.status,
    productName: firstItem ? firstItem.productName : "-",
    quantity: totalQty,
  };
}

const orderApi = {
  async list() {
    const [orders, customers, payments] = await Promise.all([
      Http.get("/orders"),
      Http.get("/customers").catch(() => []),
      Http.get("/payments").catch(() => []),
    ]);
    const custById = Object.fromEntries((Array.isArray(customers) ? customers : []).map((c) => [c.id, c]));
    const payByOrder = {};
    (Array.isArray(payments) ? payments : []).forEach((p) => {
      if (!payByOrder[p.orderId]) payByOrder[p.orderId] = p;
    });
    return (Array.isArray(orders) ? orders : []).map((o) => mapOrder(o, custById, payByOrder));
  },

  async updateStatus(orderId, status, existingOrder = null) {
    const updated = await Http.put(`/orders/${orderId}/status`, { status });
    const mapped = mapOrder(updated);
    if (existingOrder) {
      mapped.customer = existingOrder.customer;
      if (status !== "cancelled") mapped.payment = existingOrder.payment;
    }
    return mapped;
  },
};
