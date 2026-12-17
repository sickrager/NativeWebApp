#!/usr/bin/env python3
"""Locale-Paritaets-Guard (Regel 38, refs #283).

Prueft die strings.xml aller values-Locale gegen die Basis:
- keine Zusatzschluessel ohne Basis-Vorlage (Erbsubstanz fuer erbende
  Locale wie en-rGB/es-rAR ist erlaubt, solange jeder vorhandene
  Schlüssel in der Basis existiert),
- Platzhalter- (%n$s/%n$d) und CDATA-Paritaet je vorhandenem Schluessel
  (gleiche Logik wie die programmatische Verifikation vor PR #217).

Nur lesend. Fehlgeschlagene Pruefungen melden je Schlüssel einen
GitHub-Annotations-Fehler und lassen den Job rot enden.
"""
import re
from pathlib import Path

RES = Path("app/src/main/res")
BASE_DIR = RES / "values"


def entries(text: str) -> dict:
    out = {}
    for m in re.finditer(r'<string\s[^>]*?name="([^"]+)"[^>]*>(.*?)</string>', text, re.S):
        if re.search(r'translatable="false"', m.group(0)):
            continue
        out[m.group(1)] = m.group(2)
    for m in re.finditer(r'<string-array\s[^>]*?name="([^"]+)"', text):
        out["array:" + m.group(1)] = None
    return out


def sig(value) -> str:
    if value is None:
        return "array"
    ph = ",".join(sorted(re.findall(r'%\d+\$[sd]', value)))
    cdata = "CDATA" if "<![CDATA[" in value else "-"
    return ph + "/" + cdata


def main() -> int:
    errors = []
    base = entries((BASE_DIR / "strings.xml").read_text(encoding="utf-8"))
    locales = [d for d in sorted(RES.glob("values-*")) if (d / "strings.xml").is_file()]
    for d in locales:
        loc = entries((d / "strings.xml").read_text(encoding="utf-8"))
        for k in sorted(set(loc) - set(base)):
            errors.append(f"{d.name}: Zusatzschluessel ohne Basis: {k}")
        for k in sorted(set(loc) & set(base)):
            if sig(loc[k]) != sig(base[k]):
                errors.append(f"{d.name}: Platzhalter-/CDATA-Abweichung bei Schluessel {k}")
    if errors:
        for e in errors:
            print(f"::error::{e}")
        return 1
    print(f"Locale-Paritaet ok ({len(locales)} Locale gegen Basis geprueft).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
