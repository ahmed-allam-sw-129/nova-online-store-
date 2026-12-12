const paymentApi = (() => {
  const demo = Http.crud("/payments", []);

  function mapPayment(p, order) {
    return {
      id: p.paymentId,
      orderId: order ? order.id : `ORD-${p.orderId}`,
      amount: p.amount,
      method: p.paymentMethod || p.method,
      date: p.createdAt || p.paymentDate,
      status: p.status || p.paymentStatus,
    };
  }

  async function forOrder(order) {
    const res = await fetch(`${CONFIG.PAYMENTS_API_URL}/order/${order.dbId}`, { headers: getAdminOrderHeaders() });
    if (res.status === 404) return [];
    if (!res.ok) throw new Error(`Failed to load payments (${res.status})`);
    const data = await res.json().catch(() => []);
    return (Array.isArray(data) ? data : [data]).map((p) => mapPayment(p, order));
  }

  return {
    ...demo,
    async list() {
      if (!CONFIG.PAYMENTS_API_URL) return demo.list();
      try {
        const orders = await orderApi.list();
        const parts = await Promise.all(orders.map((o) => forOrder(o).catch(() => [])));
        return parts.flat().sort((a, b) => new Date(b.date) - new Date(a.date));
      } catch (err) {
        console.warn("Payments unavailable:", err.message);
        return [];
      }
    },
    async refund(paymentId) {
      const res = await fetch(`${CONFIG.PAYMENTS_API_URL}/${paymentId}/refund`, {
        method: "PUT",
        headers: getAdminOrderHeaders(),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || `Refund failed (${res.status})`);
      return data;
    },
  };
})();
