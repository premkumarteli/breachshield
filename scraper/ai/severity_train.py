"""
Train the BreachShield severity model (additive, monotone, non-negative ridge).

Inputs : data/processed/labeled_breaches.json       (HIBP catalog, 1,034 breaches)
         data/severity_labels/severity_labels_v1.json (250 human-style severity ratings, 1-4)
Outputs: backend/analytics/severityModel.json        (weights used by Node at runtime)
         data/severity_labels/severity_report.json   (cross-validated metrics)

Run from the repository root:   python3 scraper/ai/severity_train.py

Why this model: with 250 labels a transparent additive model that can only ADD risk
(non-negative weights) beat logistic regression and XGBoost in repeated 5-fold CV, and it
can never rank a breach lower because it contains MORE sensitive data. The old rubric
labels are NOT used for training; they are only a comparison baseline.
"""
import json, re, sys, warnings
from pathlib import Path
import numpy as np
from sklearn.linear_model import Ridge
from sklearn.metrics import accuracy_score, cohen_kappa_score, f1_score, mean_absolute_error
from sklearn.model_selection import RepeatedStratifiedKFold

warnings.filterwarnings("ignore")
ROOT = Path(__file__).resolve().parents[2]
CATALOG = ROOT / "data/processed/labeled_breaches.json"
LABELS = ROOT / "data/severity_labels/severity_labels_v1.json"
MODEL_OUT = ROOT / "backend/analytics/severityModel.json"
REPORT_OUT = ROOT / "data/severity_labels/severity_report.json"

PW_CATS = ["plaintext", "unsalted_fast", "weak_salted", "strong", "unknown_hash"]
ALPHA = 1.0
# Expert guardrail (NIST SP 800-122 "high impact" kinds of PII): a breach containing any of
# these is never scored below HIGH (expected level 3.0), even if the 250 labels are too few
# to learn it. Applied identically in training evaluation and in the Node runtime.
CRITICAL = [
    "Government issued IDs", "Passport numbers", "Social security numbers", "Bank account numbers",
    "Credit cards", "Credit card CVV", "Personal health data", "Sexual orientations", "HIV statuses",
    "PINs", "Driver's licenses",
]
FLOOR = 3.0


def pw_storage(classes, desc):
    """How the passwords were stored, read from the breach description (None if no passwords)."""
    if "Passwords" not in classes:
        return None
    t = re.sub(r"<[^>]+>", " ", desc or "").lower()
    if re.search(r"plain[- ]?text|cleartext|unencrypted", t):
        return "plaintext"
    if re.search(r"bcrypt|argon|scrypt|pbkdf", t):
        return "strong"
    if re.search(r"weakly stored salted|weak implementation", t):
        return "weak_salted"
    if re.search(r"unsalted|without (a )?salt|no salt|easily crack|quickly crack|rapidly crack|descrypt|crackable", t):
        return "unsalted_fast"
    if re.search(r"md5|sha-?1\b", t) and not re.search(r"salt", t):
        return "unsalted_fast"
    if re.search(r"salted|sha-?512|sha-?256", t):
        return "weak_salted"
    return "unknown_hash"


def build_vocab(records, min_count=3):
    from collections import Counter
    c = Counter(k for r in records for k in r["DataClasses"])
    return sorted(k for k, v in c.items() if v >= min_count and k != "Passwords")


def featurize(r, vocab):
    cls = set(r["DataClasses"])
    st = pw_storage(cls, r.get("Description", ""))
    row = [1.0 if v in cls else 0.0 for v in vocab]
    row.append(1.0 if "Passwords" in cls else 0.0)
    row += [1.0 if st == c else 0.0 for c in PW_CATS]
    row.append(1.0 if r.get("IsSensitive") else 0.0)
    return row


def feature_names(vocab):
    return vocab + ["Passwords"] + ["pw_" + c for c in PW_CATS] + ["IsSensitive"]


def with_floor(pred, records):
    out = pred.copy()
    for i, r in enumerate(records):
        if set(r["DataClasses"]) & set(CRITICAL):
            out[i] = max(out[i], FLOOR)
    return out


def metrics(yt, yp):
    return dict(
        accuracy=float(accuracy_score(yt, yp)),
        mae=float(mean_absolute_error(yt, yp)),
        qwk=float(cohen_kappa_score(yt, yp, weights="quadratic")),
        macro_f1=float(f1_score(yt, yp, average="macro")),
        within_one_level=float(np.mean(np.abs(yt - yp) <= 1)),
    )


def main():
    catalog = json.loads(CATALOG.read_text())
    by_name = {r["Name"]: r for r in catalog}
    lab = json.loads(LABELS.read_text())["labels"]
    recs = [by_name[x["name"]] for x in lab]
    y = np.array([x["label"] for x in lab])
    vocab = build_vocab(catalog)
    names = feature_names(vocab)
    X = np.array([featurize(r, vocab) for r in recs])

    old = np.array([{"LOW": 1, "MEDIUM": 2, "HIGH": 3, "CRITICAL": 4}[r["severity"]] for r in recs])
    report = {
        "n_labels": int(len(y)),
        "label_counts": {int(k): int((y == k).sum()) for k in range(1, 5)},
        "baseline_majority_class": metrics(y, np.full_like(y, 2)),
        "baseline_old_rubric": metrics(y, old),
    }

    reps = 4
    rskf = RepeatedStratifiedKFold(n_splits=5, n_repeats=reps, random_state=1)
    P = np.zeros((reps, len(y)))
    Pf = np.zeros((reps, len(y)))
    for i, (tr, te) in enumerate(rskf.split(X, y)):
        m = Ridge(alpha=ALPHA, positive=True).fit(X[tr], y[tr])
        raw = m.predict(X[te])
        P[i // 5, te] = np.clip(np.rint(raw), 1, 4)
        Pf[i // 5, te] = np.clip(np.rint(with_floor(raw, [recs[j] for j in te])), 1, 4)

    def avg(M):
        ms = [metrics(y, M[r].astype(int)) for r in range(reps)]
        return {k: round(float(np.mean([x[k] for x in ms])), 3) for k in ms[0]}

    report["cv_ridge_nonneg"] = avg(P)
    report["cv_ridge_nonneg_with_guardrail"] = avg(Pf)
    report["cv_protocol"] = "repeated stratified 5-fold x4 on the 250 labels (each breach is one row; no row appears in both train and test)"

    final = Ridge(alpha=ALPHA, positive=True).fit(X, y)
    weights = {n: round(float(c), 4) for n, c in zip(names, final.coef_) if c > 1e-6}
    model = {
        "version": "severity-v1",
        "type": "non-negative ridge (additive, monotone)",
        "alpha": ALPHA,
        "intercept": round(float(final.intercept_), 4),
        "weights": weights,
        "critical_classes": CRITICAL,
        "critical_floor": FLOOR,
        "level_cutoffs_expected": {"MEDIUM": 1.5, "HIGH": 2.5, "CRITICAL": 3.5},
        "trained_on": f"{len(y)} single-rater severity labels",
    }
    MODEL_OUT.write_text(json.dumps(model, indent=1))
    REPORT_OUT.write_text(json.dumps(report, indent=1))
    print(json.dumps(report, indent=1))
    print("weights kept:", len(weights), "of", len(names))


if __name__ == "__main__":
    sys.exit(main())
