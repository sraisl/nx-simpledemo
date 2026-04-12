# Schritt 04: Frontend-App erstellen

## Ziel

In diesem Schritt entsteht `apps/frontend` als React-/TypeScript-Anwendung mit Vite. Die App lädt den Demo-Payload aus dem Backend und rendert ihn nicht als Standard-Scaffold, sondern in einer bewusst gestalteten Oberfläche.

## Technische Basis

Das Frontend wurde mit dem Nx-React-Plugin auf Basis der bestehenden Workspace-Version `20.8.1` erzeugt:

- React 19
- TypeScript
- Vite als Dev- und Build-Tool
- Vitest für Unit-Tests
- ESLint für statische Prüfungen

Wichtig für dieses Repo:

- das Grundgerüst wurde zwar per Nx-Generator erzeugt
- die zentralen Targets `build`, `test`, `serve` und `preview` wurden anschließend explizit in `apps/frontend/project.json` definiert

Der Grund dafür ist Nachvollziehbarkeit: Für dieses Demo-Projekt ist es hilfreicher, wenn man die Frontend-Targets direkt in der Projektdatei lesen kann, statt sich nur auf Plugin-Inferenz zu verlassen.

## Abhängigkeit zum Backend

Das Frontend ist auf zwei Ebenen an das Backend gekoppelt:

- fachlich über den Fetch auf `/api/demo/overview`
- im Workspace über `implicitDependencies: ["backend"]` in `apps/frontend/project.json`

Für die lokale Entwicklung wurde in `apps/frontend/vite.config.ts` ein Proxy gesetzt:

- `/api` wird an `http://localhost:8080` weitergereicht
- alternativ kann `NX_BACKEND_URL` als Proxy-Ziel gesetzt werden

Dadurch kann das Frontend lokal auf Port `4200` laufen, ohne zusätzliche CORS-Konfiguration im Browser zu benötigen.

## Build-Reihenfolge an dieser Stelle

Mit dem Frontend ist die vollständige Reihenfolge jetzt:

1. `backend-lib`
2. `backend`
3. `frontend`

Auch hier gilt:

- `frontend:build` muss normalerweise nicht manuell vorab mit Backend-Befehlen vorbereitet werden
- über `implicitDependencies` zieht Nx zuerst `backend:build`
- `backend:build` baut wiederum über Maven `backend-lib` mit

## UI-Ansatz

Das Frontend rendert absichtlich keine generische Standardseite. Stattdessen wurde eine kompakte, aber deutlich gestaltete Oberfläche gebaut:

- große, serifenbetonte Hero-Typografie
- geschichteter Hintergrund mit Farbflächen und Glas-Panel-Look
- Metrik-Kacheln für die Kennzahlen aus dem Backend
- Highlight-Karten für die strukturierte Payload aus `backend-lib`
- separate Zustände für Laden, Erfolg und Fehler

Das Layout ist so gewählt, dass das Demo fachlich klein bleibt, aber visuell trotzdem nach mehr als nur einem Scaffold aussieht.

## Testbasis

Für das Frontend wurden Unit-Tests mit Vitest und Testing Library ergänzt:

- erfolgreicher API-Load rendert den gelieferten Payload
- Fehlerantwort des Backends rendert einen sichtbaren Fehlerzustand

Damit ist die wichtigste UI-Logik abgedeckt, ohne bereits ein separates E2E-Setup einzuführen.

## Wichtige Befehle

```sh
env NX_DAEMON=false mise exec -- pnpm nx run frontend:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run frontend:build --outputStyle=stream
mise exec -- pnpm nx run frontend:serve
```

## Ergebnis nach Schritt 04

Das Monorepo ist jetzt vollständig entlang der geplanten Kette aufgebaut:

- `backend-lib` erzeugt die Datenbasis
- `backend` liefert diese per HTTP aus
- `frontend` visualisiert denselben Payload in einer eigenständigen React-Oberfläche
