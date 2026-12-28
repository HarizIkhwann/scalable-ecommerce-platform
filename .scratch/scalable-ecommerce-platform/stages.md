# Implementation stages

Spec: [spec.md](./spec.md). Each stage ends with `lint`, `typecheck` and `test` passing, the shop starting under Compose, and a commit.

| # | Stage | Requirements | Done |
|---|---|---|---|
| 1 | Skeleton and browsing: repository layout, root checks, Compose (Postgres, Consul, Traefik), Catalog service with seeded Products, storefront list, CI | R1, R2, R11, R39, R42 (browsing part) | yes |
| 2 | Accounts: User service, sign-in, profile, token checks | R6–R10 | yes |
| 3 | Cart: Cart service on Redis, Cart screens | R13, R14 | |
| 4 | Checkout: Order service, Reservations, Payment service with the fake provider, expiry, events over RabbitMQ | R15–R25, R28, R29, R45 | |
| 5 | Stripe test mode, cancellation and refunds | R26, R27, R30–R33 | |
| 6 | Notifications: email, SMS, outage recovery | R34–R36 | |
| 7 | Admin screens and Product editing | R12, R25 (Admin part) | |
| 8 | Observability profile, request IDs, hardening | R3, R37, R38, R40, R41, R46 | |
| 9 | Kubernetes on `kind`, auto-scaling, smoke test | R5, R43 | |
| 10 | End-to-end test, README, timing check | R4, R44 | |
