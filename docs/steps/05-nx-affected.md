# Schritt 05: Nx affected vorbereiten

## Ziel

In diesem Schritt wird `nx affected` für das Demo-Repo praktisch nutzbar gemacht. Die wichtigste Voraussetzung dafür ist ein Git-Repository, weil Nx betroffene Projekte aus Dateiunterschieden zwischen zwei Git-Ständen ableitet.

## Umsetzung

Das Repository wurde lokal initialisiert:

```sh
git init
```

Damit ist die technische Grundlage geschaffen, um später Vergleiche wie `base -> head` auszuwerten.

## Warum war das vorher nicht sinnvoll?

Vor der Git-Initialisierung gab es zwar bereits:

- saubere Projektstruktur in Nx
- Projektbeziehungen über `implicitDependencies`
- lauffähige Targets für `build`, `test` und weitere Aufgaben

Aber ohne Git-Basis fehlt `nx affected` die übliche Informationsquelle für geänderte Dateien.

## Typische Verwendung

Die Standardform ist:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t <target> --base=<base> --head=<head>
```

Praktische Beispiele:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=main --head=HEAD
env NX_DAEMON=false mise exec -- pnpm nx affected -t test --base=main --head=HEAD
env NX_DAEMON=false mise exec -- pnpm nx affected -t lint --base=main --head=HEAD
```

Wenn lokal noch kein `main`-Branch oder kein Remote-Workflow existiert, sind auch direkte Commit-Vergleiche sinnvoll:

```sh
env NX_DAEMON=false mise exec -- pnpm nx affected -t build --base=HEAD~1 --head=HEAD
```

## Bedeutung in diesem Demo-Repo

Durch die vorhandenen Beziehungen ergibt sich typischerweise:

- Änderungen in `libs/backend-lib`
  - `backend-lib` selbst ist betroffen
  - `backend` wird über die Abhängigkeit relevant
  - `frontend` wird über die Backend-Kette relevant
- Änderungen in `apps/backend`
  - `backend` ist betroffen
  - `frontend` wird über die implizite Abhängigkeit relevant
- Änderungen in `apps/frontend`
  - normalerweise nur `frontend` ist betroffen

## Wichtiger Hinweis

`nx affected` funktioniert besonders gut, wenn es einen klaren Git-Workflow gibt, zum Beispiel:

- Arbeit auf Feature-Branches
- Vergleich gegen `main`
- regelmäßige Commits mit kleinen, klaren Änderungen

Für dieses Demo reicht die lokale Initialisierung aus, um das Konzept nachvollziehbar und praktisch nutzbar zu machen.
