# Scalable E-Commerce Platform

## Standing decisions

- **Stack:** Java 21, Spring Boot, Maven wrapper for the services; React + TypeScript (Vite) for the storefront. One repository.
- **Data:** one Postgres server with a database and login per service, Flyway migrations; Redis for carts; RabbitMQ for events.
- **Hosting:** local only (Docker Compose, plus Kubernetes manifests on `kind`). Only free tools, open source where possible.
- **CI:** GitHub Actions. No deployment.
- **Checks:** root scripts `lint`, `typecheck` and `test` cover both Java (Spotless, Error Prone with warnings as errors, Checkstyle with `config/checkstyle.xml`, compiler, JUnit) and React (ESLint, `tsc`, Vitest). All pass before work is finished. CI also scans the history for secrets with gitleaks. A suppressed rule carries its reason.
