# Payment Reconciliation Service

A REST service that matches incoming payments to open invoices.

**Status:** project skeleton. API versioning, error handling and Swagger UI are in place; the
reconciliation features are designed but not built yet. See [the roadmap](docs/ROADMAP.md).

> **No authentication.** It is out of scope for now ([ADR 0001](docs/adr/0001-defer-authentication.md)),
> so anyone who can reach the service can call it. Do not expose it to an untrusted network.

## Stack

Java 21, Spring Boot 4.2, MySQL with Flyway, springdoc-openapi, JUnit 5 with H2 for tests.

## Run locally

You need JDK 21 or later and MySQL on `localhost:3306`. The `local` profile creates the
`payment_reconciliation` database if it is missing. Set `DB_USERNAME` and `DB_PASSWORD` if yours
differ from the local defaults (see `.env.example`).

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
./mvnw test                 # tests use in-memory H2, no MySQL needed
```

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Health: <http://localhost:8080/actuator/health>

## Documentation

| Document | Contents |
|---|---|
| [docs/PRD.md](docs/PRD.md) | Goals, scope and business rules |
| [docs/DESIGN.md](docs/DESIGN.md) | Data model and API |
| [docs/ROADMAP.md](docs/ROADMAP.md) | Phases and status |
| [docs/adr/](docs/adr) | Design decisions |
| [CLAUDE.md](CLAUDE.md) | Architecture and conventions |

Work is tracked in Jira (project `PAYR`).

## Copyright and usage

© 2026 Tanmay Kulkarni. All rights reserved.

This project is published for demonstration and portfolio purposes only. The source is public so it can be read and evaluated, but no license is granted to copy, modify, redistribute or use it commercially without my written permission.

### Diligence statement

I used Claude (Anthropic) as an AI coding assistant for the code, tests and documentation in this project. I directed the design and scope, and I reviewed, edited and curated all AI-generated and co-created content. The result reflects my understanding, expertise and intended design. AI tools were instrumental in the process, but I take full responsibility for the code, its accuracy and its presentation. I make this disclosure in the interest of transparency and to acknowledge the evolving role of AI in software development.

## Contributing

This is a personal learning project, so I'm not looking for code contributions or pull requests. Issues, questions and suggestions are welcome: please open a GitHub issue.
