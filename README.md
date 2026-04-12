# nx-simpledemo

Ein schrittweise aufgebautes Nx-Monorepo-Beispiel mit diesen Zielprojekten:

- `frontend`: React + TypeScript
- `backend`: Spring Boot + Kotlin + Maven
- `backend-lib`: Kotlin-/Spring-basierte Backend-Library mit Maven

Rahmenbedingungen:

- kein `Nx Cloud`
- JavaScript/TypeScript-Tooling mit `pnpm`
- lokale Werkzeugversionen per `mise`
- konservative LTS-Basis statt bleeding edge

## Aktueller Stand

Das Demo-Repository ist funktional aufgebaut und enthält bereits alle geplanten Hauptbausteine:

- `Node 22 LTS`, `pnpm 10`, `Java 21 LTS`, `Maven 3.9.x` per `.mise.toml`
- `Nx`-Workspace ohne `Nx Cloud`
- `backend-lib` als Spring-Boot-/Kotlin-/Maven-Library im Verzeichnis `libs/backend-lib`
- `backend` als Spring-Boot-/Kotlin-/Maven-App im Verzeichnis `apps/backend`
- `backend` hat eine Nx-`implicitDependencies`-Beziehung zu `backend-lib`
- `frontend` als React-/TypeScript-/Vite-App im Verzeichnis `apps/frontend`
- `frontend` hat eine Nx-`implicitDependencies`-Beziehung zu `backend`
- dokumentierte Build-Reihenfolge
- dokumentierten `nx affected`-Workflow
- dokumentierten lokalen Dev-Workflow

## Schritt-für-Schritt-Dokumentation

- [01 - Nx-Workspace einrichten](docs/steps/01-nx-workspace.md)
- [02 - Backend-Library erstellen](docs/steps/02-backend-lib.md)
- [03 - Backend-App erstellen](docs/steps/03-backend.md)
- [04 - Frontend-App erstellen](docs/steps/04-frontend.md)
- [05 - Nx affected vorbereiten](docs/steps/05-nx-affected.md)
- [06 - Lokalen Dev-Workflow nutzen](docs/steps/06-local-dev-workflow.md)
- [07 - GitHub Actions CI einrichten](docs/steps/07-github-actions-ci.md)

## Build-Reihenfolge

Die fachlich sinnvolle Reihenfolge ist:

1. `backend-lib`
2. `backend`
3. `frontend`

Warum:

- `backend` braucht `backend-lib` als Maven-Dependency und fachliche Grundlage
- `frontend` hängt in Nx implizit vom `backend` ab und nutzt dessen API

Wichtig:

- über die definierten Nx-Targets musst du diese Reihenfolge nicht manuell einhalten
- `backend:build` baut `backend-lib` mit
- `frontend:build` zieht zuerst `backend:build` nach und dadurch indirekt auch `backend-lib`

## Wichtige Befehle

Alle Befehle sollten mit den im Repo gepinnten Werkzeugen laufen:

```sh
mise install
mise exec -- pnpm nx --version
```

Nx-Kommandos sollten in diesem Repo ebenfalls über `mise exec -- pnpm ...` ausgeführt werden, damit immer die Projektversionen genutzt werden.

## Nx affected

`nx affected` ist jetzt für dieses Repo sinnvoll nutzbar, weil ein lokales Git-Repository initialisiert wurde.

Typische Beispiele:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=main --head=HEAD
env NX_DAEMON=false mise exec -- pnpm nx affected -t test --base=main --head=HEAD
env NX_DAEMON=false mise exec -- pnpm nx affected -t lint --base=main --head=HEAD
```

Solange es lokal noch keinen Branch `main` oder keinen passenden Vergleichspunkt gibt, kann stattdessen auch direkt gegen einen Commit oder gegen den aktuellen Arbeitsbaum gearbeitet werden, zum Beispiel:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=HEAD~1 --head=HEAD
```

In diesem Demo gilt dabei fachlich:

- Änderungen an `libs/backend-lib` betreffen typischerweise auch `backend` und `frontend`
- Änderungen an `apps/backend` betreffen typischerweise auch `frontend`
- Änderungen an `apps/frontend` betreffen normalerweise nur `frontend`

## Lokaler Dev-Workflow

Empfohlene Reihenfolge für die lokale Entwicklung:

1. Backend starten
2. Frontend starten
3. API und UI im Browser prüfen
4. nach Änderungen gezielt `test`, `build` oder `nx affected` ausführen

Backend starten:

```sh
mise exec -- pnpm nx run backend:serve
```

Frontend starten:

```sh
mise exec -- pnpm nx run frontend:serve
```

Danach sind typischerweise erreichbar:

- Frontend: `http://localhost:4200`
- Backend-API: `http://localhost:8080/api/demo/overview`

Wichtig:

- das Frontend ruft lokal `/api/demo/overview` auf
- Vite proxyt `/api` standardmäßig zum Backend auf Port `8080`
- deshalb reicht es im Browser, nur das Frontend unter `http://localhost:4200` zu öffnen

Sinnvolle Prüfkommandos nach Änderungen:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run frontend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:integration-test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=HEAD~1 --head=HEAD
```

## GitHub Actions CI

Für die CI ist jetzt ein GitHub-Actions-Workflow unter `.github/workflows/ci.yml` vorhanden.

Wichtig dabei:

- kein eigener Container-Runner
- `ubuntu-latest` als GitHub-hosted Runner
- aktuelle GitHub-Actions-Majors für Checkout und Cache
- `mise` als gemeinsame Versionsquelle für lokale Entwicklung und CI
- `mise` wird in GitHub Actions explizit per `curl https://mise.run | sh` installiert
- `pnpm`-, Maven- und lokaler Nx-Cache ohne `Nx Cloud`

Der Workflow trennt zwei Fälle:

- Pull Requests gegen `main` oder `master`
  - `affected build`
  - `affected test`
- Pushes auf `main` oder `master`
  - vollständiger `latest`-Lauf mit
    - `backend-lib:test`
    - `backend-lib:build`
    - `backend:test`
    - `backend:integration-test`
    - `backend:build`
    - `frontend:test`
    - `frontend:build`

Zusätzlich sind Pfadfilter aktiv. Dadurch laufen diese Jobs nur dann, wenn sich für Build, Test oder Tooling relevante Dateien ändern, zum Beispiel:

- `.github/workflows/ci.yml`
- `.mise.toml`
- `package.json`
- `pnpm-lock.yaml`
- `pom.xml`
- `apps/backend/**`
- `apps/frontend/**`
- `libs/backend-lib/**`

Reine Doku-Änderungen außerhalb dieser Bereiche lösen damit keine unnötigen CI-Läufe aus.

Aktuell liegt das Repo noch auf `main`. Der Workflow unterstützt zusätzlich `master`, damit ein späterer Wechsel des Default-Branches keinen weiteren Umbau der CI-Datei erzwingt.
