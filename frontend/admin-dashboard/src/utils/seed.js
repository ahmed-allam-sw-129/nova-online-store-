/* Same catalogue as the storefront (src/utils/products.js), plus stock. */
const IMG = "src/assets/images/";
const seedProducts = [
  { id: 1, name: "Studio Wireless Headphones", category: "Electronics", price: 129, stock: 24, image: IMG + "headphones.jpg" },
  { id: 2, name: "Everyday Smart Watch", category: "Electronics", price: 89, stock: 18, image: IMG + "watch.jpg" },
  { id: 3, name: "Minimal Everyday Backpack", category: "Accessories", price: 59, stock: 32, image: IMG + "backpack.jpg" },
  { id: 4, name: "Portable Bluetooth Speaker", category: "Electronics", price: 49, stock: 8, image: IMG + "speaker.jpg" },
  { id: 5, name: "Classic Leather Sunglasses", category: "Accessories", price: 39, stock: 15, image: IMG + "sunglasses.jpg" },
  { id: 6, name: "Ceramic Everyday Mug", category: "Home & Living", price: 24, stock: 38, image: IMG + "mug.jpg" },
  { id: 7, name: "Wireless Desk Mouse", category: "Electronics", price: 35, stock: 4, image: IMG + "mouse.jpg" },
  { id: 8, name: "Essential Canvas Sneakers", category: "Lifestyle", price: 65, stock: 0, image: IMG + "sneakers.jpg" },
];
const seedCategories = ["Electronics", "Accessories", "Home & Living", "Lifestyle"].map((name, i) => ({ id: i + 1, name }));
const seedCustomers = [{ id: 1, name: "Alex", email: "demo@nova.store", phone: "", registered: new Date().toISOString() }];
