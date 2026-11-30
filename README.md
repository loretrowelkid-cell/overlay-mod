# Overlay – Fabric-Mod mit Klick-GUI (Client-only)

Modulares Grundgerüst für ein In-Game-Overlay: Kategorien, Toggles, Einstellungen, HUD-Elemente.

## Struktur

```
src/main/java/com/example/overlay/
├── OverlayClient.java          Einstiegspunkt: Keybind, Tick, HUD, Config laden/speichern
├── module/
│   ├── Category.java           Kategorien (General, Visual)
│   ├── OverlayModule.java      Basisklasse: Name, Beschreibung, Kategorie, Settings, Hooks
│   ├── ModuleManager.java      Registrierung + Tick/HUD-Verteilung
│   └── impl/                   Konkrete Module (Coordinates, FPS, Fullbright)
├── setting/BoolSetting.java    Toggle-Einstellung
├── gui/ClickGui.java           Klick-GUI (Panels, Toggles, Tooltips, Drag)
├── config/ConfigManager.java   config/overlay.json
└── mixin/SimpleOptionAccessor  Setzt die Helligkeit über den Slider-Bereich hinaus
```

## Starten

Voraussetzung: JDK 21.

1. Im Projektordner `gradle wrapper` ausführen (oder das Projekt in IntelliJ IDEA öffnen, das richtet Gradle selbst ein).
2. `./gradlew runClient` startet Minecraft mit der Mod.
3. Im Spiel **Rechts-Shift** drücken, um das GUI zu öffnen (Taste in den Steuerungs-Einstellungen änderbar).

Die Versionen in `gradle.properties` (Minecraft 1.21.4, Yarn-Mappings) kannst du mit
https://fabricmc.net/develop abgleichen. Für andere Minecraft-Versionen ändern sich teils Klassen- und
Methodennamen (z. B. Keybinding-Kategorien, HUD-API), dann am besten ein frisches Template generieren
und die Dateien aus `src/` übernehmen.

## Bedienung

- Linksklick auf ein Modul: an/aus
- Rechtsklick auf ein Modul mit `+`: Einstellungen aufklappen
- Header ziehen: Panel verschieben, Rechtsklick auf den Header: Panel einklappen

## Eigenes Modul hinzufügen

1. Klasse in `module/impl/` anlegen, die `OverlayModule` erweitert.
2. Optional Settings mit `addSetting(new BoolSetting("Name", true))` registrieren.
3. `onTick` und/oder `onHudRender` überschreiben.
4. In `ModuleManager` per `register(new MeinModul())` eintragen.

Das GUI und die Config übernehmen das Modul automatisch.
