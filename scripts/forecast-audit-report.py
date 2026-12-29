"""Build the portable Forecast contact sheet with Python's standard library."""

import base64
import html
import json
from pathlib import Path
import struct
import sys


SCENARIOS = {
    "preview-same-time": "Same-time preview",
    "preview-distant": "Distant preview",
    "forecast-compact-rtl": "Compact RTL at 200%",
    "forecast-compact-rtl-summary": "Compact RTL at 200%, scrolled",
    "forecast-day": "Tijuana day",
    "forecast-sunset": "Seoul sunset",
    "forecast-night": "Tokyo night",
}
METHOD = (
    "Sample, city, feels-like label, numeral and optional summary are screened on the three sky captures. "
    "Each sample needs five pixels that match the expected opaque sky ink. "
    "The script uses the less favorable median of the two-pixel strips above and below the visible text bounds. "
    "It converts sRGB channels to linear light, then divides the lighter luminance plus 0.05 by the "
    "darker luminance plus 0.05. The screening thresholds are 4.5:1 for labels and 3:1 for the hero numeral."
)
LIMITS = (
    "Nearby strip medians are a proxy for sky behind the glyphs. Grain, antialiasing, neighboring content "
    "and clipping can affect the result. Missing ink or unavailable strips yield an unknown result. "
    "A threshold result only covers the sampled labels in these still frames. "
    "Buttons, status icons, transient frames and spoken accessibility require separate checks. "
    "Coordinates start at the PNG crop. Visible bounds follow Compose clipping and the crop. "
    "Touch bounds are reported separately. Dp uses the test viewport density, including virtual compact sizing. "
    "A missing element may be offscreen or absent. Gaps use clipped semantic bounds, including their text metrics."
)


def table(headers, rows):
    head = "".join(f"<th scope='col'>{html.escape(value)}</th>" for value in headers)
    body = "".join(
        "<tr>" + "".join(f"<td>{html.escape(str(value))}</td>" for value in row) + "</tr>"
        for row in rows
    )
    return f"<table><thead><tr>{head}</tr></thead><tbody>{body}</tbody></table>"


def rectangle(bounds):
    return " / ".join(f"{bounds[key]:.1f}" for key in ("left", "top", "width", "height"))


def render_card(title, data, png):
    metadata = (
        f"{data['locale']} · {data['direction']} · {data['fontScale'] * 100:.0f}% · "
        f"{data['theme']} theme · {data['viewport']['dp']['width']:.0f} × "
        f"{data['viewport']['dp']['height']:.0f} dp"
    )
    details = table(
        ("Element", "Visible px", "Visible dp", "Touch dp"),
        (
            (name, rectangle(entry["visible"]["px"]), rectangle(entry["visible"]["dp"]),
             rectangle(entry["touch"]["dp"]) if "touch" in entry else "")
            for name, entry in data["elements"].items()
        ),
    )
    gaps = table(
        ("Spacing", "px", "dp"),
        ((name, f"{gap['px']:.1f}", f"{gap['dp']:.1f}") for name, gap in data["spacing"].items()),
    )
    contrast = table(
        ("Text", "Ratio", "Threshold", "Result"),
        (
            (name, f"{sample['ratio']:.2f}:1" if "ratio" in sample else "",
             f"{sample['threshold']:.1f}:1", sample.get("reason", sample["status"]))
            for name, sample in data["contrast"].items()
        ),
    ) if data["contrast"] else ""
    encoded = base64.b64encode(png).decode("ascii")
    return f"""<article>
<h2>{html.escape(title)}</h2>
<p>{html.escape(metadata)}</p>
<img alt="{html.escape(title, quote=True)}" src="data:image/png;base64,{encoded}">
{contrast}
<details><summary>Element bounds and spacing</summary>
<p>Coordinates show left / top / width / height.</p>{details}{gaps}
</details>
</article>"""


def main(directory, run, revision):
    root = Path(directory)
    scenarios = []
    cards = []
    for name, title in SCENARIOS.items():
        data = json.loads((root / f"{name}.json").read_text(encoding="utf-8"))
        if data["run"] != run or data["image"] != f"{name}.png":
            raise ValueError(f"Unexpected capture identity for {name}")
        png = (root / data["image"]).read_bytes()
        expected_size = tuple(int(data["viewport"]["px"][axis]) for axis in ("width", "height"))
        if png[:16] != b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR" or struct.unpack(">II", png[16:24]) != expected_size:
            raise ValueError(f"PNG dimensions do not match metadata for {name}")
        data["title"] = title
        scenarios.append(data)
        cards.append(render_card(title, data, png))

    report = {
        "schemaVersion": 1, "revision": revision, "run": run,
        "contrastMethod": METHOD, "limitations": LIMITS, "scenarios": scenarios,
    }
    structured = json.dumps(report, ensure_ascii=False, indent=2)
    (root / "report.json").write_text(structured + "\n", encoding="utf-8")
    embedded = structured.replace("<", "\\u003c")
    device = scenarios[0]
    page = f"""<!doctype html>
<html lang="en">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Solstice Forecast audit</title>
<style>
  * {{ box-sizing: border-box; }}
  body {{ margin: 0 auto; padding: 1.5rem; max-width: 110rem; background: #f2f4f6;
          color: #16242e; font: 1rem/1.5 system-ui, sans-serif; }}
  main {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 24rem), 1fr)); gap: 1rem; }}
  article {{ background: white; border: 1px solid #c8d1d8; border-radius: 12px; padding: 1rem; overflow: auto; }}
  h1, h2 {{ line-height: 1.15; margin: 0 0 .5rem; }}
  article p {{ margin: 0 0 .75rem; }}
  img {{ display: block; margin: 0 auto 1rem; width: auto; max-width: 100%; max-height: 38rem; }}
  table {{ width: 100%; border-collapse: collapse; margin: .5rem 0; font-size: .8rem; }}
  th, td {{ text-align: left; padding: .35rem; border-bottom: 1px solid #d3dbe0; }}
  summary {{ cursor: pointer; padding: .35rem 0; }}
  code {{ overflow-wrap: anywhere; }}
</style>
<header><h1>Solstice Forecast audit</h1>
<p>{html.escape(device['deviceModel'])} · API {device['androidApi']} · <code>{html.escape(revision)}</code></p>
<p>{html.escape(METHOD)}</p><p>{html.escape(LIMITS)}</p></header>
<main>{''.join(cards)}</main>
<script type="application/json" id="audit-data">{embedded}</script>
</html>
"""
    (root / "index.html").write_text(page, encoding="utf-8")


if __name__ == "__main__":
    main(*sys.argv[1:])
