# Lab 2 — Review of the Lab 1 Requirements Against the Quality Checklist

**Reviewed document:** [lab01-requirements.md](lab01-requirements.md) (v1, 62 requirements)
**Result:** [lab02-requirements-v2.md](lab02-requirements-v2.md) (v2, 84 requirements)

## 1. Method

1. **Automated checks.** The requirements linter (`softwaretesting.reqlint`, Java) checks
   the items that can be decided from the text alone: BR2, BR4 (length, one "shall",
   open-ended terms), BR5 (the weak words of the checklist), BR6, BR7, BR15 and BR16.
   Its output is in [lab02-lint-report.md](lab02-lint-report.md).
2. **Manual review.** The remaining items need judgement. Each v1 requirement was read
   against them; the findings are in section 3.
3. **Rewrite.** Every requirement was rewritten in EARS form with priority, business value,
   source and rationale, giving v2. The linter runs on v2 in the unit tests
   (`SpecificationDocumentsTest`), so v2 stays clean when it changes.

## 2. Automated results

| Check | Description | v1 | v2 |
|-------|-------------|----|----|
| BR2 | Unique identifier | 0 / 62 fail | 0 / 84 fail |
| BR4 | Single, concise statement | 5 / 62 fail | 0 / 84 fail |
| BR5 | No weak words | 7 / 62 fail | 0 / 84 fail |
| BR6 | Active voice | 27 / 62 fail | 0 / 84 fail |
| BR7 | Positive statement | 2 / 62 fail | 0 / 84 fail |
| BR15 | Value, source and rationale | 62 / 62 fail | 0 / 84 fail |
| BR16 | At most 60 % high priority | fail (no priorities) | pass (31 of 84 = 37 % H) |

![Requirements failing each checklist item, v1 and v2](../visualizations/lab02-checklist-before-after.svg)

## 3. Findings per checklist item (v1)

| Item | v1 result | Findings in v1 | Change in v2 |
|------|-----------|----------------|--------------|
| BR1 Relates back | Fail | No requirement refers to the problem statement or a business process. | Problem statement split into paragraphs P1–P7; every requirement has a **Source**. |
| BR2 Unique ID | Pass | All IDs unique. | Kept the FR-x.y / NFR-x scheme. |
| BR3 Implementation-neutral | Partial | NFR-10 prescribes "decimal (not floating-point) arithmetic"; NFR-16 prescribes "official APIs". | NFR-13 states the required precision (0.01 EUR) instead; NFR-16 dropped and replaced by the retry rule FR-8.5. |
| BR4 Clear and concise | Fail | Compound requirements: FR-4.2 (create, modify **and** cancel), FR-5.1 (add, edit, view), FR-1.5 (five filters), NFR-7 and NFR-15 (two "shall"). FR-6.1 ends with "etc.". | Split into single requirements (FR-1.5–1.8, FR-4.2/4.4, FR-5.1–5.3); "etc." replaced by a closed list. |
| BR5 Weak words | Fail | "before" (FR-2.10, FR-3.5), "after" (FR-3.3, FR-3.6), "support" (FR-6.1, NFR-3), "normal" (NFR-1). Also "clear message" (FR-2.9) and "latest" (NFR-13). | Time words replaced by exact times ("from 09:30 to 16:00", "within 1 minute"); "normal load" replaced by "1,000 searches per minute"; messages quoted exactly. |
| BR6 Active voice | Fail | 27 requirements use "shall be …", e.g. "The base fare shall be calculated". | All requirements name the actor: "The system shall calculate …". |
| BR7 Positive statement | Fail | FR-4.4 "shall not be modifiable"; FR-5.3 "shall not be in the future". | Positive form (FR-4.2, FR-4.4 "while … later than the current time"). One justified negative left: NFR-8 "store no full card numbers" (security). Future ideas moved to Appendix A. |
| BR8 Complete | Fail | "2 to N legs" (FR-1.4); "50 % discount" without saying of what; "price range" without currency; "refund policy" without deadline; pricing rules kept in a separate assumptions table. | Values fixed (6 legs, EUR, 14 days, 168 hours); glossary defines base fare and ticket price; assumptions A-1 to A-7 moved into the requirements (FR-2.2–FR-2.7). |
| BR9 Testable | Partial | FR-2.9 "clear message" and NFR-13 "work on the latest two versions" have no pass criterion. | Exact message text; NFR-16 "passes the end-to-end test suite on the two most recent major versions". |
| BR10 Consistent | Partial | FR-4.2 "create reservation" duplicates FR-3.6; FR-2.8 overlaps FR-6.1; "booking" and "reservation" used as synonyms. | Duplicate removed; glossary separates booking and reservation. |
| BR11 Viable | Pass, with open values | All functions are possible with current technology. The new limits (20 tickets, 6 legs, 1,000 searches/min) are proposals. | Marked with source "Product owner"; to be confirmed in the stakeholder review (FQ1). |
| BR12 Preconditions and triggers | Fail | Few requirements say when they apply. | EARS "When …" and "While …" clauses, e.g. FR-3.7 "When the user confirms payment". |
| BR13 Exception scenarios | Fail | Missing: payment declined, export failure, coupon errors, under-60 user adding "over 60s" card, failed booking with captured payment. | Added FR-1.11–1.13, FR-2.9, FR-2.11, FR-3.8, FR-3.9, FR-4.7, FR-5.4–5.6, FR-7.5, FR-8.5, NFR-5. |
| BR14 Rationale | Fail | No rationale. | **Rationale** column; related requirements referenced (e.g. FR-2.7 → FR-2.4 to FR-2.6). |
| BR15 Value, source, rationale | Fail | None of the three. | **Value**, **Source** and **Rationale** columns on every row. |
| BR16 Priorities ≤ 60 % high | Fail | No priorities. | 31 H (37 %), 43 M, 10 L. |

## 4. Final quality checks

**FQ1.** Stakeholders who must review each requirement group:

| Stakeholder | Requirements to review |
|-------------|------------------------|
| Product owner | All FR; NFR-1, NFR-2, NFR-14, NFR-16, NFR-17, NFR-19 |
| Pricing / revenue team | FR-2.1–FR-2.12, FR-6.1–FR-6.4, NFR-13, NFR-19 |
| Finance | FR-8.1–FR-8.5, NFR-5, NFR-10, NFR-13, NFR-21 |
| Accounting system owners (SAP, QuickBooks, Microsoft AX) | FR-8.4, FR-8.5 |
| Payment provider | FR-3.9, NFR-5, NFR-8 |
| Security officer / DPO | NFR-6 to NFR-12 |
| Operations / support | FR-3.7, FR-3.8, FR-4.5, NFR-3, NFR-4, NFR-22 |
| Ticket office and call centre | FR-4.1 |
| Translators | FR-7.1–FR-7.5, NFR-18 |
| Development team | All |
| QA team | All; NFR-20 |

**FQ2.** The circulation list for the final review is the table above. Each stakeholder
receives only the requirement IDs in their row.
