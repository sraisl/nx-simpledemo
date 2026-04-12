# Schritt 02: Backend-Library erstellen

## Ziel

In diesem Schritt entsteht die erste fachliche JVM-Komponente des Monorepos: `backend-lib`. Sie ist eine Kotlin-basierte Maven-Library mit Spring-Boot-Autokonfiguration und liefert strukturierte Demo-Daten, die das vorhandene Backend direkt als Bean verwenden kann.

## Warum die Library zuerst?

- sie bildet die fachliche Grundlage für das Backend
- sie reduziert Duplikation im Backend
- sie liefert bereits jetzt ein sinnvolles, frontend-taugliches Datenmodell

Damit greifen die vorhandenen Projekte logisch ineinander:

- `backend-lib` liefert Daten und Logik
- `backend` exponiert diese Daten per REST
- `frontend` rendert den Payload in einer grafisch interessanteren Oberfläche

## Neue Struktur

Folgende neue Bausteine wurden angelegt:

- `pom.xml`
  - Maven-Parent im Workspace-Root für die JVM-Seite des Repos
- `libs/backend-lib/pom.xml`
  - Maven-Modul für die Library
- `libs/backend-lib/project.json`
  - Nx-Projektdefinition mit den Targets `build`, `test` und `clean`
- `libs/backend-lib/src/main/kotlin/...`
  - Kotlin-Domänenmodell, Service und Spring-Boot-Autokonfiguration
- `libs/backend-lib/src/test/kotlin/...`
  - Unit- und Autokonfigurationstests

## Fachlicher Inhalt der Library

Die Library stellt ein kleines, aber gut nutzbares Modell bereit:

- `DemoOverview`
  - oberstes Objekt für den API-Response
- `DemoMetric`
  - kleine Kennzahlen für das Frontend
- `DemoHighlight`
  - hervorgehobene Inhaltsblöcke für Karten oder Feature-Sektionen
- `DemoOverviewService`
  - erzeugt einen vollständigen Demo-Payload

Die Daten sind absichtlich so gewählt, dass das vorhandene React-Frontend mehr als nur eine flache Textliste anzeigen kann.

## Spring-Boot-Integration

Statt die Library nur als lose Kotlin-Klassen abzulegen, wurde sie Spring-Boot-fähig gemacht:

- `BackendLibraryAutoConfiguration` registriert `DemoOverviewService` als Bean
- `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
  bindet die Autokonfiguration an Spring Boot

Dadurch muss das Backend nur noch die Dependency auf `backend-lib` einbinden und kann den Service direkt injizieren.

## Nx-Integration

Die Library ist als eigenes Nx-Projekt registriert:

```json
{
  "name": "backend-lib",
  "projectType": "library",
  "targets": {
    "build": "... mvn ... package",
    "test": "... mvn ... test",
    "clean": "... mvn ... clean"
  }
}
```

Wichtig dabei:

- ausgeführt wird weiterhin über `nx`
- Maven ist das eigentliche Build-Tool
- `mise exec -- ...` stellt sicher, dass auch dabei die gepinnten LTS-Versionen verwendet werden

## Verifikation

Dieser Schritt wird über Nx validiert, nicht über direkte Maven-Kommandos:

```sh
env NX_DAEMON=false mise exec -- pnpm nx run backend-lib:test --outputStyle=stream
env NX_DAEMON=false mise exec -- pnpm nx run backend-lib:build --outputStyle=stream
```

Erwartetes Ergebnis:

- Tests laufen erfolgreich
- das JAR wird unter `libs/backend-lib/target/` erzeugt

## Ergebnis nach Schritt 02

Das Monorepo enthält nach diesem Schritt eine erste echte Fachkomponente auf der JVM-Seite. Sie ist sauber in Nx integriert, über Maven baubar, mit Spring Boot kompatibel und wird vom heutigen Backend ohne Zusatzlogik weitergereicht.
