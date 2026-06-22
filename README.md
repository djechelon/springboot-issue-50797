# Spring Boot Issue 50797 - Minimal Reproducible Example

This repository contains a minimal Spring Batch setup designed to reproduce Spring Boot issue [#50797](https://github.com/spring-projects/spring-boot/issues/50797).

## Goal

Show that the same Spring Batch configuration:

- starts correctly with Spring Boot `4.0.6`
- fails during full `ApplicationContext` startup with Spring Boot `4.1.0`

Only the Spring Boot version should change between baseline and regression runs.

## Repro Shape

The sample defines:

- one batch job
- one partitioned master step (single partition)
- one worker chunk step (`reader -> processor -> writer`)
- JDBC batch repositories (`@EnableJdbcJobRepository`)
- JPA repositories enabled (`@EnableJpaRepositories`)
- one sample JPA entity used only to activate JPA scanning
- H2 in-memory datasource
- a dedicated `AsyncTaskExecutor` bound to partitioned execution
- job configuration class using constructor injection (`JobRepository`, Lombok `@RequiredArgsConstructor`)

## Verify Baseline (`4.0.6`)

Run tests:

```powershell
./gradlew test
```

Expected: test suite passes and `ApplicationContext` starts.

## Verify Regression (`4.1.0`)

1. Change `springBootVersion` in `gradle.properties` from `4.0.6` to `4.1.0`.
2. Run tests again:

```powershell
./gradlew test
```

Expected under bug conditions: full `ApplicationContext` startup fails (circular dependency path).

## Branch Strategy

Recommended workflow for maintainers:

- branch `boot-4.0.6` -> passing baseline
- branch `boot-4.1.0` -> failing regression

The only meaningful code delta should be Spring Boot version.

