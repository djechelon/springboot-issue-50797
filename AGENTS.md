# AGENTS Guide

## Project Intent (Authoritative)
- This repository is a **minimal reproducible example (MRE)** for Spring Boot issue `#50797`.
- Primary goal: prove the same Spring Batch configuration works on `Spring Boot 4.0.6` and fails on `4.1.0` with only a version change.
- Keep all repository-facing artifacts in **English** (code, docs, commit messages, issue-facing notes).

## Current Repository Reality
- The repository now contains a runnable single-module Gradle MRE.
- Key files are present: `build.gradle`, `settings.gradle`, `gradle.properties`, `README.md`, `src/main`, `src/test`.
- `.gitignore` and existing wrapper files align with a **Gradle** workflow.

## Architecture Direction For The MRE
- Use a **single-module Gradle project** to keep the repro surface minimal.
- Target runtime/toolchain: **Java 25**.
- Base package for sample code: `org.zighinetto.springbatch`.
- Keep one focused batch configuration path (no extra layers unless required by the repro).
- Prefer deterministic startup behavior so maintainers can reproduce quickly.
- Separate only what helps diagnosis: app entrypoint, batch config, and a tiny verification test.

## Issue-Specific Batch Shape (Required)
- Model one batch job with a **single partitioned step** (partitioner + worker sub-step).
- A single partition is acceptable; the point is wiring, not throughput.
- Worker sub-step should be a simple chunk flow (`reader` -> `processor` -> `writer`).
- Domain can stay generic (numbers or similar) as long as read/process/write are observable.

## Required Spring Wiring For Repro
- Application must enable JDBC batch repositories with `@EnableJdbcJobRepository`.
- Application must also enable JPA repositories with `@EnableJpaRepositories`.
- Include at least one minimal `@Entity` to make JPA presence explicit in the sample.
- Include JDBC stack with in-memory H2 for reproducible startup.
- The bean defining the job must depend on Spring Batch `JobRepository` via constructor injection.
- Preferred style for that config class: Lombok + `final` fields + `@RequiredArgsConstructor`.
- Declare a bean of type `AsyncTaskExecutor` and associate it with the partitioned execution path.

## Repro Objective (Do Not Dilute)
- The key signal is startup behavior, not business logic or executor performance.
- With bug conditions, Spring Boot `4.1.0` should fail during full `ApplicationContext` startup (circular dependency path).
- Do not add workaround code that masks or resolves the Spring `4.1.0` failure.

## Version-Comparison Strategy
- Baseline run: `4.0.6` must pass with the chosen configuration.
- Regression run: bump only Spring Boot version to `4.1.0`; behavior must change to failure.
- Failure signal for regression: the **entire ApplicationContext fails to start** under bug conditions.
- Avoid mixing unrelated dependency or code changes between the two runs.
- Preferred git strategy: keep two branches where the only meaningful delta is Spring Boot version.
- Document exact reproduction steps and expected vs actual outcomes in `README.md`.

## Agent Working Rules In This Repo
- Do not invent architecture beyond what is needed for the repro.
- Do not "fix" the bug in sample code; preserve failing behavior for maintainers.
- Keep dependencies minimal and explicit; avoid optional starters unless they are required.
- When uncertain about issue-specific `@Configuration` requirements, ask the user or quote the issue text before coding.

## Evidence And Reference Inputs
- `LICENSE` (Unlicense).
- `.gitignore` (Gradle-oriented project signals).
- User-provided context: issue URL `https://github.com/spring-projects/spring-boot/issues/50797`.

## Practical Next Steps Agents Should Propose
1. Create `settings.gradle` and `build.gradle` for a minimal Spring Boot + Batch setup.
2. Add `src/main` app + focused batch `@Configuration` matching issue constraints.
3. Add one tiny test or runner assertion that demonstrates the version-sensitive behavior.
4. Write a concise `README.md` with exact commands for `4.0.6` and `4.1.0` reproduction.
5. Keep verification centered on `./gradlew test`.

