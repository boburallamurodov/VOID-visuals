# Void Visual (Fabric, Minecraft 1.21.11)

## Setup
1. JDK 21 + any IDE. Run `gradle wrapper` once (or copy a Gradle 8.14+/9 wrapper), then `./gradlew build`.
2. Update `gradle.properties` with the exact versions from https://fabricmc.net/develop (select 1.21.11).
3. Test: `./gradlew runClient`. Jar: `build/libs/void-visual-1.0.0.jar` (needs Fabric Loader + Fabric API).
4. RIGHT SHIFT opens the ClickGUI. Right-click a module to expand settings/keybind, right-click a header to collapse.
   Config: `.minecraft/config/voidvisual/config.json`, waypoints: `config/voidvisual/waypoints/<server>__<dimension>.json`.

## Void Visual 2 — nima qo'shildi
- **Crosshair** (HUD): CS2 uslubidagi dinamik crosshair, sakrash/yurish/tushish/zarba/crit bilan kengayadi. Boshqa modullardan: `Crosshair.kick(6f)`, `Crosshair.addSource(...)`.
- **Criticals** qayta yozildi: o'yinchi + mob, sprint sinxronlash, cooldown, bosh ustida joy tekshiruvi (`docs/CRITICALS.md`).
- **HUD**: yangi panel uslubi (soya, border, gradient accent), ArmorHud'da Horizontal layout.
- **GitHub**: `docs/GITHUB_QOLLANMA.md`.
