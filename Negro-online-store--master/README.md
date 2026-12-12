# customer-store (Nova Store)

Same code as `nova-store`, only re-arranged. Page files (`*.html`) stay at the root so
every link keeps working; scripts/styles/images moved under `src/`.

    npm start            # or: python3 -m http.server 8000

Where things went:
- `src/main.js` ............ shared core (header, footer, cart, toast, modal, product card, home)
- `src/utils/products.js` .. product + category data
- `src/services/api.js` .... all backend calls (customer / product / order / payment)
- `src/pages/Products/shop.js`, `Cart/cart.js`, `Contact/contact.js`
- `src/assets/` ............ css + images · `public/logo.svg` favicon
Empty folders (components/*, context, hooks, routes, other pages) are placeholders (.gitkeep).
