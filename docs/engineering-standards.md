# ArchLens — Engineering Standards

## 1. Purpose and Scope

These standards establish consistent engineering practices for developing, testing and maintaining ArchLens.

They apply to all contributions, whether developed manually or with AI assistance.

- **MUST:** Mandatory requirement.
- **SHOULD:** Recommended practice unless a justified exception exists.
- **MAY:** Optional practice.

## 2. Technology Baseline

| Component | Standard |
|---|---|
| Language | Java 21 |
| Build management | Maven |
| Architecture | Modular monolith |
| Unit testing | JUnit Jupiter 6 |
| Code coverage | JaCoCo |
| Logging facade | SLF4J |
| Logging implementation | Log4j2 |
| Log format | JSON Template Layout |
| Version control | Git |
| Branching strategy | Gitflow |
| Versioning | Semantic Versioning |

Dependencies MUST use stable, compatible releases with explicitly managed versions. Pre-release dependencies require approval.

## 3. Architecture and Design

- Maintain clear module boundaries and separation of responsibilities.
- Keep core analysis logic independent of presentation and infrastructure.
- Prefer composition and straightforward designs over unnecessary abstractions.
- Introduce dependencies and architectural patterns only when justified.
- Preserve offline operation.
- Treat analyzed repositories as read-only.
- Document significant architectural decisions.

## 4. Java Coding Standards

- Follow established Java naming and formatting conventions.
- Use descriptive names that communicate intent.
- Keep classes and methods focused on clear responsibilities.
- Prefer type-safe implementations and immutable data where appropriate.
- Avoid duplicated logic, unnecessary complexity and unused code.
- Document non-obvious behavior, assumptions and public contracts.
- Do not add comments that merely repeat the implementation.

## 5. Testing

### 5.1 Unit Testing

- Use the latest stable, compatible JUnit 6 release.
- Include tests for new and modified behavior.
- Cover applicable normal, boundary and failure scenarios.
- Use parameterized tests for repeated input scenarios.
- Prefer deterministic tests with meaningful assertions.
- Use mocking only when necessary to isolate behavior.

### 5.2 Integration Testing

- Verify interactions between application components.
- Use controlled, reproducible test fixtures.
- Separate integration tests from unit tests using Maven Surefire and Failsafe.
- Do not depend on external services or real user data.

### 5.3 Code Coverage

- Generate coverage reports using JaCoCo.
- Target at least 80% line coverage for core analysis modules.
- Prioritize meaningful behavioral and branch coverage over coverage percentages alone.
- Do not exclude production code solely to improve coverage results.

## 6. Logging

### 6.1 Logging Framework

- Use SLF4J as the application logging facade.
- Use Log4j2 as the logging implementation.
- Configure JSON Template Layout for structured application logs.
- Avoid direct console output for application logging.

### 6.2 Structured Log Fields

Application logs MUST follow a consistent JSON structure.

| Field | Purpose |
|---|---|
| timestamp | Event timestamp in UTC |
| level | Log severity |
| service | Application identifier |
| logger | Logger or component name |
| event | Stable event identifier |
| message | Human-readable event description |
| analysisId | Analysis correlation identifier, when applicable |
| exception | Structured exception details, when applicable |

Additional fields MAY provide relevant operational context.

### 6.3 Log Levels

| Level | Usage |
|---|---|
| TRACE | Detailed diagnostic information |
| DEBUG | Development and troubleshooting information |
| INFO | Significant application lifecycle and operation events |
| WARN | Recoverable failures or unexpected conditions |
| ERROR | Failures preventing successful operation |

### 6.4 Logging Practices

- Use parameterized logging messages.
- Include sufficient context to investigate failures.
- Correlate related analysis events using `analysisId`.
- Avoid duplicate exception logging across application layers.
- Do not log credentials, secrets, personal data or unnecessary source-code contents.
- Validate that application log output conforms to the defined JSON structure.

## 7. Exception Handling

- Use meaningful exception types for exceptional failures.
- Preserve the original cause when wrapping exceptions.
- Catch specific exceptions where practical.
- Handle exceptions at the appropriate application boundary.
- Do not silently swallow exceptions.
- Do not use exceptions for ordinary control flow.
- Return clear and actionable error messages.
- Avoid exposing internal stack traces through user-facing interfaces.

### 7.1 Analysis Diagnostics

Expected analysis limitations MUST be distinguished from exceptional failures.

Unresolved symbols, ambiguous dependencies, unsupported static-analysis constructs and recoverable analysis failures MUST be recorded as structured diagnostics.

After a recoverable source-analysis failure, unaffected analysis MUST continue when the failure can be safely isolated and the remaining results can be reported accurately. Otherwise, fail at the appropriate boundary with a meaningful exception and preserve the original cause where applicable. Incomplete results MUST be communicated.

### 7.2 API Error Handling

When REST APIs are introduced:

- Use centralized exception handling.
- Return consistent error responses using Problem Details.
- Use appropriate HTTP status codes.
- Include `analysisId` for analysis correlation where applicable.
- Keep internal exception details out of client responses.

## 8. Configuration Management

- Externalize environment-specific configuration.
- Provide documented configuration defaults.
- Validate required configuration before use.
- Do not hardcode credentials or machine-specific paths.
- Maintain portable configuration across supported environments.

## 9. Dependency Management

- Manage dependency and plugin versions centrally through Maven.
- Prefer compatible dependency management BOMs where appropriate.
- Justify new dependencies and version upgrades.
- Avoid redundant libraries.
- Preserve required open-source license notices.
- Ensure builds are reproducible.

## 10. Version Control

- Follow Gitflow using main, develop and feature branches.
- Create feature branches from develop.
- Submit changes through pull requests.
- Keep commits focused and use descriptive commit messages.
- Follow Semantic Versioning for releases.
- Maintain CHANGELOG.md for notable changes.
- Do not commit generated build artifacts, credentials or machine-specific configuration.

## 11. Build and Verification

The standard Maven verification command is:

`mvn clean verify`

Use the Maven Wrapper when available.

Before accepting changes:

- Verify compilation.
- Execute applicable unit and integration tests.
- Generate and review coverage reports.
- Review applicable code quality checks.
- Resolve blocking failures.
- Document any verification limitations.

## 12. Documentation

- Maintain an accurate README.
- Keep product requirements and technical feasibility documentation current.
- Record significant architectural decisions.
- Update documentation when behavior, configuration or architecture changes.
- Avoid duplicating authoritative requirements across documents.

## 13. Definition of Done

A change is complete when:

- Approved requirements are satisfied.
- Implementation remains within the approved scope.
- Applicable tests pass.
- Coverage requirements are satisfied.
- Logging and exception-handling standards are followed.
- Relevant documentation is updated.
- Verification results and limitations are reported.
- The developer has reviewed and accepted the changes.
