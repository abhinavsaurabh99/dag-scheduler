# DAG Scheduler (Java + Gradle)

This project contains:

- A lightweight **Computation DAG** executor that runs configured tasks respecting dependencies and supports parallel execution.
- A simple **Workflow DAG / Orchestrator** that reads JSON workflows and executes steps with retries, failure handling and hooks.
- A demonstration `Main` that shows both usages.

## Build

```bash
./gradlew build
```

## Run

```bash
./gradlew run
```
