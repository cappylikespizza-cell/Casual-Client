# Casual Client — ChatGPT & GitHub Actions Build Guide

This zip is a complete, standard **Gradle + Fabric Loom** project for **Minecraft 1.21.11** (Java 21, official Mojang mappings). It is structured cleanly so **ChatGPT**, **GitHub Actions**, or your own computer can compile it into `build/libs/casual-client-1.0.0.jar`.

---

## Option 1: Compile with ChatGPT
Upload this zip to ChatGPT and paste the prompt below:

> I uploaded `casual-client-1.21.11.zip`, a Minecraft 1.21.11 Fabric client mod using official Mojang mappings (`loom.officialMojangMappings()`) and Java 21.
> Please unzip it, run `./gradlew build --no-daemon` (or `./build.sh`), fix any 1.21.11 API or Mojang-mapping compile errors if any appear, and return the compiled `build/libs/casual-client-1.0.0.jar` (or an updated zip if your environment cannot reach Maven).

### Quick 1.21.11 Mapping Spots (if a compiler error shows up)
- `src/client/java/com/example/client/CasualClientClient.java` — `KeyMapping.Category.register(...)` constructor
- `src/client/java/com/example/client/ui/UiDraw.java` — `g.blit(RenderPipelines.GUI_TEXTURED, ...)` overload
- `src/client/java/com/example/client/ui/*.java` — `mouseClicked(MouseButtonEvent, boolean)` signature
- `src/client/java/com/example/client/mixin/LightTextureMixin.java` — `ordinal = 0` inside `updateLightTexture`
- `src/client/java/com/example/client/util/OfflineAuthHelper.java` — `User` constructor parameters
- `mc.level.dimension().identifier()` (vs `.location()` on older snapshots)

---

## Option 2: Free 1-Click Cloud Build (GitHub Actions)
If ChatGPT's sandbox has internet/Maven blocked, GitHub Actions will compile the `.jar` for free in ~1 minute:
1. Create a new repository on GitHub and upload the extracted files (including `.github/workflows/build.yml`).
2. Open the **Actions** tab → click **build** → click **Run workflow**.
3. When it turns green, download **`casual-client-jar`** from the **Artifacts** section.
4. Put `casual-client-1.0.0.jar` in `.minecraft/mods/` with **Fabric Loader >= 0.20.1** and **Fabric API** for **1.21.11**.

---

## Option 3: Local One-Command Build
- **macOS / Linux:** `./build.sh`
- **Windows:** double-click `build.bat`

Your compiled mod jar will be created at:
`build/libs/casual-client-1.0.0.jar`

---

## Features & Keybinds
- **Custom Title Screen** — Dawn-inspired obsidian & orange UI with emerald Play button, **CASUAL** / **PROFILES** tabs, your **Casual Client** logo, and voxel sunset hero banner.
- **Custom Loading Screen** — Dark blurred sunset background, centered logo, orange-to-purple progress bar, and keybind hints.
- **Waypoints** (`M` to manage, `B` to quick-add) — Per-dimension JSON waypoints, 2D projected in-world markers, off-screen arrows, color cycling.
- **Fullbright** (`G`) — Safe `LightTexture` brightness override.
- **Block Counts HUD** (`K`) — Held block total + stack breakdown, session Placed/Broken counters, and 5-block builder palette.
- **Enhanced Locator Bar** (`L`) — Top-center glass compass bar with waypoint pips, nearby players, and `XYZ • facing`.
- **Offline / Cracked Profile Switcher** — Switch offline usernames using standard offline UUIDs for singleplayer and `online-mode=false` servers (saved in `config/casual-client/config.json`).
- **Casual Hub** (`Right Shift`) — Toggle every module, switch HUD corner, and reset session block stats.
