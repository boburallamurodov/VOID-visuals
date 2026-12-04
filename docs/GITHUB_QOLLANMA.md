# GitHub'da jar yig'ish (connector kerak emas)

Hammasi github.com saytida, o'zingiz bajarasiz. Claude'ga ulanish shart emas.

1. github.com'da hisob oching va **New repository** bosing (nom: `void-visual`, Private yoki Public).
2. Loyihangizning papkasini (build.gradle, src, gradle.properties bor joy) repoga yuklang:
   - **Oson yo'l:** repo sahifasida **uploading an existing file** → papkadagi hamma fayllarni sudrab tashlang → **Commit changes**.
   - Yoki Git bilan: `git init`, `git add .`, `git commit -m "init"`, `git remote add origin <repo-url>`, `git push -u origin main`.
3. Bu zipdagi fayllarni shu loyiha ustiga qo'ying (bir xil yo'llarga, almashtirib):
   `src/main/java/dev/voidvisual/...` va `.github/workflows/build.yml`.
   `core/ModuleManager.java`'ga README.md va CRITICALS.md'dagi qatorlarni qo'shing.
4. Commit qiling. GitHub o'zi **Actions** bo'limida build'ni boshlaydi.
5. **Actions** → oxirgi "Build mod jar" → pastda **Artifacts** → `void-visual-jar` yuklab oling (zip ichida jar).
6. Jar'ni `mods` papkasiga qo'ying.

Qizil (✗) chiqsa: build'ni oching → xato qatorini nusxalab Claude'ga yuboring, tuzataman.

## Legacy Launcher'da ishga tushirish
- Minecraft **1.21.11** uchun **Fabric** versiyasini tanlang (launcherdan o'zi o'rnatiladi).
- **Fabric API** (1.21.11 uchun) mod'ini ham `mods` papkasiga qo'ying.
- Jar'ni shu `mods` papkasiga tashlang. O'yinda **O'ng Shift** ClickGUI'ni ochadi.
