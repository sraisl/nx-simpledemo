# Schritt 01: Nx-Workspace einrichten

## Ziel

Wir erstellen die Monorepo-Grundlage für das spätere Beispielprojekt. In diesem Schritt entsteht bewusst nur ein leerer Nx-Workspace ohne Frontend, Backend oder Library.

## Festgelegte Versionen

- `Node.js`: `22.22.2` LTS
- `pnpm`: `10.33.0`
- `Java`: `Temurin 21.0.10` LTS
- `Maven`: `3.9.13`
- `Nx`: `20.8.1`

Die Laufzeit- und Buildwerkzeuge werden im Repo über `.mise.toml` festgeschrieben:

```toml
[tools]
node = "22.22.2"
pnpm = "10.33.0"
java = "temurin-21.0.10+7.0.LTS"
maven = "3.9.13"
```

## Ausgeführte Befehle

Zuerst wurde die `mise`-Konfiguration angelegt und für dieses Repo vertraut:

```sh
mise trust .mise.toml
mise install
```

Danach wurde geprüft, dass wirklich die gepinnten Versionen aktiv sind:

```sh
mise exec -- node --version
mise exec -- pnpm --version
mise exec -- java -version
mise exec -- mvn -version
```

Anschließend wurde der leere Nx-Workspace direkt im aktuellen Verzeichnis erzeugt:

```sh
mise exec -- pnpm dlx create-nx-workspace@20.8.1 . \
  --name=nx-simpledemo \
  --preset=apps \
  --workspaceType=integrated \
  --packageManager=pnpm \
  --nxCloud=skip \
  --interactive=false \
  --skipGit
```

## Wichtige Besonderheit

`create-nx-workspace` verlangt ein leeres Zielverzeichnis. Weil die `.mise.toml` zu diesem Zeitpunkt bereits vorhanden war, wurde sie für die eigentliche Erstellung kurz aus dem Verzeichnis verschoben und danach wieder zurückgelegt. Das ändert nichts am Ergebnis, ist aber wichtig zu wissen, wenn man denselben Ablauf exakt reproduzieren will.

## Erklärung der wichtigsten Dateien

- `.mise.toml`
  - pinnt die lokalen Werkzeugversionen für dieses Repo
- `package.json`
  - Root-Paketdatei des Workspaces mit den Nx-Dev-Dependencies
- `nx.json`
  - zentrale Nx-Konfiguration des Monorepos
- `.npmrc`
  - Basisoptionen für `pnpm`/npm-Kompatibilität beim Installieren
- `.gitignore`
  - blendet generierte Dateien wie `node_modules` und Nx-Artefakte aus
- `.nx/`
  - lokaler Nx-Arbeitsbereich für Cache- und Laufzeitmetadaten

## Was in diesem Schritt bewusst noch nicht existiert

- kein `frontend`
- kein `backend`
- keine `backend-lib`
- keine Projektabhängigkeiten
- kein `Nx Cloud`

Das ist Absicht: Wir erzeugen zuerst nur das tragende Monorepo-Gerüst.

## Verifikation

Folgende Prüfungen bestätigen den erfolgreichen Abschluss:

```sh
mise exec -- pnpm nx --version
```

Erwartetes Ergebnis:

- lokale Nx-Version ist `20.8.1`
- keine globale Nx-Installation wird benötigt

## Ergebnis nach Schritt 01

Das Repository enthält jetzt ein sauberes, lokales Nx-Grundgerüst auf LTS-Basis. Darauf können wir in den nächsten Schritten gezielt zuerst die React-Anwendung und danach die Spring-Boot-Projekte aufsetzen.
