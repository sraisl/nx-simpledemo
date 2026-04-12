# Schritt 03: Backend-App erstellen

## Ziel

In diesem Schritt entsteht `apps/backend` als Spring-Boot-Anwendung mit Kotlin und Maven. Die App nutzt `backend-lib` direkt und stellt deren Demo-Daten über einen HTTP-Endpunkt bereit.

## Inhalt des Backends

Angelegt wurden:

- `apps/backend/pom.xml`
  - Maven-Modul für die Spring-Boot-App
- `apps/backend/project.json`
  - Nx-Projektdefinition mit `build`, `test`, `integration-test`, `serve` und `clean`
- `BackendApplication`
  - Spring-Boot-Einstiegspunkt
- `DemoOverviewController`
  - REST-Controller für `GET /api/demo/overview`
- `application.yml`
  - Basiskonfiguration der App

## Abhängigkeit zur Library

Das Backend ist auf zwei Ebenen an `backend-lib` gekoppelt:

- Maven-Dependency in `apps/backend/pom.xml`
- Nx-`implicitDependencies` in `apps/backend/project.json`

Damit ist sowohl fachlich als auch auf Workspace-Ebene klar, dass das Backend auf der Library aufbaut.

## Build-Reihenfolge an dieser Stelle

Ab diesem Schritt gilt für die JVM-Seite:

1. `backend-lib`
2. `backend`

Das muss beim Arbeiten über Nx nicht manuell gesteuert werden:

- `backend-lib:build` baut nur die Library
- `backend:build` nutzt den Maven-Reactor und baut `backend-lib` automatisch mit auf

## Teststrategie

Für das Backend wurde die Testtrennung jetzt explizit umgesetzt:

- Unit-Test:
  - `DemoOverviewControllerTest`
  - `@WebMvcTest` mit gemocktem `DemoOverviewService`
  - prüft Controller-Verhalten und JSON-Response ohne vollständigen App-Start
- Integrationstest:
  - `DemoOverviewControllerIT`
  - `@SpringBootTest(webEnvironment = RANDOM_PORT)`
  - startet die echte Anwendung und prüft den HTTP-Endpunkt gegen die echte Bean aus `backend-lib`

Maven trennt diese Ebenen so:

- `test` läuft über Surefire
- `integration-test` läuft über Failsafe im `verify`-Lebenszyklus

Wichtig:

- weil das Backend über Maven-Reactor mit `backend-lib` gebaut wird, laufen bei Backend-Targets auch die vorgelagerten Builds der Library mit
- die eigentliche Trennung im Backend selbst ist trotzdem sauber: der Controller-Unit-Test läuft über Surefire, der echte HTTP-Test über Failsafe

## Nx-Targets

Die wichtigsten Targets sind:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run backend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:integration-test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:build --outputStyle=stream
```

Zusätzlich steht zum lokalen Start bereit:

```sh
mise exec -- pnpm nx run backend:serve
```

Dabei installiert der Target zuerst `backend-lib` in das lokale Maven-Repository und startet danach die Spring-Boot-App direkt aus `apps/backend`. Das vermeidet den typischen Fehler, dass `spring-boot:run` auf dem Parent-POM keine `main`-Klasse findet.

## Erwartetes Verhalten

Nach erfolgreichem Start liefert das Backend:

- `GET /api/demo/overview`

mit einem JSON-Payload aus der Library, inklusive:

- `productName`
- `headline`
- `summary`
- `status`
- `metrics`
- `highlights`

## Ergebnis nach Schritt 03

Das Demo-Monorepo besitzt jetzt eine erste ausführbare Anwendung. `backend-lib` liefert die fachliche Grundlage, `backend` macht sie per REST zugänglich, und die Testbasis trennt bewusst zwischen schnellem Unit-Test und echtem Integrationslauf.
