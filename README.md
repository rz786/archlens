# ArchLens

ArchLens is an open-source architecture exploration tool designed to help developers understand complex and unfamiliar Java and Spring Boot applications.

It aims to transform source code into meaningful, navigable architecture and dependency graphs through static analysis.

## Project Status

**Early Development — Technical Feasibility**

ArchLens is currently in the proof-of-concept phase. Core technical capabilities are being evaluated before full product implementation. The Maven foundation, test setup and structured JSON logging are in place; no analysis functionality is implemented yet.

## Objectives

- Simplify understanding of unfamiliar and legacy codebases.
- Automatically discover and visualize application architecture.
- Explain complex dependencies between application components.
- Explore potential application execution paths.
- Identify architectural impacts of code changes.
- Provide evidence-backed analysis results.

## Planned Capabilities

| Capability | Description |
|---|---|
| Architecture Explorer | Interactive module, package, class and method-level visualization. |
| Dependency Explorer | Java and Spring dependency discovery, traversal and cycle detection. |
| Application Flow Explorer | Static endpoint discovery and potential method-call paths. |
| Git Impact Analysis | Architecture comparison and potential change impact analysis across revisions. |

## Design Principles

- Offline-first operation.
- Read-only analysis of target repositories.
- Deterministic and evidence-backed results.
- Explicit representation of analysis uncertainty.
- Modular and maintainable architecture.
- No dependency on AI models or external services.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Build | Maven |
| Architecture | Modular monolith |
| Source analysis | JavaParser and JavaSymbolSolver |
| Graph engine | Custom in-memory graph |
| Git integration | JGit |
| Testing | JUnit 6 |
| Code coverage | JaCoCo |
| Logging | SLF4J and Log4j2 JSON Template Layout |

Source analysis and Git integration libraries remain subject to technical feasibility validation.

## Getting Started

### Prerequisites

- Java 21 (`JAVA_HOME` must point to a JDK 21 installation)
- Git

Maven does not need to be installed; the Maven Wrapper downloads the pinned, checksum-verified Maven version.

### Clone the Repository

```bash
git clone https://github.com/rz786/archlens.git
cd archlens
```

### Build and Test

```bash
./mvnw clean verify        # Linux/macOS
mvnw.cmd clean verify      # Windows
```

The build enforces Java 21, runs unit tests (Surefire) and integration tests (Failsafe), and produces JaCoCo coverage reports. After dependencies have been downloaded once, add `-o` to build offline.

| Output | Location |
|---|---|
| Unit test reports | `target/surefire-reports` |
| Integration test reports | `target/failsafe-reports` |
| Unit test coverage | `target/site/jacoco/index.html` |
| Integration test coverage | `target/site/jacoco-it/index.html` |

### Logging

ArchLens writes structured JSON logs to standard output. The log level defaults to `INFO` and can be overridden with `-Darchlens.log.level=DEBUG`.

## Documentation

| Document | Description |
|---|---|
| [Product Requirements](docs/requirements.md) | Product objectives, scope and functional requirements. |
| [Engineering Standards](docs/engineering-standards.md) | Architecture, testing, logging and development standards. |
| [Technical Feasibility Plan](docs/technical-feasibility.md) | Proof-of-concept experiments and acceptance criteria. |
| [Development Instructions](AGENTS.md) | Repository-wide development guidance. |

## Development Workflow

ArchLens follows an Understand → Plan → Execute → Verify development workflow.

The project uses Gitflow for branching and Semantic Versioning for releases.

All contributions must follow the documented engineering standards and applicable verification requirements.

## License

ArchLens is licensed under the [Apache License 2.0](LICENSE).
