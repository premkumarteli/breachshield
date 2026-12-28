# Severity model (severity-v1): what it is, how it was built, what it can and cannot claim

## One-paragraph description (safe to paste in the report)
The risk score is produced by a small additive model trained on 250 breaches from the Have I Been
Pwned catalog that were rated for severity (1 Low to 4 Severe) by a single rater against a written
rubric adapted from ENISA's breach-severity recommendations and NIST SP 800-122. Inputs are the
kinds of data exposed, how passwords were stored (read from the breach description when known),
and whether the service is sensitive in nature. Weights are constrained to be non-negative, so
exposing more sensitive data can never lower the score. A guardrail floors breaches containing
government IDs, bank/card data or health data at HIGH. In repeated 5-fold cross-validation on the
250 labels it reached quadratic-weighted kappa 0.78 against the ratings, compared with 0.54 for the
project's earlier hand-written formula.

## Results (data/severity_labels/severity_report.json)
| Scorer | Accuracy | MAE (levels) | QWK | Macro-F1 |
|---|---|---|---|---|
| Always predict "Moderate" | 0.47 | 0.68 | 0.00 | 0.16 |
| Earlier hand-written rubric | 0.48 | 0.57 | 0.54 | 0.50 |
| Severity-v1 (non-negative ridge) | 0.71 | 0.30 | 0.77 | 0.68 |
| Severity-v1 + guardrail | 0.71 | 0.30 | 0.78 | 0.68 |
(Logistic regression and XGBoost with monotone constraints scored QWK 0.72 and 0.74 in the same protocol; the simpler additive model was at least as good, so it is the one deployed.)

## What this does NOT show (say this before an examiner does)
1. Single rater. Labels come from one rater. Until at least one teammate rates the 40-breach sheet
   (`data/severity_labels/rater_sheet_40.csv`) and `severity_agreement.py` is run, the numbers measure
   agreement with that rater, not with "true risk". There is no ground truth for individual harm.
2. Small sample. 250 labels; cross-validation estimates are noisy (expect roughly +/-0.05 QWK).
3. Guardrail threshold (3.0) and the class list were chosen after seeing the training weights.
   The guardrail row is therefore slightly optimistic.
4. Same-source data. All 250 are HIBP catalog breaches. Live Telegram rows have no description or
   IsSensitive flag, so password storage is inferred only from the text (plaintext if a non-hash
   value follows "password"), otherwise treated as an unknown hash.
5. The earlier hand-written rubric was designed for a different purpose (and never validated); the
   comparison shows it disagrees with these ratings, not that it is "wrong".
6. Not used in the score: the older XGBoost/CNN/RNN/Transformer outputs. They are still reported
   (`mlRisk.mlScore`) for reference, but their labels came from the old formula, so they are not an
   independent signal.

## Reproduce
    python3 scraper/ai/severity_train.py        # trains, cross-validates, writes backend/analytics/severityModel.json
    cd backend && npm test                      # includes monotonicity / guardrail / bug-regression tests
    python3 scraper/ai/severity_agreement.py filled_sheet.csv   # after a teammate rates the sheet

## Viva questions to expect
* "Is this machine learning?" Yes, a regularised linear model fitted to rated examples; its weights are
  readable in severityModel.json. It is deliberately simple because 250 labels cannot support more.
* "Why not XGBoost?" It did not beat the additive model on this data and cannot guarantee monotonicity
  without extra constraints; interpretability matters for a score shown to users.
* "How do you know it is right?" We do not claim ground truth. We report agreement with a written
  rubric, cross-validated, plus inter-rater agreement once teammates have rated the sample.
