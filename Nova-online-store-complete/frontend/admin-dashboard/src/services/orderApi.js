const ORDER_STATUS = { pending: "Pending", processing: "Paid", shipped: "Shipped", delivered: "Delivered", cancelled: "Cancelled" };
const PAY_STATUS = { pending: "Pending", paid: "Paid", refunded: "Refunded", failed: "Failed" };

const orderApi = {
  async list() {
    const [orders, customers, extras] = await Promise.all([Http.get("/admin/orders"), Http.get("/admin/customers"), Http.get("/admin/extras")]);
    return orders.map((o) => ({
      id: o.orderReference || `ORD-${o.id}`, dbId: o.id,
      customer: (customers.find((c) => c.id === o.customerId) || {}).name || "Unknown",
      date: (extras.orders || {})[o.id], total: o.total,
      payment: PAY_STATUS[o.paymentStatus] || o.paymentStatus,
      status: ORDER_STATUS[o.status] || o.status,
      productName: o.productName, quantity: o.quantity,
    })).reverse();
  },
};