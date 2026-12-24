# BLACK CLIENT

**Obsidian-Grade PvP, Visuals, HUD Editor & Performance Client for Minecraft**

Black Client is an original, open-source-friendly Minecraft client built with **Java 21**, **Fabric Loader**, **Fabric API**, and **Gradle**. It ships with a cohesive matte obsidian & dark bronze identity across both a standalone desktop launcher and a lightweight Fabric 1.21.11 mod synced through a shared configuration system.

---

## Project Architecture

```text
black-client/
├── shared/       # Shared core: ConfigManager, BlackTheme, AccountStore, MicrosoftAuthService, DTOs
├── launcher/     # Standalone desktop launcher JAR (Java 21 Swing + custom obsidian Graphics2D UI)
├── fabric-mod/   # Minecraft 1.21.11 Fabric mod JAR (25+ modules, 9 draggable HUD widgets, Mod Menu, HUD & Crosshair editors)
└── docs/         # Architecture & extensibility documentation
```

### Shared Config Path
Both the **Black Client Launcher** and the **Black Client Fabric Mod** automatically read and write:
- `~/.blackclient/config.json` — active theme preset, accent color, performance profile, launcher options, module states, HUD widget positions/scales, and custom crosshair configuration.
- `~/.blackclient/configs/*.json` — saved named presets.
- `~/.blackclient/accounts.json` — saved Microsoft / dev profiles.
- `~/.blackclient/profiles.json` — saved Fabric version profiles.

---

## Features

### Desktop Launcher
- **Home Dashboard**: Quick Launch button with real download progress, Minecraft version & Fabric profile selectors, active account readout, live system telemetry cards, changelog summary, and streaming live console.
- **Versions & Fabric Profiles**: Live Mojang & Fabric Meta API catalog fetcher (with offline cache fallback), snapshot toggle, and custom profile creator.
- **Mod Manager**: Scans `<gameDir>/mods`, parses real `fabric.mod.json` metadata from each JAR, toggles enable/disable (`.jar` ↔ `.jar.disabled`), imports new JARs, deletes mods, and opens the folder.
- **Account Management**: Official **Microsoft OAuth 2.0 Device Code → Xbox Live → XSTS → Minecraft Services** authentication chain with automatic token refresh. Set `BLACKCLIENT_MSA_CLIENT_ID` or enter your own Azure App Client ID in the UI. Also supports clearly labeled local offline/dev profiles for singleplayer/testing.
- **Performance & JVM Tuning**: Live CPU/RAM/Disk/Heap monitor, 4 tailored profiles (`Low-End Laptop`, `Ultra FPS`, `Balanced`, `Quality`), RAM allocation slider, and exact G1GC flag preview.
- **Settings & Customization**: 4 obsidian theme presets (`Obsidian`, `Smoked Bronze`, `Carbon Ash`, `Void Espresso`), 6 bronze/earth accent swatches, resolution/fullscreen/Java path/JVM args, and named preset save/load.

### Fabric 1.21.11 Mod (`blackclient`)
- **In-Game Mod Menu (`Right Shift`)**: Draggable obsidian window, live search bar, 6 categories (`Combat`, `Visuals`, `HUD`, `Performance`, `Utility`, `Customization`), smooth animated toggle switches, expandable settings drawer, and quick buttons to the HUD & Crosshair editors.
- **Interactive HUD Editor (`H`)**: Drag-and-drop positioning, center snap lines, subtle alignment grid, scroll-wheel widget scaling (`0.5×` – `2.0×`), and layout reset.
- **Custom Crosshair Editor**: Live preview canvas supporting 5 styles (`CROSS`, `DOT`, `CIRCLE`, `T_SHAPE`, `CROSS_DOT`), arm size, center gap, thickness, outline, target highlight color, and dynamic attack gap.
- **Combat Modules**: Toggle Sprint, Hit Color customization, Custom Crosshair.
- **Visual Modules**: Custom Animations, Particle Control (real spawn rate throttling & explosion reduction), Custom Chat obsidian accent, Scoreboard hide/style, Obsidian Title Screen background.
- **HUD Widgets (9 draggable widgets)**: FPS Counter, CPS Counter (LMB/RMB), Ping Display, Memory Usage bar, Coordinates & Facing, Keystrokes (WASD/LMB/RMB/Space), Armor Status (icons & durability %), Potion Effects, Inventory HUD.
- **Performance Modules**: FPS Optimizer, Render Distance override, Low-End Laptop Mode.
- **Utility Modules**: Optical Zoom (`C` + mouse wheel scaling), Fullbright, Time Changer.
- **Customization Modules**: Obsidian Theme & Accent sync, HUD Style (opacity, borders, accent bar).

---

## Requirements

- **Java 21** (OpenJDK / Temurin recommended)
- **Internet connection** for the initial Gradle / Fabric dependency download and Mojang launcher manifest fetching

---

## Build Instructions

From the project root (`black-client/`):

```bash
# Build everything (shared core + tests + standalone launcher JAR + remapped Fabric 1.21.11 mod JAR)
./gradlew build
```

On Windows:
```bat
gradlew.bat build
```

### Build Outputs
- **Fabric Mod JAR**: `fabric-mod/build/libs/black-client-fabric-1.21.11-1.0.0.jar`
- **Desktop Launcher JAR**: `launcher/build/libs/black-client-launcher-1.0.0.jar`
- **Shared Core JAR**: `shared/build/libs/black-client-shared-1.0.0.jar`

---

## Run Instructions

### 1. Run the Black Client Launcher
```bash
java -jar launcher/build/libs/black-client-launcher-1.0.0.jar
```

Print version info:
```bash
java -jar launcher/build/libs/black-client-launcher-1.0.0.jar --version
```

### 2. Install the Fabric Mod
Drop `fabric-mod/build/libs/black-client-fabric-1.21.11-1.0.0.jar` into your `.minecraft/mods/` folder alongside **Fabric API (`0.141.7+1.21.11` or newer for 1.21.11)** and **Fabric Loader (`0.20.1+`)**.

Or launch directly in dev mode via Gradle Loom:
```bash
./gradlew :fabric-mod:runClient
```

### 3. Default In-Game Keybinds
- `Right Shift` — Open Black Client Mod Menu
- `H` — Open Interactive HUD Editor
- `C` (hold) — Optical Zoom (scroll wheel adjusts magnification)

---

## License

MIT License — see [LICENSE](LICENSE).
