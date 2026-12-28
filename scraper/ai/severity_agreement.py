"""Inter-rater agreement. Usage (repo root):
   python3 scraper/ai/severity_agreement.py rater_sheet_filled.csv [second_sheet.csv ...]
Compares each filled sheet (column your_rating_1to4) with the labels in severity_labels_v1.json
and prints quadratic-weighted Cohen's kappa, exact agreement and within-one-level agreement."""
import csv, json, sys
from pathlib import Path
from sklearn.metrics import cohen_kappa_score
ROOT = Path(__file__).resolve().parents[2]
base = {x["name"]: x["label"] for x in json.loads((ROOT / "data/severity_labels/severity_labels_v1.json").read_text())["labels"]}
for path in sys.argv[1:]:
    a, b = [], []
    for row in csv.DictReader(open(path, encoding="utf-8")):
        v = (row.get("your_rating_1to4") or "").strip()
        if v and row["breach"] in base:
            a.append(base[row["breach"]]); b.append(int(v))
    if len(a) < 10:
        print(path, "too few ratings"); continue
    print(path, "n=%d  QWK=%.3f  exact=%.2f  within1=%.2f" % (len(a), cohen_kappa_score(a, b, weights="quadratic"),
          sum(x == y for x, y in zip(a, b)) / len(a), sum(abs(x - y) <= 1 for x, y in zip(a, b)) / len(a)))
