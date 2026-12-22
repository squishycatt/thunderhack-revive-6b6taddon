# ThunderHack Revive 6b6t Addon

A client-side add-on for ThunderHack-Recode on Fabric 26.2. It provides four modules:

![ClickGUI preview with the add-on modules visible](screenshots/clickgui-preview.png)

| Module | What it records |
| --- | --- |
| `BaseFinder` | Candidate base chunks with many container block entities, their coordinates, and occupied slots. |
| `StashLogger6b6t` | Container counts and item totals in detected stash chunks; new snapshots are written when contents change. |
| `PortalNetwork` | Nether portal locations and links inferred when a dimension change follows a recently observed portal. |
| `DeathCache` | The local player's death location and a recent inventory snapshot. Keeps the latest 100 deaths per server. |

## Use

1. Build the add-on JAR or download it from the GitHub Releases page.
2. Put the JAR in the same Fabric `mods` directory as ThunderHack-Recode, Fabric Loader, and Fabric API for Minecraft 26.2.
3. Enable the modules in ThunderHack's ClickGUI. Each module is disabled by default.
4. The text logs are saved under `config/thunderhack-revive-6b6t/<server>/`.

Base and stash discovery only inspects chunks ThunderHack already knows are loaded. It never requests chunks from the server. Its chunk work is spread across ticks and controlled by each module's `Chunks per tick` setting. Portal links are inferred from the last nearby nether portal before a dimension transition and the first nearby portal afterwards, so verify coordinates in-game. Inventory snapshots reflect the most recent periodic client snapshot and may miss a change immediately before death.

Module descriptions are localized in English and Russian and use ThunderHack's normal ClickGUI/ThunderGui description keys.

The add-on was built and loaded in a Minecraft 26.2 client smoke run, where all four modules registered. The feature logs have not been validated on a live 6b6t server. Feedback: `danyajojo` on Discord.

## Build

Requires Java 25 and Gradle (the wrapper is included). Build ThunderHack-Recode first, then run:

```bash
./gradlew clean build
```

Or point Gradle at an API JAR explicitly:

```bash
./gradlew clean build -PthunderhackJar=/path/to/thunderhack-1.7.0-beta.20+mc26.2.jar
```

The default API JAR is `../ThunderHack-Recode-26.2/dist/beta.20/thunderhack-1.7.0-beta.20+mc26.2.jar`.

The distributable JAR is written to `build/libs/`.
