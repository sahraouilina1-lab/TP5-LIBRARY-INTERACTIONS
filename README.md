# TP 5 – Sequence Diagrams and Code

Based on the supplied TP 4 project. Maven project targeting Java 17.

## Run tests
```bash
mvn test
```

## Contents
- `src/main/java/library/model`: TP 4 domain model extended with suspension and reservation states.
- `src/main/java/library/service`: Catalog, MemberRegistry, LoanService, ReservationService and mail adapters.
- `src/test/java`: model and service tests using `TestClock` and `FakeMailer`.
- `uml`: four PlantUML sequence diagrams.
- `ANSWERS.md`: Part E consistency tables and questions (a)–(g).

## PlantUML exports
Both `.puml` sources and PNG previews are included in `uml/`. If PlantUML is installed, regenerate the PNGs with:
```bash
plantuml -tpng uml/*.puml
```
