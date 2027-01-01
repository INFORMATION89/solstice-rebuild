#!/usr/bin/env python3
"""Makes the city list inside the app from two GeoNames files (CC BY 4.0, see NOTICE.txt).

    python3 -I scripts/cities.py cities15000.txt admin1CodesASCII.txt app/src/main/assets/cities.tsv

A line per city, biggest first: id, name, region, country code, latitude, longitude, time zone,
other names joined by "|". The same input always gives the same bytes.
"""
import re
import sys
import unicodedata

# Parts of another city, and places that were destroyed, abandoned or no longer exist.
LEFT_OUT = {"PPLX", "PPLQ", "PPLH", "PPLW"}
# City districts filed as towns ("Paris 15 Vaugirard", "Zürich (Kreis 11)"), and names holding a web address.
BROKEN = re.compile(r"^(Paris|Marseille) \d\d\b|\(Kreis \d+\)|http")
# Other names are what make the list big, so only the larger cities keep them.
BIG = 100_000


def rows(path):
    # Only "\n" ends a line: a name may hold other characters that Python would split on.
    with open(path, encoding="utf-8", newline="\n") as file:
        for line in file:
            yield line.rstrip("\r\n").split("\t")


def clean(text):
    return "".join(c for c in text if unicodedata.category(c) != "Cc").strip()


def folded(text):
    parts = unicodedata.normalize("NFD", clean(text).lower())
    return "".join(c for c in parts if not unicodedata.category(c).startswith("M"))


def other_names(name, names):
    seen = {folded(name)}
    kept = []
    for other in map(folded, names.split(",")):
        # Past U+024F are other alphabets. "|" separates the names in the list.
        if len(other) > 3 and "|" not in other and all(ord(c) < 0x250 for c in other) and other not in seen:
            seen.add(other)
            kept.append(other)
    return kept


def main(cities, regions, output):
    region_names = {row[0]: row[1] for row in rows(regions)}
    found = [row for row in rows(cities) if row[7] not in LEFT_OUT and not BROKEN.search(row[1])]
    found.sort(key=lambda row: (-int(row[14]), int(row[0])))
    with open(output, "w", encoding="utf-8", newline="\n") as file:
        for row in found:
            fields = [
                row[0],
                row[1],
                region_names.get(f"{row[8]}.{row[10]}", ""),
                row[8],
                f"{float(row[4]):.2f}",
                f"{float(row[5]):.2f}",
                row[17],
            ]
            others = other_names(row[1], row[3]) if int(row[14]) >= BIG else []
            file.write("\t".join([*map(clean, fields), "|".join(others)]) + "\n")
    print(len(found), "cities")


if __name__ == "__main__":
    main(*sys.argv[1:])
