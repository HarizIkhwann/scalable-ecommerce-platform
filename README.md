# Scalable E-Commerce Platform

A microservices shop built from the [roadmap.sh project brief](https://roadmap.sh/projects/scalable-ecommerce-platform).
Work in progress: browsing Products and customer accounts are built so far.

## Run it

Needs Docker.

```sh
docker compose up -d --build
```

Open http://localhost:8080. Services take about half a minute to register after they start.

Register your own account, or sign in as the Admin with `admin@kedai.local` / `admin-local-only`
(local defaults; override with `ADMIN_EMAIL` and `ADMIN_PASSWORD` before the first start).

## Develop

Needs Node 24 and Docker. A local JDK 21 is used when present; otherwise Maven runs in Docker.

```sh
npm ci --prefix web
npm run lint
npm run typecheck
npm test
```
