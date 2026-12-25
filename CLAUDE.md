# CLAUDE.md — CityWorld: Terrarium Compatibility

An add-on for CityWorld ReForged (`../CityWorld-ReForged`, read its CLAUDE.md for the family's rules): on Terrarium
Expanded's Earth, CityWorld's vanilla-land cities go where the real world's towns are. GPL-3.0-only (CityWorld is
GPL-3); the bundled data is CC BY 4.0 and must stay credited (README, mods.toml `credits`).

| | |
|---|---|
| Mod id | `cityworld_terrarium`, package `com.sablednah.cityworldterrarium` |
| Lines | `main` = 1.21.11, `mc1.21.1` = 1.21.1 — where Terrarium Expanded exists (NeoForge, Java 21); since 1.1.0 `mc1.21.11-fabric` and `mc1.21.1-fabric` too (worktrees in `../CityWorld-Terrarium-worktrees`) |
| Needs | CityWorld 7.5+ (`api.CitySettlements`, `api.CustomizeRows`, settings `addons`); Terrarium optional |
| CurseForge | project **1862339**, slug `cityworld-terrarium-compat` (owner made it 2026-12-08; the first slug looped in a redirect). Upload: `.github/workflows/curseforge.yml` on a GitHub release (secret `CURSEFORGE_TOKEN`, variable `CURSEFORGE_PROJECT_ID`), `scripts/curseforge-upload.sh` (CityWorld ReForged + Terrarium Expanded `terrarium-expanded`, 1523154, both required on CF). Page text: `CURSEFORGE.md` |

**Released:** 1.0.0 (2026-12-09, two NeoForge jars); **1.1.0** (2026-12-25): tag `v1.1.0` (`82200da` on `main`),
CurseForge files 10589948, 10589949, 10589951 and 10589952 (four: NeoForge and Fabric on 1.21.1 and 1.21.11), the
first Fabric jars. The NeoForge jars' classes are byte for byte 1.0.0's (rebuilt against CityWorld 8.0.0). After a
release: `gh workflow run announce.yml -R Sablednah/release-announcer -f repo=Sablednah/CityWorld-Terrarium -f
tag=<tag> -f dry_run=false`.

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

## Fabric lines (since 1.1.0)

Loom with Mojang mappings, a `ModInitializer`, `fabric.mod.json`; the same nine classes otherwise, and no Fabric API
of its own. Needs CityWorld 7.7.1+ (its first Fabric release). Jar `cityworld_terrarium-<v>+mc<mc>-fabric.jar`; the
upload script reads the loader from that suffix. Test with `scripts/prodserver.sh "<java -D opts>" "<log marker>"
[seconds]` there: a PRODUCTION Fabric server with CityWorld, Terrarium Expanded and Architectury (Modrinth ids in
`gradle.properties`), in `run-mc<v>-fabric/` (gitignored; its `world/datapacks/earth` is CityWorld's
`run/terrarium-z8/datapacks/earth`, and the script keeps the datapacks when it wipes the world).

**The spawn on Fabric is CityWorld's part**: Terrarium Expanded's own listener puts a new world's spawn at block
0, 0, and CityWorld moves it to the preset's point when the server has started. CityWorld 8.0.0's Fabric jars do not
(the hook is on its `mc1.21.1-fabric` and `mc1.21.11-fabric` branches, unreleased as of 2026-12-25).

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
