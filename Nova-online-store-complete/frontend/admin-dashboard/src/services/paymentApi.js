const PAY_METHOD = { card: "Card", cash_on_delivery: "Cash on delivery", wallet: "Wallet" };

const paymentApi = {
  async list() {
    const [pays, orders, extras] = await Promise.all([Http.get("/admin/payments"), Http.get("/admin/orders"), Http.get("/admin/extras")]);
    return pays.map((p) => {
      const o = orders.find((x) => x.id === p.orderId);
      return {
        id: `PAY-${p.id}`, orderId: o ? (o.orderReference || `ORD-${o.id}`) : p.orderId, amount: p.amount,
        method: PAY_METHOD[p.method] || p.method, date: (extras.payments || {})[p.id],
        status: PAY_STATUS[p.status] || p.status,
      };
    }).reverse();
  },
};