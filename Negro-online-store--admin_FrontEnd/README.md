# NovaStore

    NovaStore/
    ├── frontend/
    │   ├── customer-store/     storefront (HTML/CSS/vanilla JS)  → http://localhost:3000
    │   └── admin-dashboard/    admin (HTML/CSS/vanilla JS)       → http://localhost:5173
    ├── backend/                customers / products / orders / payments services
    ├── infrastructure/         eureka-server, api-gateway, docker-compose.yml
    └── docs/                   SRS, diagrams, OCL, Postman, final-report

## Run the frontend

    cd frontend/customer-store && npx serve . -l 3000
    cd frontend/admin-dashboard && npx serve . -l 5173

The storefront footer links to the admin, and the admin's "Back to storefront" links back
(`STOREFRONT_URL` in `frontend/admin-dashboard/src/config.js`). Both run on local demo data until the backend exists.
