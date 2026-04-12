# Schritt 07: GitHub Actions CI einrichten

## Ziel

In diesem Schritt wird eine erste CI-Pipeline für das Demo-Repo eingerichtet. Die Pipeline soll:

- den bestehenden lokalen Workflow widerspiegeln
- `mise` auch in GitHub Actions als Versionsquelle nutzen
- Pull Requests schlank prüfen
- auf dem Integrationsbranch einen vollständigen `latest`-Lauf ausführen

## Warum kein eigener Container-Runner?

Für dieses Repo ist ein eigener Runner nicht sinnvoll:

- der Stack läuft auf `ubuntu-latest` ohne Spezialhardware oder interne Netzwerkabhängigkeiten
- `Node`, `pnpm`, `Java` und `Maven` lassen sich direkt per `mise` reproduzierbar herstellen
- das Repo ist bewusst klein und lehrorientiert, daher soll die CI wartungsarm bleiben

Die Entscheidung lautet deshalb:

- GitHub-hosted Runner statt Self-Hosted Runner
- `mise` in der Pipeline statt separat gepflegter Tool-Versionen in YAML

## Workflow-Struktur

Die Pipeline liegt in `.github/workflows/ci.yml` und besteht aus zwei Job-Pfaden:

### Pull Requests

Für Pull Requests gegen `main` oder `master` läuft:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=<pr-base-sha> --head=<pr-head-sha>
env NX_DAEMON=false mise exec -- pnpm nx affected -t test --base=<pr-base-sha> --head=<pr-head-sha>
```

Damit bleiben die Prüfungen schnell und orientieren sich an den tatsächlich betroffenen Projekten.
Zusätzlich reagieren die Trigger nur auf CI-relevante Dateien, damit reine Doku-Änderungen keinen unnötigen Lauf erzeugen.

### Pushes auf den Integrationsbranch

Für Pushes auf `main` oder `master` läuft ein vollständiger `latest`-Build in dieser Reihenfolge:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run backend-lib:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend-lib:build --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:integration-test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:build --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run frontend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run frontend:build --outputStyle=stream
```

Das ist bewusst kein `affected`-Lauf, sondern ein vollständiger Integrationscheck des aktuellen Branch-Stands.

## Tooling und Caching

Der Workflow verwendet:

- `actions/checkout@v4` mit `fetch-depth: 0`, damit `nx affected` echte Git-Vergleiche durchführen kann
- eine explizite `mise`-Installation per `curl https://mise.run | sh`
- `actions/cache@v4` für:
  - den `pnpm`-Store
  - das lokale Maven-Repository
  - den lokalen Nx-Cache unter `.nx/cache`

Nach der Installation ergänzt der Workflow:

- `$HOME/.local/share/mise/bin`
- `$HOME/.local/share/mise/shims`

zum `GITHUB_PATH`, damit die in `.mise.toml` definierten Tools direkt verfügbar sind.

`Nx Cloud` bleibt dabei weiterhin deaktiviert.

## Branch-Hinweis

Der gewünschte GitHub-Flow zielt auf `master` als Integrationsbranch. Das Repository liegt aktuell noch auf `main`.

Damit die CI sofort funktioniert und ein späterer Branch-Wechsel nicht erneut die Workflow-Datei anpassen muss, reagiert der Workflow aktuell auf beide Branch-Namen:

- `main`
- `master`

## Pfadfilter

Die Trigger sind zusätzlich mit `paths` eingeschränkt. Das bedeutet:

- Änderungen an reinen Dokumentationsdateien außerhalb des CI- und Projekt-Setups starten keine Pipeline
- Änderungen an Build-, Tooling- und Projektdateien starten die Pipeline weiterhin zuverlässig

Wichtige eingeschlossene Pfade sind:

- `.github/workflows/ci.yml`
- `.mise.toml`
- `.npmrc`
- `package.json`
- `pnpm-lock.yaml`
- `nx.json`
- `tsconfig.base.json`
- `pom.xml`
- `apps/backend/**`
- `apps/frontend/**`
- `libs/backend-lib/**`

## Ergebnis

Mit diesem Schritt ist das Repo nicht nur lokal, sondern auch für GitHub Actions sinnvoll vorbereitet:

- dieselben Tool-Versionen lokal und in CI
- schnelle Pull-Request-Prüfungen
- vollständiger `latest`-Build nach Push oder Merge auf den Integrationsbranch
- keine zusätzliche Runner-Infrastruktur
