const PAY_METHOD = { card: "Card", cash_on_delivery: "Cash on delivery", wallet: "Wallet", CARD: "Card", CASH_ON_DELIVERY: "Cash on delivery", WALLET: "Wallet" };

const paymentApi = {
  async list() {
    const [pays, orders] = await Promise.all([
      Http.get("/payments"),
      Http.get("/orders").catch(() => []),
    ]);
    const byOrderId = Object.fromEntries((Array.isArray(orders) ? orders : []).map((o) => [o.orderId, o]));
    return (Array.isArray(pays) ? pays : []).map((p) => {
      const o = byOrderId[p.orderId];
      return {
        id: p.paymentId,
        orderId: o ? (o.orderReference || `ORD-${o.orderId}`) : `ORD-${p.orderId}`,
        amount: Number(p.amount || 0),
        method: PAY_METHOD[p.method] || p.method,
        date: p.createdAt,
        status: p.status,
      };
    });
  },

  refund(paymentId) {
    return Http.put(`/payments/${paymentId}/refund`);
  },
};
