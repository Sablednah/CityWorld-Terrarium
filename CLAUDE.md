# CLAUDE.md — CityWorld: Terrarium Compatibility

An add-on for CityWorld ReForged (`../CityWorld-ReForged`, read its CLAUDE.md for the family's rules): on Terrarium
Expanded's Earth, CityWorld's vanilla-land cities go where the real world's towns are. GPL-3.0-only (CityWorld is
GPL-3); the bundled data is CC BY 4.0 and must stay credited (README, mods.toml `credits`).

| | |
|---|---|
| Mod id | `cityworld_terrarium`, package `com.sablednah.cityworldterrarium` |
| Lines | `main` = 1.21.11, `mc1.21.1` = 1.21.1 — where Terrarium Expanded exists (NeoForge, Java 21) |
| Needs | CityWorld 7.5+ (`api.CitySettlements`, `api.CustomizeRows`, settings `addons`); Terrarium optional |
| CurseForge | project **1862339**, slug `cityworld-terrarium-compat` (owner made it 2026-12-08; the first slug looped in a redirect). Upload: `.github/workflows/curseforge.yml` on a GitHub release (secret `CURSEFORGE_TOKEN`, variable `CURSEFORGE_PROJECT_ID`), `scripts/curseforge-upload.sh` (CityWorld ReForged + Terrarium Expanded `terrarium-expanded`, 1523154, both required on CF). Page text: `CURSEFORGE.md` |

## How it works

- `SettlementGrid` reads `src/main/resources/cityworld_terrarium/settlements.bin`: GHS-SMOD R2023A (E2025, 1 km,
  World Mollweide) reduced to six classes, 256-pixel zlib tiles. Rebuild it with `scripts/pack_settlements.py`
  (numpy + tifffile + imagecodecs; format in its docstring). Never change the classes without CityWorld's
  `CitySettlements.Settlement` ladder (NONE, VILLAGE, SUBURB, OUTSKIRTS, TOWN, CITY).
- `EarthSettlements` turns a block into latitude/longitude the way Terrarium lays out its Earth (Web Mercator, one
  block a pixel at the world's zoom, read by reflection from `EcoregionBiomeSource.zoom()`), checked once per world
  against Terrarium's own `EarthGenConfig.blockToGeo` (a mismatch is logged). No compile-time Terrarium dependency.
- The setting `addons.cityworld_terrarium.cities` = `towns` | `villages` | `cities` | `off`; absent = `towns` on a
  world made with CityWorld 7.5+ (`Land.isNew()`), `off` on an older one (its cities must not move).
- `CityWorldTerrarium` registers the map and the Customize row ("Real towns": the label must stay short, a long one is
  cut off on the half-width button).

All planning (which town, how big, districts) is CityWorld's: `CitySites.findTowns` / `judgeBySettlements` and
`ShapeProvider_Vanilla.settledContext`. Change behaviour there, not here.

## Build and test

```bash
export JAVA_HOME="$PWD/tools/jdk21" PATH="$PWD/tools/jdk21/bin:$PATH"   # tools -> ../CityWorld-ReForged/tools
./gradlew build      # compileOnly against gradle.properties' cityworld_jar
```

Test in CityWorld's dev server, not this repo's: copy the jar into `../CityWorld-ReForged/run/mods` with Terrarium
Expanded + architectury, an Earth world whose CityWorld settings have `vanillaTerrain` and `packPreset
terrarium_expanded:earth`, then `scripts/probe.sh "-Dcityworld.probe=survey:sites -Dcityworld.probe.at=<x>,<z>"`
(the origin is open sea). Check chosen centres against real cities: at zoom z, longitude = (x + 128·2^z) / (256·2^z)
· 360 − 180. Put CityWorld's `run/` back afterwards.
