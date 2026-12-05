# Benefits Eligibility Engine

[![CI](https://github.com/shuja-hash/benefits-eligibility-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/shuja-hash/benefits-eligibility-engine/actions/workflows/ci.yml)

A full-stack, event-driven service that evaluates the **Medicaid community engagement (work) requirement** introduced by Public Law 119-21 and CMS's 2026 interim final rule, then explains each decision in plain language with a local LLM.

Built with Java 21, Spring Boot 4, PostgreSQL, Kafka, React + TypeScript, Ollama, Docker and Kubernetes.

> Built only from public CMS rules, using synthetic data. Not affiliated with any state agency or vendor, and not legal guidance.

![Dashboard](docs/screenshots/dashboard.png)

## What it does

1. A caseworker enters an applicant (age, coverage group, exemptions, monthly hours and income).
2. A **deterministic rules engine** returns one of five outcomes: `NOT_SUBJECT`, `EXEMPT`, `COMPLIANT`, `PENDING_VERIFICATION` or `NON_COMPLIANT`, with the reason.
3. The decision is saved, and a `DeterminationMade` event is published to **Kafka** through a **transactional outbox**.
4. A **notice consumer** creates a 30-day verification notice for pending cases, idempotently.
5. On request, a **local LLM** rewrites the decision in plain language. It explains the decision but never makes it.

## Architecture

```mermaid
flowchart LR
  U["Browser<br/>React + TypeScript"] -->|/api| N["nginx or Vite proxy"]
  N --> API["Spring Boot 4<br/>REST API"]
  API --> RE["Rules engine<br/>plain Java"]
  API -->|same transaction| DB[("PostgreSQL<br/>determinations + outbox")]
  OP["Outbox publisher"] -->|poll| DB
  OP -->|DeterminationMade| K[["Kafka topic<br/>eligibility.determinations"]]
  K --> NS["Notice consumer<br/>idempotent"]
  NS --> DB
  API -->|explain| AI["Explainer"]
  AI -->|engine facts only| O["Ollama<br/>llama3.2:3b, local"]
  AI -->|AI down or guard fails| T["Template fallback"]
```

## Key design decisions

| Decision | Why |
|---|---|
| **Rules engine is plain Java** (Chain of Responsibility, no Spring) | Eligibility logic is the core of the system, so it must be fast to test and easy to audit. 15 unit tests cover the boundaries: ages 18/19/64/65, 79 vs 80 hours, $579.99 vs $580.00. |
| **`BigDecimal` for money, `StatePolicy` for thresholds** | No floating-point errors at the $580 line. A different state means a different policy object, not new code. |
| **Transactional outbox** instead of calling Kafka inside the transaction | Avoids the dual-write problem: the determination and its event commit together or not at all. A poller publishes, and delivery is at-least-once. |
| **Idempotent consumer** (existence check + `UNIQUE` constraint) | At-least-once delivery means duplicates. Replaying an event creates exactly one notice, with the same due date, because the date is derived from the event time. |
| **Kafka key = determination id** | All events for one case land on the same partition, so they stay in order. |
| **Flyway owns the schema; Hibernate only validates** | Schema changes are versioned and reviewable, the way production teams run them. |
| **Testcontainers, not H2** | Integration tests run against real PostgreSQL 17 and Kafka, so there are no "passes in tests, fails in prod" SQL differences. |
| **AI explains, never decides** | For a benefits system, the decision has to be deterministic and auditable. The LLM only paraphrases engine output. |
| **AI guardrails** | The prompt contains engine facts only, never user free text, which limits prompt-injection risk. The next step is computed in code. Temperature is 0. An `OutputGuard` rejects any answer that mentions an amount, year or phrase not grounded in the facts, and falls back to a template. |
| **Graceful degradation** | If Ollama is down or slow, the API still returns a template explanation, not an error. |

### A bug worth mentioning

After moving to Spring Boot 4, valid requests started returning `400`. The cause was Jackson 3's new default, `FAIL_ON_NULL_FOR_PRIMITIVES=true`, which rejects omitted primitive fields. The fix was to make optional request fields nullable wrappers with explicit defaults in the record's compact constructor, rather than flipping a global flag.

### An AI failure worth mentioning

The first prompt let the model paraphrase freely, and it turned "80 hours **per month**" into "80 hours **for the next 30 days**", which would mislead an applicant. Three layers fixed it: deterministic facts in the prompt, explicit constraints, and a post-generation validator with a template fallback.

## Tech stack

- **Backend:** Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Validation, Actuator), Flyway, PostgreSQL 17
- **Messaging:** Apache Kafka 3.9 (KRaft), Spring for Apache Kafka
- **AI:** Ollama with llama3.2:3b, running locally (no API keys, and no data leaves the machine)
- **Frontend:** React 19, TypeScript, Vite
- **Testing:** JUnit 5, AssertJ, MockMvc, Testcontainers, Awaitility (**39 tests**)
- **Infrastructure:** Docker (multi-stage builds), Kubernetes on kind, nginx, GitHub Actions CI

## Run it

### Option 1: Local development

Prerequisites: Java 21, Docker Desktop and Node 22. Ollama is optional.

```bash
# Backend: Spring Boot starts Postgres and Kafka from compose.yaml automatically
cd eligibility-service
./mvnw spring-boot:run

# Frontend (second terminal)
cd web
npm install
npm run dev          # http://localhost:5173

# Optional: plain-language explanations
brew install ollama && brew services start ollama
ollama pull llama3.2:3b
```

### Option 2: The full stack on Kubernetes (kind)

```bash
brew install kind kubectl
./infra/deploy-kind.sh   # builds the images, creates the cluster, deploys everything
# http://localhost:8081
kubectl -n eligibility get pods
```

Clean up with `kind delete cluster --name eligibility`.

### Tests

```bash
cd eligibility-service
./mvnw test   # needs Docker running, for Testcontainers
```

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/determinations` | Evaluate an applicant. Returns `201`, a `Location` header and a readable case number (`CASE-2026-001001`). |
| `GET` | `/api/determinations?limit=20` | Recent determinations, newest first (limit clamped to 1–100) |
| `GET` | `/api/determinations/{id}` | One determination |
| `GET` | `/api/determinations/{id}/notice` | The verification notice, created asynchronously through Kafka |
| `GET` | `/api/determinations/{id}/explanation` | Plain-language explanation (`source`: `AI` or `TEMPLATE`) |
| `GET` | `/actuator/health/{liveness,readiness}` | Kubernetes probes |

Example:

```bash
curl -X POST localhost:8080/api/determinations \
  -H "Content-Type: application/json" \
  -d '{"age":30,"inExpansionGroup":true,"activity":{"monthlyIncome":600}}'
```

## Project structure

```
eligibility-service/   Spring Boot service
  rules/               Rules engine (framework-free)
  api/                 REST controllers, DTOs, service layer
  persistence/         JPA entities and repositories
  events/              Outbox, Kafka publisher, topic config
  notice/              Kafka consumer and notice API
  explain/             LLM explainer, prompt builder, output guard
web/                   React + TypeScript dashboard
infra/                 kind cluster config, Kubernetes manifests, deploy script
docs/rules.md          The rules spec this engine implements
```

## Roadmap

- [ ] Terraform for AWS (EKS or ECS, RDS, MSK)
- [ ] Authentication and role-based access for caseworkers
- [ ] Multiple outbox pollers with `SELECT ... FOR UPDATE SKIP LOCKED`, or Debezium CDC
- [ ] Dead-letter topic for poison messages
- [ ] Persistent volumes and Helm chart

## License

MIT
