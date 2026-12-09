#!/usr/bin/env python3
"""Pack GeoNames' cities1000 (every place over 1,000 people, CC BY 4.0) into the add-on's places.bin.

usage: pack_places.py <cities1000.txt> <out places.bin>

Format (big-endian, read by PlaceNames.java): magic "CWPN", int version 1, int count, then per place:
int latitude e5, int longitude e5, int population, byte rank (2 capital, 1 an admin seat, 0 other, -1 a section of a
place: a neighbourhood, which names a district but never a city), short name length, name UTF-8. Kept: populated
places (feature class P) but historical, abandoned, destroyed or former capitals.
"""
import struct, sys
src, out = sys.argv[1], sys.argv[2]
SKIP = {'PPLH', 'PPLQ', 'PPLW', 'PPLCH', 'PPLR'}
rows = []
with open(src, encoding='utf-8') as f:
    for line in f:
        c = line.rstrip('\n').split('\t')
        if len(c) < 15 or c[6] != 'P' or c[7] in SKIP:
            continue
        name = c[1].strip()
        if not name:
            continue
        rank = 2 if c[7] == 'PPLC' else 1 if c[7].startswith('PPLA') else -1 if c[7] == 'PPLX' else 0
        rows.append((round(float(c[4]) * 1e5), round(float(c[5]) * 1e5), int(c[14] or 0), rank, name))
rows.sort(key=lambda r: (r[0], r[1]))
with open(out, 'wb') as o:
    o.write(b'CWPN' + struct.pack('>ii', 1, len(rows)))
    for lat, lon, pop, rank, name in rows:
        b = name.encode('utf-8')
        o.write(struct.pack('>iiibH', lat, lon, pop, rank, len(b)) + b)
print(len(rows), 'places')
