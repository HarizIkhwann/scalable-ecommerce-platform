Status: ready-for-agent

# Spec: Scalable E-Commerce Platform

PRD: [prd.md](./prd.md). Terms are defined in `GLOSSARY.md`.

## Requirements

### Running it

- **R1** `docker compose up` on a fresh clone, with no keys or manual steps, starts the storefront, gateway, service discovery, the six services and their data stores.
- **R2** The first start seeds categories, Products with images, and one Admin. Restarting does not duplicate or overwrite data. (assumed)
- **R3** The observability profile adds central logging (Elasticsearch, Logstash, Kibana) and metrics (Prometheus, Grafana). The shop works the same with or without it.
- **R4** A fresh clone reaches a paid Order within 5 minutes of `docker compose up`, not counting first-time image downloads and builds. The README states the measured first-run time.
- **R5** Kubernetes manifests run the whole shop on a local `kind` cluster, and the Catalog service scales out under load and back in afterwards.

### Accounts

- **R6** A Visitor can register with email and password, sign in and sign out. A duplicate email is refused. Passwords are 8 to 72 bytes, untrimmed (assumed), and stored only as salted hashes. Emails are trimmed, compared ignoring case, at most 254 characters (assumed). A repeated registration says the email is already registered and links to sign-in (assumed).
- **R7** Sign-in gives a short-lived token in a cookie that scripts cannot read; it lasts 2 hours even while active. After signing in again the person returns to the same page; the Cart survives and unsaved form text is lost. Sign-out clears the cookie; the token is not revoked server-side (assumed). A Visitor who adds to Cart is sent to sign in and returned to the Product (assumed).
- **R8** After 5 wrong passwords in 15 minutes, that account is refused for 15 minutes.
- **R9** A Customer can view and edit name, phone and one shipping address. Addresses are Malaysian: two address lines, city, state, 5-digit postcode. Phone is optional, stored in +60 format. Text is trimmed; name up to 100 characters, address lines up to 200 (assumed).
- **R10** A Customer can read and change only their own profile, Cart and Orders. Admin actions are refused for everyone else. The Admin account cannot shop (assumed).

### Catalog and Cart

- **R11** Anyone can list Products, filter by category and search by name (ignoring case, up to 100 characters). Lists show 20 per page, Products by name. Hidden Products do not appear; out-of-stock ones show "Out of stock". (assumed for the limits, order and display)
- **R12** An Admin can create and edit Products, including price and stock, and hide one from sale. Products are not deleted, so past Orders stay readable. (assumed) The stock field means units available to sell, with reserved units already taken off. A save that leaves stock untouched does not write it; a stock change is refused if the number moved since the form opened. A save is also refused if another Admin edit changed the Product, and the form reloads (assumed). Retrying a create makes one Product (assumed). New Products get a placeholder image; categories are the seeded ones only. Bounds: name 1 to 120 characters, description up to 2,000, price RM 0.01 to RM 100,000.00, stock 0 to 1,000,000 (assumed).
- **R13** Cart and checkout need a signed-in Customer. Adding, changing quantity and removing work, and adding reserves no stock. Quantity is a whole number from 1 to 99, at most 50 different Products; going over is refused with a message, and a retried add does not double the quantity (assumed). Quantity may exceed stock in the Cart and is checked at checkout (assumed). The Cart shows current prices; a hidden Product is marked "unavailable" and blocks checkout until removed.
- **R14** A Cart expires after 7 days without activity; viewing, changing or checking out restarts them (assumed).

### Checkout and Orders

- **R15** Placing an Order copies each Product's name and current price, adds a flat RM 8.00 shipping fee, stores the shipping address and reserves the stock. All amounts are MYR held as whole sen. The checkout screen shows lines, fee, total and address first; the Order keeps that address if the profile later changes (assumed).
- **R16** If the price differs from what the Customer was shown, no Order is placed and the new total is shown for confirmation. (assumed)
- **R17** If any Product lacks stock or is hidden, no Order is placed, nothing is reserved, and the Customer is told all the ones affected.
- **R18** An empty Cart, a missing name or an incomplete shipping address cannot be checked out. (assumed)
- **R19** Two Customers competing for the last units can never reserve more than exist.
- **R20** A Customer has at most one unpaid Order. Checking out with an unchanged Cart reopens it; with a changed Cart the old one is cancelled, its Reservation released and a new one created. Before replacing it the provider is asked, as before expiry: if it was paid, it becomes Paid instead (assumed). A double submit creates one Order.
- **R21** A Reservation lasts 30 minutes. A successful Payment makes it final; a failed Payment or expiry releases it. Before expiring an Order the provider is asked: paid makes it Paid; not paid closes the payment session and expires it; unreachable delays expiry.
- **R22** Order status is one of Awaiting payment, Paid, Shipped, Delivered, Cancelled, Expired. Only these moves happen: Awaiting payment → Paid, Cancelled or Expired; Paid → Shipped or Cancelled; Shipped → Delivered.
- **R23** A declined Payment in the fake provider cancels the Order. On Stripe's page another card can be tried until the Order expires or is cancelled.
- **R24** When an Order is Paid, only the ordered quantities leave the Cart; anything added later stays.
- **R25** A Customer can list their Orders and see each one's lines, total and status. An Admin can list all Orders, with the Customer's name, phone and address (assumed), and mark them Shipped or Delivered. Lists show newest first, 20 per page, and update on reload (assumed).

### Payment, cancellation and refunds

- **R26** With Stripe test keys, the Customer pays on Stripe's hosted page. Without keys, a built-in fake provider page offers approve and decline. With keys set, the fake provider is disabled (assumed). Approve and decline work only for the signed-in owner of an Order awaiting payment (assumed). With live-mode keys the Payment service refuses to start and logs why (assumed).
- **R45** A closed payment page or unreachable provider leaves the Order with "Pay now" until expiry; retrying reuses the open payment session and never extends the 30 minutes. After returning from payment the page shows "Confirming payment" and refreshes until the status changes (assumed).
- **R27** Card data never reaches any part of this system.
- **R28** An Order becomes Paid only when the Payment service has confirmed it with the provider, never because the browser says so. It works with Stripe on a machine the internet cannot reach. (assumed)
- **R29** Repeated provider messages or retries never charge or refund twice, and each event sends one Notification per channel. A crash between sending and recording may duplicate a message; this is accepted (assumed). A second successful Payment for one Order is refunded (assumed).
- **R30** Money that arrives for an Order already Expired or Cancelled is refunded in full automatically. (assumed)
- **R31** A Customer can cancel an Order until it is Shipped. An unpaid one releases its Reservation. A paid one is refunded in full, including shipping (assumed), and its stock returns.
- **R32** If cancelling and marking Shipped happen at the same moment, exactly one succeeds. Repeating an applied change succeeds; a conflicting one is refused and shows the current status (assumed).
- **R33** If a refund cannot be completed yet, it is retried; the Customer and Admin see "refund pending" meanwhile. (assumed)

### Notifications

- **R34** The Customer gets an email when an Order is Paid, Shipped, Delivered or Cancelled (the Cancelled email states any refund), and when money for an Expired or Cancelled Order is refunded. An SMS is also sent if a phone number is on file. Times in emails are Malaysia time; screens use browser local time; storage is UTC (assumed).
- **R35** By default emails appear in a local test inbox and SMS are recorded and logged. With SendGrid or Twilio keys, real ones are sent.
- **R36** If the Notification service or a provider is down, checkout and payment still succeed, and the Notification is kept, however long the outage, and delivered after recovery.

### Operations and quality

- **R37** Every request gets a request ID that appears in the logs of each service it touches, including work done from events. With the observability profile, searching that ID shows the whole path. The gateway generates the ID, replacing any sent by a client (assumed). Logs contain no passwords, tokens, addresses, emails or phone numbers, apart from the recorded SMS (assumed).
- **R38** Each service reports its health and metrics, and a Grafana dashboard shows request rate, errors and latency per service.
- **R39** Services register in Consul, and both the gateway and services find instances through it, so a service can run as two or more copies under Compose.
- **R40** Only the gateway serves the public API. Service-to-service operations (reserving stock, refunding) cannot be called from outside. Ports, including the admin screens of Mailpit, Consul, Grafana, Kibana and RabbitMQ, are bound to this machine only, with documented local logins where supported. Service-to-service calls carry a generated internal credential. (assumed)
- **R41** No real secret is committed. Local defaults are clearly marked, and optional keys come from an untracked environment file. The token signing key is generated on first start and kept on a volume (assumed).
- **R42** Root commands `lint`, `typecheck` and `test` cover services and storefront, run from a root package file that calls the Maven wrapper and the storefront scripts. Developing needs JDK 21, Node and Docker; running needs only Docker. (assumed)
- **R43** GitHub Actions runs lint, type check, tests, image builds and a Kubernetes smoke test on a throwaway cluster, running one fake-provider purchase (assumed). It deploys nowhere.
- **R44** The repository is public under the MIT licence, with a README covering start-up, a walkthrough, the architecture, each profile and the RAM it needs. Every container has a memory limit so the stack fits an 11.7 GB machine (assumed). Observability runs under Compose only (assumed).
- **R46** `docker compose down` keeps databases, Carts, queued messages and signing keys; `down -v` resets everything. Changing the Admin settings after the first seed has no effect without a reset. (assumed)

## Implementation decisions

### Modules

Six Spring Boot services (Java 21, Maven wrapper, built inside Docker), one React + TypeScript storefront, Traefik, Consul.

| Service | Owns | Offers | Stored data |
|---|---|---|---|
| User | accounts, profiles, sign-in | register, sign in and out, profile | accounts, profiles (Postgres) |
| Product Catalog | Products, categories, stock, Reservations | browse, admin edits; internal reserve, confirm, release | Products, Reservations (Postgres) |
| Shopping Cart | Carts | view and change Cart | Cart per Customer (Redis) |
| Order | Orders and their status | checkout, list, cancel, admin status changes | Orders, order lines (Postgres) |
| Payment | Payments and Refunds | start a Payment, provider callback, internal refund | Payments, Refunds (Postgres) |
| Notification | Notifications | nothing public | Notification log (Postgres) |

- One Postgres server, a database and login per service, Flyway migrations. No service reads another's database.
- REST when an answer is needed now (checkout reads the Cart and reserves stock). RabbitMQ events for everything else (Order paid, shipped, delivered, cancelled, expired; Payment succeeded, failed, refunded).
- A service saves its state change and the event to be sent in one transaction and publishes afterwards, so a broker outage loses nothing. Consumers ignore events they have already handled. A message that keeps failing goes to a dead-letter queue, except refunds and Notifications, which are retried with back-off until they succeed. (assumed)
- The Order service is the only one that changes Order status, using a conditional update so that competing changes cannot both win.
- Stock is reserved all-or-nothing for an Order with a conditional update. Expiry is driven by the Order service on a schedule. (assumed)
- Reserve, confirm and release are safe to repeat for the same Order, and the Order is saved before stock is reserved, so no stock is stranded; if the reservation is refused, that Order is discarded and never shown. (assumed)
- A release, confirm, stock return, refund or Cart update that cannot be done yet is recorded with the status change and retried until it succeeds. (assumed)
- When a service runs as several copies, scheduled jobs and event publishing claim rows so work happens once. (assumed)
- Each Payment records its provider and account; if current keys cannot refund it, it stays "refund pending". (assumed)
- Events arriving out of order still produce one Notification each, describing that event. (assumed)
- Applied migrations are never edited. Tests use only throwaway databases. (assumed)
- The User service signs tokens with a private key; other services verify them with the public key and read the Customer and role from them. State-changing requests are protected against cross-site request forgery. (assumed)
- The Stripe Checkout session is created with the Order, or by "Pay now" if that failed, and is closed through Stripe when the Order is cancelled or expires. Confirmation comes from asking Stripe (on return and on a schedule); a webhook is optional. (assumed)
- Events needed for Notifications carry the Customer's email, name and phone as they were at checkout. (assumed)
- The Admin account comes from environment settings, with a documented local default. (assumed)
- On Kubernetes, the cluster's own service naming replaces Consul. (assumed)

### Named failures

| Failure | What happens |
|---|---|
| Out of stock or hidden Product at checkout | No Order; the Product is named |
| Price changed at checkout | No Order; new total shown |
| Catalog or Cart service unreachable at checkout | No Order; "try again" |
| Payment provider unreachable | Order stays Awaiting payment; the Customer can retry until expiry; expiry waits until the provider answers |
| Payment declined (fake) | Order Cancelled, stock released |
| Payment after expiry or cancel | Automatic full refund |
| Refund fails | Retried indefinitely with the same idempotency key; shown as refund pending |
| RabbitMQ down | Events wait in the sender and are sent later |
| Notification provider down | Kept and retried with back-off until sent; each failure logged |
| Redis restarted | Carts survive (persistence on) (assumed) |

## Testing decisions

- **Main seam:** each service's HTTP and event boundaries, run against real Postgres, Redis and RabbitMQ (Testcontainers), with other services and outside providers stubbed.
- **Storefront:** Vitest for behaviour with logic in it.
- **End to end:** one Playwright test against the Compose stack with the fake provider: register, add 2 of a Product, check out, pay, see Paid and the email.
- **Kubernetes:** smoke test on `kind` in CI. Auto-scaling is checked by hand with a documented load script (assumed).
- **Real providers:** Stripe, SendGrid and Twilio are stubbed in CI; a documented manual check covers Stripe test mode. (assumed)

Cases that must be covered:

- Concurrent reservation of the last units; all-or-nothing reservation
- Expiry releases stock; payment arriving after expiry is refunded
- Duplicate checkout, duplicate events and duplicate provider messages
- Every allowed status move, and rejection of the others, including cancel against ship
- Refund failure then retry
- Broker and Notification outages lose nothing
- One Customer cannot reach another's Cart or Orders; non-Admins cannot do Admin actions; internal operations are unreachable through the gateway
- Price change and out-of-stock at checkout
- Checkout with an unpaid Order: unchanged Cart reopens it, changed Cart replaces it
- Expiry asks the provider first: paid, unpaid and unreachable
- Admin stock edit while units are reserved; stale stock change refused
- Paying removes only ordered quantities from the Cart
- Sign-in refusal after 5 failures; live-mode keys refused; fake provider unavailable when keys are set
