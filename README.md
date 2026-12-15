<p align="center">
  <img src="banner.png" alt="OneTwentyOneBackport Banner" width="760"/>
</p>

# ⚔️ OneTwentyOneBackport (Tricky Trials)

[![CurseForge](https://img.shields.io/badge/CurseForge-OneTwentyOneBackport-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/onetwentyonebackport)
[![Modrinth](https://img.shields.io/badge/Modrinth-Tricky%20Trials-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/trickytrials)
[![Requires](https://img.shields.io/badge/Requires-FrostBackportLib%201.0.1+-3B82F6?style=for-the-badge)](https://github.com/FrostBreker/FrostBackportLib)

**OneTwentyOneBackport** (`onetwentyone`) brings the **Minecraft 1.21 _Tricky Trials_** update to older versions of Minecraft Forge (`1.20.1`, `1.19.2`, `1.18.2`, `1.16.5`, and `1.12.2`) as part of the **FrostBackport Ecosystem**.

---

## 📦 Supported Versions

| Minecraft | Latest Version | Loader | Java | Required Library | Status |
| :--- | :---: | :--- | :---: | :---: | :---: |
| **1.20.1** | `1.0.1` | Forge 47.x (rec. `47.3.0`) | 17 | `FrostBackportLib 1.0.1+` | ✅ Supported |
| **1.19.2** | `1.0.1` | Forge 43.x (rec. `43.5.0`) | 17 | `FrostBackportLib 1.0.1+` | ✅ Supported |
| **1.18.2** | `1.0.1` | Forge 40.x (rec. `40.2.0`) | 17 | `FrostBackportLib 1.0.1+` | ✅ Supported |
| **1.16.5** | `1.0.3` | Forge 36.x (rec. `36.2.39`) | 8 | `FrostBackportLib 1.0.1+` | ✅ Supported |
| **1.12.2** | `1.0.2` | Forge 14.23.5 (rec. `2860`) | 8 | `FrostBackportLib 1.0.1+` | ✅ Supported |

---

## ✨ Highlights

- **Trial Chambers & Combat**: Procedural Trial Chambers, Normal & Ominous **Trial Spawners**, per-player **Vaults**, **Mace** & **Heavy Core**, **Wind Charge**, **Ominous Bottle** / **Trial Omen**, and Mace enchantments (**Density**, **Breach**, **Wind Burst**).
- **1.21 Mobs & Wolf Armor**: **Breeze** (animated 3D whirlwind), **Bogged**, **Armadillo** (curls into a 3D armored ball), and dyeable **3D Wolf Armor** with progressive crack stages.
- **Redstone & Building Blocks**: **Crafter** (official 1.21 GUI, slot locking, comparator output), **40 Copper family blocks** (Bulb, Grate, Chiseled, Door, Trapdoor + all oxidation/waxed stages), and **13 Tuff family blocks**.
- **Trims, Sherds, Music & Art**: **Bolt & Flow** Armor Trim Templates (plug directly into 1.20.1 vanilla or `OneTwentyBackport 2.0+`), **Flow / Guster / Scrape** Pottery Sherds, **3 Music Discs** (*Creator*, *Creator Music Box*, *Precipice*), **20 Official 1.21 Paintings**, and `en_us` / `fr_fr` translations.

---

## 🔗 FrostBackport Ecosystem

| Mod | Backports | Repository |
| :--- | :--- | :--- |
| **FrostBackportLib** *(Required)* | Shared APIs, tags & config | [FrostBreker/FrostBackportLib](https://github.com/FrostBreker/FrostBackportLib) |
| **OneTwentyOneBackport** *(this repo)* | Minecraft 1.21 *Tricky Trials* | [FrostBreker/OneTwentyOneBackport](https://github.com/FrostBreker/OneTwentyOneBackport) |
| **OneTwentyBackport** | Minecraft 1.20 *Trails & Tales* | [FrostBreker/OneTwentyBackport](https://github.com/FrostBreker/OneTwentyBackport) |
| **CavesAndCliffsBackport** | Minecraft 1.17 & 1.18 *Caves & Cliffs* | [FrostBreker/CavesAndCliffsBackport](https://github.com/FrostBreker/CavesAndCliffsBackport) |
| **NetherUpdate** | Minecraft 1.16 *Nether Update* | [FrostBreker/NetherUpdate-Backport-Mod](https://github.com/FrostBreker/NetherUpdate-Backport-Mod) |

---

## 🛠️ Building from Source

First build & install **FrostBackportLib** to your local Maven repository (`./gradlew publishToMavenLocal`), then:

```bash
# Multi-module build (1.20.1, 1.19.2, 1.18.2, 1.16.5) — requires JDK 17 (plus JDK 8 toolchain for 1.16.5)
./gradlew build

# Standalone 1.12.2 build — requires JDK 8 toolchain
cd 1.12.2-forge && ./gradlew build
```

---

## 📄 License

All Rights Reserved — © 2026 **FrostBreker**. See [LICENSE](LICENSE) for details.
