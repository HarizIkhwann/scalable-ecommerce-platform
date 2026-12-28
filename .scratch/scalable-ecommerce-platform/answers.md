# Answers

Source brief: https://roadmap.sh/projects/scalable-ecommerce-platform

## 1. What is this for?

**Question:** What is this e-commerce platform for? This decides how much gets built and where it runs. Example: a recruiter named Aina opens your GitHub repo and wants to see it work within 5 minutes.

**Options:**
- Portfolio, runs locally (Recommended): one `docker compose up` starts everything, with test payments and a seeded demo shop. No hosting cost. Recommended because the brief is about microservices and Docker, and free hosts rarely fit 6+ services.
- Portfolio with live demo: the same, plus a public URL.
- Learning exercise: the whole brief including service discovery, ELK, Kubernetes.

**Reply:** "Portfolio, runs locally (Recommended)"

## 2. What does the reviewer use?

**Question:** What does Aina actually use after `docker compose up`? For example, she wants to buy 2 units of a 'Ceramic Mug' at RM 35.00 and see the order move to 'Paid'.

**Options:**
- Small web storefront (Recommended): browse, cart, checkout, order status, plus a minimal admin page for products and shipping. A reviewer can see it working without reading API docs.
- API only: REST endpoints, API docs and a script for the buying flow.
- Full storefront + admin: search, filters, profile pages, admin dashboard.

**Reply:** "Small web storefront (Recommended)"

## 3. How much of the brief goes into version 1?

**Question:** How much of the roadmap.sh brief goes into version 1? All options include the six services in Docker Compose.

**Options:**
- Gateway + CI + tracing IDs (Recommended): Traefik, GitHub Actions, one request ID in every log; Compose DNS for discovery. Shows the key ideas and stays light enough for a laptop.
- Above + monitoring + logs: Prometheus, Grafana, Loki.
- Every item in the brief: adds Consul, the full ELK stack and Kubernetes manifests. Often needs 8 GB or more of RAM just for this project.

**Reply:** "Every item in the brief"

## 4. How is it split to fit this PC (11.7 GB RAM)?

**Question:** The full brief won't run comfortably all at once here. How should it be split?

**Options:**
- Compose profiles (Recommended): `docker compose up` starts the shop, gateway and Consul; `--profile observability` adds ELK and Prometheus/Grafana; Kubernetes manifests are a separate way to run it, tested in CI on a throwaway cluster. Everything is there and a reviewer's laptop copes.
- Everything starts at once: needs about 16 GB.

**Reply:** "Compose profiles (Recommended)"

## 5. Who processes payments?

**Question:** Aina checks out 2 'Ceramic Mug' at RM 35.00 (RM 70.00). Who processes the payment? No real money moves in any option.

**Options:**
- Stripe test mode + fake (Recommended): with free Stripe test keys she pays on Stripe's hosted page; without keys a built-in fake provider approves or declines. Real integration, and no card data touches the services.
- Fake provider only.
- Stripe test mode only.

**Reply:** "Stripe test mode + fake (Recommended)"

## 6. Which stack?

**Question:** Which stack for the services? e.g. the Order service must store Aina's RM 70.00 order and tell the Notification service it was paid, even if Notification is down at that moment.

**Options:**
- NestJS + Postgres + RabbitMQ (Recommended): TypeScript everywhere, one Postgres server with a database per service, Redis for carts, REST for direct calls, RabbitMQ for events, React (Vite) storefront.
- Fastify + Postgres + RabbitMQ.
- Mixed languages.

**Reply:** "java springboot + Postgres + RabbitMQ"

## 7. When is stock held?

**Question:** Only 2 'Ceramic Mug' are left. Aina puts both in her cart and goes to pay; a minute later Ben tries to buy 1. When is stock held?

**Options:**
- At checkout, with expiry (Recommended): placing the order holds the stock for 30 minutes; payment makes it final; failure or expiry releases it; adding to cart holds nothing. No overselling.
- At payment success.
- When added to cart.

**Reply:** "At checkout, with expiry (Recommended)"

## 8. How do people sign in?

**Question:** How does Aina sign in, and can she shop without an account?

**Options:**
- Email + password (Recommended): anyone browses; cart and checkout need an account; password hashed, short-lived token in a secure cookie; one seeded admin.
- Also allow guest carts.
- External login (Keycloak).

**Reply:** "Email + password (Recommended)"

## 9. Where do notifications go?

**Question:** Aina's order is paid and later marked 'Shipped'. Where do the confirmation email and SMS go?

**Options:**
- Local inbox + optional real (Recommended): emails land in Mailpit, SMS are recorded and logged; with SendGrid or Twilio keys real ones are sent.
- Local only.
- Real providers required.

**Reply:** "Local inbox + optional real (Recommended)"

## 10. What builds the storefront?

**Question:** The services are Java Spring Boot. What builds the small storefront?

**Options:**
- React + TypeScript (Recommended): a separate Vite app calling the services through Traefik. Exercises the APIs as a real client would.
- Spring Boot + Thymeleaf.

**Reply:** "React + TypeScript (Recommended)"

## 11. Can a paid order be cancelled?

**Question:** Aina paid RM 70.00 for 2 mugs and changes her mind before they ship. Can she cancel?

**Options:**
- Cancel + full refund (Recommended): allowed until 'Shipped'; full refund (Stripe test or fake), stock goes back, she is emailed. No partial refunds or returns.
- Only before paying.
- Also returns after shipping.

**Reply:** "Cancel + full refund (Recommended)"

## 12. Minor decisions

Asked as one numbered list: "Reply with just the numbers you want to change, or 'ok' to accept them all."

**Reply:** "ok" (none changed)

1. Currency is MYR only, prices stored as whole sen. No tax or discount codes; flat RM 8.00 shipping fee per order.
2. Order statuses: Awaiting payment → Paid → Shipped → Delivered, plus Cancelled and Expired. The admin marks Shipped and Delivered by hand.
3. Notifications on paid, shipped, delivered, and cancelled or refunded. SMS only if the Customer gave a phone number.
4. Products have name, description, price, stock, one category, one image (seeded). Category filter and name search.
5. Customer profile: name, phone, one shipping address. No password reset or email verification.
6. Storefront in English only.
7. One Git repository for all services, the storefront and deployment files.
8. Java 21 LTS, current Spring Boot, Maven with wrapper. Builds run in Docker.
9. One Postgres server, a database and login per service, Flyway for schema changes. Carts in Redis, expiring after 7 days of inactivity.
10. REST between services when an answer is needed now, RabbitMQ events for everything else. No gRPC.
11. Traefik as gateway, Consul for service discovery.
12. Kubernetes manifests on a local `kind` cluster, auto-scaling on the Catalog service. No Docker Swarm.
13. CI is GitHub Actions: lint, type check, tests, image builds. No deployment.
14. Public GitHub repository, MIT licence.
15. Root `lint`, `typecheck`, `test` commands covering Java (Spotless, compiler, JUnit) and React (ESLint, `tsc`, Vitest).
16. Tests at each service's HTTP and event boundaries with real Postgres, Redis, RabbitMQ (Testcontainers). One Playwright end-to-end purchase.
17. Success: a fresh clone reaches a paid order within 5 minutes of `docker compose up`, not counting the first image download.
18. Out of scope: live demo hosting, real money, multiple sellers, reviews, wishlists, mobile apps.

## 13. What does the Admin's stock number mean?

**Question:** 'Ceramic Mug' has 10 in stock. The Admin opens its edit form, then Aina reserves 2. The Admin fixes a typo and saves while the form still shows 10. What should the stock number mean?

**Options:**
- Available to sell (Recommended): the field shows unreserved units; saving without touching it leaves stock alone; a stock change is refused if the number moved since the form opened. No silent overwrites or double selling.
- Add / remove adjustments.
- Units on the shelf.

**Reply:** "Available to sell (Recommended)"

## 14. Checking out again with an unpaid Order

**Question:** Aina places an Order for 2 mugs and leaves the payment page. She adds a plate and checks out again. What happens to the first Order?

**Options:**
- Replace it (Recommended): one unpaid Order per Customer; unchanged Cart reopens it; changed Cart cancels it, frees stock and makes a new one.
- Block until resolved.
- Keep both.

**Reply:** "Replace it (Recommended)"

## 15. Payment learned about after the 30 minutes

**Question:** Aina pays on Stripe at minute 29 and closes the tab. The shop finds out at minute 31. Paid or refunded?

**Options:**
- Check before expiring (Recommended): ask the provider before expiring; paid means Paid; not paid means close the payment page and expire; unreachable means wait.
- Expire strictly and refund.

**Reply:** "Check before expiring (Recommended)"

## 16. Does build time count in the 5 minutes?

**Question:** The accepted target excludes the first image download. On a fresh clone the Java services must also download libraries and compile. Does that build time count?

**Options:**
- Exclude build time (Recommended): the 5 minutes start once images are built; the README states the measured first-run time.
- Include it with prebuilt images published by CI.

**Reply:** "Exclude build time (Recommended)"

## 17. Minor decisions after the critic

Asked as one numbered list: "Reply with just the numbers you want to change, or 'ok' to accept them all."

**Reply:** "ok" (none changed)

1. Paying an Order removes only the ordered quantities from the Cart; anything added later stays.
2. A declined card in the fake provider cancels the Order; on Stripe's page another card can be tried until expiry or cancel.
3. A closed payment page or unreachable provider leaves "Pay now" until expiry; retrying never extends the 30 minutes.
4. A Notification is kept through a long provider outage and sent after recovery, not dropped after a few retries.
5. Admin-created Products get a placeholder image (no upload); categories are only the seeded ones.
6. Sign-in ends after 2 hours even if active; sign in again and return to the same page; Cart survives, unsaved form text is lost.
7. 5 wrong passwords in 15 minutes refuse that account for 15 minutes.
8. The Cart shows the current price; a hidden Product is marked "unavailable" and blocks checkout until removed.
9. Malaysian addresses only (two address lines, city, state, 5-digit postcode); phone optional, stored in +60 format.

## 18. Approval

**Reply to the approval summary:** "approved, implement in stages, setup the git repo"
