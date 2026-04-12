# Schritt 06: Lokalen Dev-Workflow nutzen

## Ziel

In diesem Schritt wird kein neues Projekt erzeugt. Stattdessen wird festgehalten, wie die bereits angelegte Monorepo-Struktur lokal sinnvoll verwendet wird.

## Empfohlene Startreihenfolge

Für die tägliche Arbeit ist diese Reihenfolge sinnvoll:

1. Backend starten
2. Frontend starten
3. API und UI prüfen
4. danach gezielt Tests oder Builds ausführen

## Backend starten

```sh
mise exec -- pnpm nx run backend:serve
```

Was dabei passiert:

- `backend-lib` wird zuerst in das lokale Maven-Repository installiert
- Spring Boot startet lokal auf Port `8080`
- die API ist anschließend unter `http://localhost:8080/api/demo/overview` erreichbar

## Frontend starten

```sh
mise exec -- pnpm nx run frontend:serve
```

Was dabei passiert:

- Vite startet lokal auf Port `4200`
- das Frontend ist unter `http://localhost:4200` erreichbar
- Requests auf `/api` werden per Proxy an `http://localhost:8080` weitergereicht

## Was man im Browser prüfen sollte

Nach dem Start beider Prozesse ist der typische Ablauf:

- `http://localhost:4200` öffnen
- prüfen, ob Kennzahlen und Highlight-Karten angezeigt werden
- optional `http://localhost:8080/api/demo/overview` direkt öffnen, um den Roh-Payload zu sehen

## Sinnvolle Kommandos nach Änderungen

Frontend prüfen:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run frontend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run frontend:build --outputStyle=stream
```

Backend prüfen:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run backend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:integration-test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend:build --outputStyle=stream
```

Nur betroffene Projekte prüfen:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=HEAD~1 --head=HEAD
env NX_DAEMON=false mise exec -- pnpm nx affected -t test --base=HEAD~1 --head=HEAD
```

## Warum kein zusätzlicher Orchestrierungs-Target?

Für dieses Demo existieren bereits klare Einzel-Targets:

- `backend:serve`
- `frontend:serve`
- `backend:test`
- `backend:integration-test`
- `frontend:test`

Deshalb wurde bewusst kein weiterer Root-Wrapper eingeführt. So bleibt sichtbar, welcher Teil des Systems tatsächlich gestartet oder geprüft wird.
