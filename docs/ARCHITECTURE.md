# Black Client Architecture

## Multi-Module Separation

1. **`shared` (`com.blackclient.*`)**
   - Pure Java 21 + Gson (zero UI framework or Minecraft class dependencies).
   - Provides `ConfigManager`, `BlackClientConfig`, `CrosshairConfig`, `HudWidgetConfig`, `ModuleConfig`, `PerformanceProfile`.
   - Provides `BlackTheme` and `ThemePreset` so both Swing (`launcher`) and Minecraft `GuiGraphics` (`fabric-mod`) share identical ARGB palettes.
   - Provides `Account`, `AccountStore`, `AccountType`, and `MicrosoftAuthService` implementing the official Microsoft OAuth 2.0 Device Code flow.

2. **`launcher` (`com.blackclient.launcher.*`)**
   - Zero-bloat standalone desktop application using Java 21 Swing + custom anti-aliased `Graphics2D` components (`ObsidianComponents` & `BrandLogoPainter`).
   - Services:
     - `VersionCatalogService`: Live Mojang & Fabric Meta feeds with disk cache under `~/.blackclient/cache/`.
     - `MinecraftInstaller`: Downloads vanilla metadata, Fabric Loader profile JSON, client JAR (SHA-1 verified), OS-filtered libraries, and assets.
     - `ModManagerService`: Scans `mods/` and reads `fabric.mod.json` directly from JAR archives.
     - `GameProcessLauncher`: Builds the Java command line with classpath, natives, auth tokens, and performance profile GC flags.
     - `SystemMonitor`: Reads live JVM/OS MXBeans for CPU, RAM, heap, and disk metrics.

3. **`fabric-mod` (`com.blackclient.mod.*`)**
   - Built with **Fabric Loom 1.17.21**, **Official Mojang Mappings**, **Minecraft 1.21.11**, **Fabric Loader 0.20.1**, and **Fabric API 0.141.7+1.21.11**.
   - Packages the `:shared` module outputs directly into the mod JAR while relying on Minecraft's bundled Gson.
   - Packages:
     - `config` — `ModConfigBridge`
     - `events` — `EventBus`, `CpsTracker`
     - `modules` — `Module`, `ModuleCategory`, `ModuleManager`, `settings/*`, and all 6 category subpackages
     - `hud` — `HudWidget`, `HudManager`, `widgets/HudWidgets`
     - `rendering` — `ObsidianRenderer`, `AnimationUtil`, `CrosshairRenderer`, `MenuBackgroundRenderer`
     - `screens` — `BlackModMenuScreen`, `HudEditorScreen`, `CrosshairEditorScreen`
     - `mixin` — 7 targeted client mixins (`GuiMixin`, `MouseHandlerMixin`, `GameRendererMixin`, `LivingEntityRendererMixin`, `ParticleEngineMixin`, `ChatComponentMixin`, `TitleScreenMixin`)
     - `utilities` — `ColorUtil`

## Supporting Additional Minecraft Versions

Because `shared` and `launcher` are completely version-agnostic:
- `VersionCatalogService` and `MinecraftInstaller` already support arbitrary Minecraft & Fabric Loader versions.
- To add another Fabric mod target (e.g., `1.21.4` or `1.21.8`), add a sibling module (e.g. `fabric-mod-1.21.8`) that depends on `:shared` and adapts only the version-specific rendering/input mixin bridge.
