# ArchLens — Product Requirements

## 1. Product Overview

ArchLens is an offline architecture exploration tool designed to help developers understand unfamiliar and complex Java and Spring Boot applications.

It provides interactive architecture visualization, dependency exploration, static application flow analysis and Git-aware change impact analysis.

## 2. Objectives

- Simplify understanding of unfamiliar and legacy codebases.
- Automatically discover and visualize application architecture.
- Explain relationships between application components.
- Help developers investigate complex dependencies.
- Identify potential architectural impacts of code changes.
- Provide source-code evidence supporting analysis results.

## 3. Target Users

- Software developers
- Software architects
- Technical leads
- Code reviewers

## 4. Supported Scope

- Java applications using Maven.
- Single-module and multi-module projects.
- Spring Boot applications.
- Local source directories and Git repositories.
- Static source analysis without executing the target application.
- Offline operation without external services or AI models.

## 5. Functional Requirements

### 5.1 Repository Analysis

| ID | Requirement |
|---|---|
| RA-01 | Import and analyze local Maven projects. |
| RA-02 | Discover Maven modules and Java source directories. |
| RA-03 | Identify packages, classes, interfaces, records and enums. |
| RA-04 | Discover methods, constructors, fields and annotations. |
| RA-05 | Resolve available Java types and symbols. |
| RA-06 | Report parsing failures and unresolved symbols. |

### 5.2 Spring Dependency Resolution

| ID | Requirement |
|---|---|
| SR-01 | Discover Spring-managed components. |
| SR-02 | Analyze constructor, field and setter injection. |
| SR-03 | Discover beans declared through configuration classes and factory methods. |
| SR-04 | Interpret supported qualifier and primary bean declarations. |
| SR-05 | Analyze supported profile and conditional bean declarations. |
| SR-06 | Recognize custom composed Spring annotations. |
| SR-07 | Identify interface-to-implementation relationships. |
| SR-08 | Recognize Spring Data repository interfaces. |
| SR-09 | Identify ambiguous and unresolved injection points. |

### 5.3 Architecture Explorer

| ID | Requirement |
|---|---|
| AE-01 | Generate application-level architecture views. |
| AE-02 | Visualize Maven module and package relationships. |
| AE-03 | Visualize class and interface relationships. |
| AE-04 | Provide method-level relationship views. |
| AE-05 | Support interactive navigation, filtering and search. |
| AE-06 | Support progressive drill-down between architecture levels. |
| AE-07 | Display source evidence supporting discovered relationships. |

### 5.4 Dependency Explorer

| ID | Requirement |
|---|---|
| DE-01 | Identify direct incoming and outgoing dependencies. |
| DE-02 | Identify transitive dependencies. |
| DE-03 | Detect circular dependencies. |
| DE-04 | Identify dependency paths between components. |
| DE-05 | Support configurable traversal depth. |
| DE-06 | Calculate component coupling metrics. |
| DE-07 | Distinguish resolved, possible and unresolved relationships. |

### 5.5 Application Flow Explorer

| ID | Requirement |
|---|---|
| FE-01 | Discover Spring MVC REST endpoints. |
| FE-02 | Resolve supported class-level and method-level request mappings. |
| FE-03 | Associate endpoints with controller methods. |
| FE-04 | Identify statically resolvable method calls. |
| FE-05 | Visualize potential controller, service and repository interactions. |
| FE-06 | Represent possible alternative execution paths. |
| FE-07 | Identify supported database and external service interactions. |
| FE-08 | Generate interactive potential application flow diagrams. |

### 5.6 Git-Aware Change Impact Analysis

| ID | Requirement |
|---|---|
| GI-01 | Discover local Git branches, tags and commits. |
| GI-02 | Compare two repository revisions. |
| GI-03 | Identify added, modified, renamed and deleted source files. |
| GI-04 | Identify changed classes and methods. |
| GI-05 | Compare architecture graphs between revisions. |
| GI-06 | Identify added and removed dependency relationships. |
| GI-07 | Identify potentially affected components and endpoints. |
| GI-08 | Explain dependency paths supporting impact findings. |
| GI-09 | Generate architecture change reports without modifying the target repository. |

## 6. Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-01 | Operate locally without requiring internet connectivity. |
| NFR-02 | Treat analyzed repositories as read-only. |
| NFR-03 | Produce deterministic results for identical inputs and configuration. |
| NFR-04 | Provide source evidence for resolved relationships. |
| NFR-05 | Explicitly communicate incomplete or uncertain analysis results. |
| NFR-06 | Support recoverable analysis failures through structured diagnostics. |
| NFR-07 | Maintain clear separation between analysis and presentation components. |
| NFR-08 | Follow the repository engineering standards. |
| NFR-09 | Support analysis of large codebases within documented resource limits. |
| NFR-10 | Provide a navigable browser-based user interface. |

## 7. Analysis Accuracy and Limitations

Static analysis cannot always determine actual runtime behavior.

Relationships MUST be classified as:

- **Resolved:** Supported by available source and configuration evidence within the supported analysis scope.
- **Possible:** Multiple candidate relationships or conditional behavior exist.
- **Unresolved:** Available information is insufficient to determine the relationship.

The application MUST NOT present inferred execution paths as verified runtime traces.

Unsupported constructs and analysis limitations MUST be communicated to users.

## 8. Out of Scope

- AI-powered analysis and natural-language question answering.
- Runtime instrumentation and distributed tracing.
- Automated source-code modifications or refactoring.
- Security and vulnerability scanning.
- Non-Java language support.
- Gradle project support.
- Cloud hosting and external repository integrations.

## 9. Development Scope

The initial development phase is limited to technical feasibility experiments.

Browser-based UI validation is deferred to a subsequent development phase; NFR-10 remains a product requirement.

The full product will be developed incrementally after reviewing proof-of-concept results and approving subsequent implementation plans.

Detailed experiments, measurable acceptance criteria and feasibility gates are defined in `technical-feasibility.md`.

## 10. Related Documents

- [Engineering Standards](engineering-standards.md)
- [Technical Feasibility Plan](technical-feasibility.md)
- [Development Instructions](../AGENTS.md)
