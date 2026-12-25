# CityWorld: Terrarium Compatibility

**Real cities where the real world has them.** An add-on for
[CityWorld ReForged](https://www.curseforge.com/minecraft/mc-mods/cityworld-reforged) on
[Terrarium Expanded](https://www.curseforge.com/minecraft/mc-mods/terrarium-expanded)'s Earth: CityWorld's cities
go where the real towns are, as big as they really are, with the towers where the real city centre is.

**Needs CityWorld ReForged 7.5 or newer and Terrarium Expanded.** For Minecraft 1.21.11 and 1.21.1, on **NeoForge**
and on **Fabric** (CityWorld 7.7.1 or newer there): pick the file for your version and loader.

## Setting it up

1. On the Create World screen pick a CityWorld world type (Modern, Apocalypse, Classic, Destroyed or Sparse) and press
   **Customize**.
2. Set **Land** to **Vanilla, cities apart**, and **Terrain from** to Terrarium Expanded's Earth.
3. Under **Real-world places (Terrarium)**, pick which places become cities with **Real towns**, Terrarium's
   **Zoom**, and where you **Spawn**.

That is all. On a server, a new Terrarium world with CityWorld gets "Cities and towns" at Terrarium's own zoom and
spawn without any setting.

## What it does

CityWorld places one city in each patch of land the size of its city spacing. With this add-on, that city is the
**biggest real town** in the patch:

- **Where:** on the town's densest ground, so a capital's towers stand on its real centre and not its edge.
- **How big:** as wide as the town and its suburbs. At Terrarium's higher zooms, a big city spreads across
  several districts and a market town is one.
- **What it is called:** the real name. London is London, Tokyo is Tokyo, and a market town keeps its own name.
  A big city's districts are named after the real places in them: drive from Watford through central London to Sutton, with the
  name on the town boards, the building signs, F3 and the map, and London on the highway signs.
- **What is built:** towers and civic buildings where the real place is a city centre, offices, shops and
  factories in dense town, low-rise and houses in the suburbs, farms beyond.
- **Highways** join the cities as usual. In CityWorld 7.5 they bridge Terrarium's rivers and lakes at the water's
  real level, and long deep crossings can go under the water in glass tubes.

The ground still decides: a town under the sea, too high or too rough becomes a smaller city, or the patch's next
town gets the city instead.

| Real towns | Which places become cities |
|---|---|
| **Cities and towns** (default) | dense towns and bigger |
| Down to villages | villages too, where a patch has nothing bigger |
| Big cities only | city centres only |
| Off | CityWorld places its cities as usual |

**Zoom** is how much of the real world one block is: 611 m at the equator at 8 (Terrarium's own default), half
that at each step up, to 38 m at 12. A new world on the Customize screen starts at **10** (153 m), where London,
Paris or Tokyo spread over several districts and more of each country's towns get a city of their own. At 8 a real
city is only a few dozen blocks across. Above 8 Terrarium downloads its map tiles as you explore, so new land takes a
moment longer to appear.

**Spawn**: Terrarium's own point, by Lake Victoria, or start in London, New York, Tokyo, Paris, Berlin, Moscow, Cairo, Cape Town, Sydney, Rio de Janeiro, San Francisco, Mumbai and Singapore.

Terrarium has its own screen for these, but a CityWorld world never reaches it; these rows set them instead.

A world made before you added this add-on keeps its cities where they are.

## Data

No downloads: the map of the world's settlements and the place names are in the jar (6 MB). The settlements are the
**Global Human Settlement Layer** (GHS-SMOD R2023A, 2025, 1 km), European Commission, Joint Research Centre; the
names are **[GeoNames](https://www.geonames.org/)** (every place over 1,000 people). Both are used under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Thanks to intplex, Terrarium Expanded's
author, for suggesting it.

Source and issues: [GitHub](https://github.com/Sablednah/CityWorld-Terrarium). GPL-3.0.
