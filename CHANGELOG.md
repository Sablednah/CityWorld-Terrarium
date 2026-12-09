# Changelog

## 1.0.0 (2026-12-09)

- First release. On Terrarium Expanded's Earth, with CityWorld's land following it, each city spacing's city goes to
  its biggest real town: centred on the town's densest ground, sized to the town and its suburbs, and its districts
  dealt by what is there (towers at an urban centre, offices and shops in dense town, houses in suburbs).
- Customize row **Real towns** under **Real-world places (Terrarium)**: cities and towns (default), down to villages,
  big cities only, off. Settings key `addons.cityworld_terrarium.cities` (`towns`, `villages`, `cities`, `off`); a new
  world without it gets `towns`, a world made before this add-on keeps its cities.
- Customize rows **Zoom** (8–12; a new world on the screen starts at 10, 153 m a block at the equator) and **Spawn**
  (Terrarium's own point or one of thirteen big cities): Terrarium's own settings, which its screen cannot set for a
  CityWorld world. Keys `zoom` and `spawn`; a world without them keeps the preset's. Through CityWorld's
  `api.LandPresets`.
- **Real names**: each city is named after the most populous real place within its reach (GeoNames `cities1000`,
  CC BY 4.0, bundled, 172,305 places), on every sign, F3, `/cityinfo` and the map; a city with no real place near
  keeps CityWorld's own name. A city two districts across or more names each district after the biggest real
  place inside it, neighbourhoods included (GeoNames' sections of places, which never name a city). Through
  `api.CitySettlements.SettlementMap.placeName` and `districtName`.
- Data: GHS-SMOD R2023A (epoch 2025, 1 km), European Commission JRC, CC BY 4.0, bundled (3 MB); nothing downloaded.
  Our projection is checked against Terrarium's own once per world and a mismatch is logged.
- Needs CityWorld 7.5. Minecraft 1.21.11 and 1.21.1 (NeoForge).
