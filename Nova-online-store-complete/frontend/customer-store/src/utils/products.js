/* Nova Store — product catalogue (single source of truth for the frontend). */
const CATEGORIES = [
  { id: "Electronics",   count: 24, bg: "#e8ecf3", image: "src/assets/images/headphones.jpg" },
  { id: "Accessories",   count: 18, bg: "#f5efe3", image: "src/assets/images/backpack.jpg" },
  { id: "Home & Living", count: 32, bg: "#e8eee6", image: "src/assets/images/mug.jpg" },
  { id: "Lifestyle",     count: 16, bg: "#efe9f0", image: "src/assets/images/sneakers.jpg" }
];

const PRODUCTS = [
  { id: 1, name: "Studio Wireless Headphones", category: "Electronics", price: 129, oldPrice: 159,
    image: "src/assets/images/headphones.jpg", rating: 4.8, reviews: 24, badge: "Best seller", inStock: true, createdAt: "2026-03-02",
    description: "Over-ear wireless headphones with rich, balanced sound, soft cushions and all-day battery life." },
  { id: 2, name: "Everyday Smart Watch", category: "Electronics", price: 89, oldPrice: 119,
    image: "src/assets/images/watch.jpg", rating: 4.8, reviews: 24, badge: "Sale", inStock: true, createdAt: "2026-02-11",
    description: "A light, minimal smart watch with a soft silicone strap. Tracks steps, sleep and notifications." },
  { id: 3, name: "Minimal Everyday Backpack", category: "Accessories", price: 59, oldPrice: null,
    image: "src/assets/images/backpack.jpg", rating: 4.8, reviews: 24, badge: "", inStock: true, createdAt: "2026-01-20",
    description: "A clean, water-resistant backpack with a padded laptop sleeve and room for your whole day." },
  { id: 4, name: "Portable Bluetooth Speaker", category: "Electronics", price: 49, oldPrice: 69,
    image: "src/assets/images/speaker.jpg", rating: 4.8, reviews: 24, badge: "Sale", inStock: true, createdAt: "2026-02-27",
    description: "Splash-proof speaker with punchy sound that goes from the desk to the park." },
  { id: 5, name: "Classic Leather Sunglasses", category: "Accessories", price: 39, oldPrice: null,
    image: "src/assets/images/sunglasses.jpg", rating: 4.8, reviews: 24, badge: "New", inStock: true, createdAt: "2026-10-15",
    description: "Round-frame sunglasses with a slim metal frame and UV-protective green lenses." },
  { id: 6, name: "Ceramic Everyday Mug", category: "Home & Living", price: 24, oldPrice: null,
    image: "src/assets/images/mug.jpg", rating: 4.8, reviews: 24, badge: "", inStock: true, createdAt: "2026-04-09",
    description: "A hand-finished ceramic mug with a comfortable handle. Dishwasher and microwave safe." },
  { id: 7, name: "Wireless Desk Mouse", category: "Electronics", price: 35, oldPrice: null,
    image: "src/assets/images/mouse.jpg", rating: 4.8, reviews: 24, badge: "", inStock: true, createdAt: "2026-05-18",
    description: "A lightweight wireless mouse with a quiet click, precise tracking and long battery life." },
  { id: 8, name: "Essential Canvas Sneakers", category: "Lifestyle", price: 65, oldPrice: null,
    image: "src/assets/images/sneakers.jpg", rating: 4.8, reviews: 24, badge: "Sold out", inStock: false, createdAt: "2026-06-30",
    description: "Sturdy canvas sneakers with a cushioned sole. Currently out of stock — check back soon." }
];
