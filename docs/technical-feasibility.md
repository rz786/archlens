# ArchLens — Technical Feasibility Plan

## 1. Purpose

Validate the technical assumptions behind ArchLens through focused, measurable proof-of-concept experiments before committing to the full product architecture.

The objective is to establish feasibility, identify limitations and reduce implementation risks.

## 2. Technical Baseline

| Component | Selected Approach |
|---|---|
| Language | Java 21 |
| Build | Maven |
| Architecture | Modular monolith |
| Source analysis | JavaParser and JavaSymbolSolver |
| Graph engine | Custom in-memory directed graph |
| Git integration | JGit |
| Testing | JUnit 6 and JaCoCo |
| Logging | SLF4J and Log4j2 JSON Template Layout |
| Exception handling | Typed exceptions and structured diagnostics |

JavaParser, JavaSymbolSolver and JGit remain subject to feasibility validation.

## 3. Proof-of-Concept Boundaries

The proof of concept will focus on the core analysis capabilities.

- Use controlled synthetic fixtures and permissively licensed public repositories.
- Produce machine-readable analysis results and verification reports.
- Keep analyzed repositories read-only.
- Follow the repository engineering standards.
- Avoid unnecessary infrastructure and abstractions.

The initial proof of concept excludes frontend development, database persistence, authentication, cloud deployment and production-ready APIs.

Browser-based UI validation is deferred to a subsequent development phase. NFR-10 remains a product requirement and is not validated by this proof of concept.

Before executing each experiment, define its versioned fixture inventory, supported scenarios, independently labeled expected results and evaluation rules. Classify scenarios as supported, essential or investigative:

- **Supported:** Within the defined feasibility scope and evaluated against applicable acceptance criteria.
- **Essential:** Supported Spring injection scenarios that MUST all pass POC-03.
- **Investigative:** Explored for behavior and limitations without being counted as supported unless explicitly added to the inventory before executing the experiment.

These classifications apply only to the initial feasibility phase; they do not narrow the product requirements. In particular, profiles, conditional beans and custom composed annotations remain in the overall product scope.

## 4. Feasibility Experiments

### POC-01 — Repository and Source Discovery

**Objective:** Validate Java source discovery and parsing for Maven projects.

Experiments:

- Discover single-module and multi-module Maven projects.
- Identify Java source directories.
- Extract packages, classes, interfaces, fields, methods and annotations.
- Handle malformed source files through structured diagnostics.

Controlled fixtures: single- and multi-module projects; expected packages, classes, interfaces, records, enums, constructors, fields, methods and annotations; and malformed files with expected diagnostics. Independently label expected declarations and confirm unaffected files remain analyzable.

Acceptance criteria:

- Discover all expected declarations in controlled fixtures.
- Successfully analyze the public Spring Petclinic source tree.
- Report parsing failures without terminating unaffected analysis.

### POC-02 — Java Symbol Resolution

**Objective:** Validate JavaParser and JavaSymbolSolver for semantic dependency analysis.

Experiments:

- Resolve types across packages and Maven modules.
- Identify inheritance and interface implementations.
- Resolve supported generic types and overloaded methods.
- Handle missing external dependencies.

Controlled fixtures: cross-package and cross-module types, inheritance and interface implementations, supported generics and overloads, and missing dependencies. Label expected targets or unresolved diagnostics for each case.

Acceptance criteria:

- Correctly resolve at least 95% of independently labeled, supported symbol-resolution cases.
- Explicitly report unresolved symbols.
- Document unsupported constructs and classpath limitations.

Evaluate the Java Compiler API or Eclipse JDT if critical resolution requirements cannot be satisfied.

### POC-03 — Spring Dependency Resolution

**Objective:** Validate static discovery and resolution of Spring-managed dependencies.

Experiments:

- Discover Spring components and configuration classes.
- Analyze constructor, field and setter injection.
- Resolve interface-to-implementation relationships.
- Interpret @Bean, @Qualifier and @Primary.
- Investigate profiles, conditional beans and composed annotations.
- Recognize ambiguous and unresolved injection points.

Controlled essential fixtures: constructor, field and setter injection with unambiguous candidates, including supported `@Bean`, `@Qualifier` and `@Primary` cases. Also label ambiguous and unresolved injection cases, expected relationships and source evidence. Profiles, conditional beans and custom composed annotations are investigative in this phase.

Acceptance criteria:

- Correctly resolve all supported essential injection fixtures.
- Correctly identify intentionally ambiguous injection scenarios.
- Provide source evidence for resolved relationships.
- Document runtime-dependent behavior that cannot be resolved statically.

### POC-04 — Dependency Graph Engine

**Objective:** Validate the custom architecture graph and graph algorithms.

Experiments:

- Represent typed nodes and relationships.
- Discover incoming and outgoing dependencies.
- Calculate transitive dependencies.
- Detect circular dependencies.
- Identify dependency paths.
- Compare graph snapshots.

Controlled fixtures: empty, linear, branching and cyclic graphs, dependency paths and snapshot differences, with expected nodes, relationships, traversal results and evidence. Use reproducible generated scenarios and independent reference results.

Acceptance criteria:

- Pass all deterministic graph fixtures.
- Match independent reference results across 1,000 generated graph scenarios.
- Handle cyclic relationships without infinite traversal.
- Preserve source evidence associated with relationships.

### POC-05 — Static Application Flow

**Objective:** Validate endpoint discovery and static method-call analysis.

Experiments:

- Discover Spring MVC endpoints.
- Combine supported class-level and method-level mappings.
- Associate endpoints with controller methods.
- Identify statically resolvable method calls.
- Investigate interface dispatch and alternative call targets.
- Handle recursive calls safely.

Controlled fixtures: supported class-level and method-level mappings, calls across components, recursion and ambiguous dispatch. Label expected endpoints, resolved call relationships and possible targets.

Acceptance criteria:

- Discover all expected endpoints in supported controlled fixtures.
- Achieve at least 95% precision and recall for supported, labeled method-call relationships.
- Represent ambiguous call targets explicitly.
- Distinguish potential execution paths from actual runtime traces.

### POC-06 — Git-Aware Change Impact

**Objective:** Validate read-only Git revision analysis and architecture comparison.

Experiments:

- Discover local Git revisions using JGit.
- Identify added, modified, renamed and deleted files.
- Analyze source code from two revisions independently.
- Identify changed classes and methods.
- Compare architecture relationships.
- Identify potentially affected components and endpoints.

Controlled revision pairs: added, modified, renamed and deleted files, changed classes and methods, relationship differences and impacts. Label expected changes and supporting paths; verify the branch, working tree and index remain unchanged.

Acceptance criteria:

- Match expected results in controlled revision pairs.
- Provide dependency paths supporting impact findings.
- Preserve the checked-out branch, working tree and Git index.
- Document limitations in semantic change detection.

## 5. Performance Evaluation

The following are candidate targets for the full analysis engine, subject to feasibility benchmarking.

| Metric | Target |
|---|---|
| Source analysis | 10,000 Java classes within 60 seconds |
| Graph capacity | 100,000 relationships |
| Typical bounded dependency query | Under 200 milliseconds |
| Analysis engine heap | Under 4 GB |

Record hardware specifications, dataset characteristics, JVM configuration and measurement methodology.

Do not claim performance targets have been achieved without measured evidence.

## 6. Verification Strategy

Use complementary verification approaches:

- Synthetic Java and Spring Boot projects with independently defined expected results.
- Public, permissively licensed repositories such as Spring Petclinic.
- Reference comparisons using Java compiler capabilities, ArchUnit, Spring ApplicationContext and native Git where appropriate.

The target application MUST NOT be executed by the analyzer. Controlled fixture execution MAY be used independently to establish verification ground truth.

All experiments MUST include applicable unit tests, integration tests and documented limitations.

### 6.1 Measurement

- **Symbol-resolution success rate:** correctly resolved supported labeled cases divided by all supported labeled resolution cases. A wrong or missing target is a failure; unresolved and unsupported cases are separately checked for the expected diagnostics.
- **Method-call precision and recall:** compare resolved call relationships identified by caller, call site and target with independently labeled supported relationships. TP is a correctly reported relationship, FP is a reported relationship absent from the labels, and FN is a labeled relationship not reported as resolved. Precision is TP / (TP + FP); recall is TP / (TP + FN). A wrong target contributes both an FP and an FN. Possible or ambiguous targets are assessed separately and are not presented as resolved; failing to resolve a labeled resolved relationship is an FN.
- **Other success rates:** passed labeled cases divided by all applicable labeled cases, using the pass condition specified in the fixture inventory. Rates are reporting measures unless an existing acceptance criterion specifies a gate.

Aggregate relationship metrics from raw counts rather than averaging percentages. Record counts, fixture-set version, supported scope and exclusions. A metric with an empty denominator is not evaluated, not 100%; missing or unevaluated required cases cannot satisfy a gate. The existing all-case criteria and the 1,000-scenario graph comparison remain mandatory.

## 7. Development Sequence

The absence of a Maven foundation is intentional at this stage. Maven initialization remains the first implementation milestone and requires an approved implementation plan.

| Phase | Scope |
|---|---|
| 1 | Maven foundation, testing and JSON logging |
| 2 | POC-01 and POC-02 |
| 3 | POC-03 |
| 4 | POC-04 |
| 5 | POC-05 |
| 6 | POC-06 |
| 7 | Consolidated feasibility review |

Each phase requires an approved implementation plan and verified results before proceeding.

## 8. Feasibility Results

Record the following for each experiment:

- Experiment identifier and objective.
- Implementation approach.
- Test fixtures and expected results.
- Actual verification results.
- Performance measurements, where applicable.
- Known limitations.
- Recommended technical decisions.

Each experiment MUST also have a machine-readable JSON result with this minimal, implementation-independent structure:

```json
{
  "experimentId": "POC-01",
  "objective": "string",
  "approach": "string",
  "fixtureSet": {
    "version": "string",
    "inventory": "string",
    "supportedScope": "string",
    "exclusions": ["string"]
  },
  "criteria": [
    {
      "name": "string",
      "status": "not_evaluated",
      "threshold": null,
      "counts": null,
      "result": null
    }
  ],
  "limitations": ["string"],
  "recommendation": "string"
}
```

The inventory identifies the fixtures and their expected results. Each criterion status is `passed`, `failed` or `not_evaluated`. Record the applicable threshold and raw counts needed to reproduce a calculated result; use `null` when not applicable or not yet available. Include performance measurements when applicable. The example shows the contract, not an actual result.
