# ArchLens Development Instructions

## Project Context

ArchLens is an offline architecture exploration tool for understanding Java and Spring Boot applications through static source analysis, dependency visualization, application flow exploration and Git-aware change impact analysis.

Follow the approved requirements, engineering standards and architecture decisions documented in `docs/`.

## Development Workflow

Follow **Understand → Plan → Execute → Verify**.

- Understand the requirements and existing implementation before proposing changes.
- Present an implementation and verification plan.
- Obtain explicit approval before modifying files.
- Implement only the approved scope.
- Verify changes and report actual results, limitations and unresolved issues.
- Obtain human acceptance before committing, pushing or merging.

## Architecture and Code Quality

- Use Java 21 and Maven.
- Maintain a modular monolith with clear separation of responsibilities.
- Prefer simple, maintainable solutions over unnecessary abstractions.
- Reuse existing components and established conventions where appropriate.
- Justify new dependencies and significant architectural decisions.
- Never modify the source repositories being analyzed.

## Testing

- Use the latest stable, compatible JUnit 6 release.
- Include meaningful tests for new and modified behavior.
- Cover normal, boundary and failure scenarios.
- Prefer deterministic tests and controlled fixtures.
- Use JaCoCo to measure code coverage.
- Never weaken or disable tests to make verification pass.

## Logging

- Use SLF4J with Log4j2 JSON Template Layout.
- Produce structured JSON logs with appropriate severity levels and operational context.
- Use `analysisId` to correlate analysis operations.
- Never log credentials, secrets or sensitive source contents.

## Exception Handling

- Use meaningful typed exceptions.
- Preserve original exception causes where appropriate.
- Handle exceptions at the appropriate application boundary.
- Never silently swallow exceptions.
- Represent expected analysis uncertainty and recoverable failures as structured diagnostics.
- Continue unaffected analysis after recoverable failures when isolation is safe and remaining results can be reported accurately; otherwise fail at the appropriate boundary.
- Use centralized exception handling for REST APIs.

## Configuration and Dependencies

- Manage dependency versions centrally through Maven.
- Use stable and compatible dependencies.
- Externalize environment-specific configuration.
- Avoid hardcoded credentials and machine-specific paths.
- Preserve offline operation.

## Version Control and Documentation

- Follow Gitflow and Semantic Versioning.
- Keep changes focused and maintain the changelog.
- Update relevant documentation when behavior or architecture changes.
- Do not commit, push, merge or publish without explicit authorization.

## Verification

- Run applicable build, test and quality checks.
- Report verification failures and checks that could not be completed.
- Do not claim successful verification without evidence.
- Stop and request clarification when requirements conflict or essential decisions are missing.
