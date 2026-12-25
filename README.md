# CityWorld: Terrarium Compatibility

An add-on for [CityWorld ReForged](https://github.com/Sablednah/CityWorld-ReForged) that puts CityWorld's cities
where the real world's are, on [Terrarium Expanded](https://github.com/intplex/terrarium-expanded)'s Earth.

![England and Wales on JourneyMap: London, Birmingham, Manchester and Leeds as cities, towns between, highways joining them](images/england-and-wales-on-the-map.jpg)

With CityWorld's **vanilla-land** mode following Terrarium's Earth (Customize → Land: Vanilla, cities apart; Terrain from:
Terrarium Expanded's Earth), CityWorld normally rolls one city per city spacing wherever the ground suits it. With
this add-on, each spacing's city goes to its **biggest real town** instead:

- **where** — on the town's densest ground (a real city's centre, not its edge);
- **how big** — as wide as the town and its suburbs, so a capital at a high zoom is several districts across and
  a market town is one;
- **what it is called** — the real place's name: the most populous town within the city's reach, so London's
  city is London (not Westminster); and in a city of two districts across or more, each district takes the biggest
  real place inside it, neighbourhoods included (Watford, Brent, Sutton), with the city's own name at its heart. Town boards, building signs, F3,
  `/cityinfo` and the map show the district; highway signs show the city;
- **what is built** — towers and civic buildings where the real place is an urban centre, offices and shops in its
  dense parts, low-rise and houses where it thins to suburbs, farms beyond.

The ground's own tests still stand: a town under the sea, too high or too rough is tried a size smaller, then the
spacing's next town is tried.

## Settings

Three rows on CityWorld's Customize screen, under **Real-world places (Terrarium)** (active when the land follows
Terrarium's Earth):

| Real towns | |
|---|---|
| **Cities and towns** (default) | dense towns and up become cities |
| Down to villages | a village too, where a spacing has nothing bigger |
| Big cities only | urban centres only |
| Off | cities are placed as CityWorld places them |

| Zoom | metres a block at the equator |
|---|---|
| 8 (Terrarium's own default) | 611 — a real city is a few dozen blocks, most are one district |
| 9 | 306 |
| **10** (a new world on this screen) | 153 — a big city spreads over several districts |
| 11 | 76 |
| 12 | 38 |

**Spawn**: Terrarium's own point (by Lake Victoria, the default) or one of London, New York, Tokyo, Paris, Berlin, Moscow, Cairo, Cape Town, Sydney, Rio de Janeiro, San Francisco, Mumbai and Singapore.

Terrarium has its own screen for zoom and spawn, but a CityWorld world borrows Terrarium's Earth preset as it ships
(zoom 8), so that screen never sees it. These two rows set them instead, through CityWorld's `api.LandPresets`.
Above zoom 8 Terrarium downloads its map tiles as you explore, so new land takes a moment longer to appear.

In a world's settings JSON:
`"addons": {"cityworld_terrarium": {"cities": "towns", "zoom": "10", "spawn": "london"}}` — `cities`: `towns`,
`villages`, `cities`, `off`; `zoom`: `8`–`12` or `preset`; `spawn`: `preset`, `london`, `new_york`, `tokyo`, `paris`,
`berlin`, `moscow`, `cairo`, `cape_town`, `sydney`, `rio`, `san_francisco`, `mumbai`, `singapore`. A new world with no
such entry (made on a server, say) gets `towns` at the preset's zoom and spawn; a world made before this add-on keeps
its cities where they were.

## Needs

- CityWorld ReForged **7.5** or later (its `api.CitySettlements`, with `placeName`, `api.CustomizeRows` and `api.LandPresets`);
  on Fabric **7.7.1** or later, CityWorld's first Fabric release.
- Terrarium Expanded, for there to be an Earth to read. Without it the add-on does nothing.
- Minecraft 1.21.11 and 1.21.1, on NeoForge or Fabric — where Terrarium Expanded is. A Fabric jar says so in its
  name (`+mc1.21.11-fabric`), and each loader has a branch of its own (`main`, `mc1.21.11-fabric`).

No tiles are downloaded: the settlement map and the place names ship in the jar (6 MB for the whole world).

## Data and credits

Settlement classes come from **GHS-SMOD R2023A** (epoch 2025, 1 km, World Mollweide), the Global Human Settlement
Layer's Degree of Urbanisation grid:

> Schiavina M., Melchiorri M., Pesaresi M. (2023): GHS-SMOD R2023A — GHS settlement layers, application of the
> Degree of Urbanisation methodology (stage I) to GHS-POP R2023A and GHS-BUILT-S R2023A, multitemporal (1975-2030).
> European Commission, Joint Research Centre (JRC). doi:10.2905/A0DF7A6F-49DE-46EA-9BDE-563437A6E2BA

Used under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The grid is reduced to six classes (none,
village, suburb, outskirts, town, city) and repacked by `scripts/pack_settlements.py`; no other change.

City names come from **[GeoNames](https://www.geonames.org/)**' `cities1000` (every populated place of 1,000 people
or more), used under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Kept: each place's name, position,
population, whether it is a capital or an administrative seat, and whether it is part of a bigger place (those name
districts, never cities); left out: historical, abandoned or destroyed places. Repacked by `scripts/pack_places.py`; no other change.

Thanks to intplex, Terrarium Expanded's author, who suggested the dataset and opened Terrarium's integration API.

## Licence

GPL-3.0-only, as CityWorld is. The bundled data stays CC BY 4.0.
