# Eligibility Rules Spec

Source rules this engine models: the Medicaid community engagement
(work) requirement added by Public Law 119-21, Sec. 71119, and CMS's
interim final rule (June 2026). This is a simplified summary for a
demo project, not legal guidance. All data in this repo is synthetic.

## 1. Who is subject
A person is subject to the requirement if ALL are true:
- Age 19 to 64
- In the adult expansion group
- Not pregnant
- Not enrolled in Medicare

Anyone else: NOT_SUBJECT.

## 2. Mandatory exemptions (any one exempts)
- Former foster youth (under 26)
- American Indian / Alaska Native
- Parent or caretaker of a child 13 or younger, or of a disabled person
- Veteran with a total disability rating
- Medically frail
- Already meeting TANF or SNAP work requirements
- In a drug or alcohol treatment program
- Inmate of a public institution
- Pregnant or postpartum

## 3. Optional hardship exemptions (state may allow)
- Inpatient care or travel for medical care
- Lives in a federally declared disaster county
- County unemployment at least 8%, or at least 1.5x the national rate

## 4. Compliance tests (meet any one, per month)
- 80+ hours of work, community service, or a work program
- Enrolled in school at least half time
- Any combination of the above totaling 80+ hours
- Monthly income at least federal minimum wage x 80 hours ($580 in 2026)

## 5. Process
- Applicants: verify compliance for at least 1 month before applying
- Renewals: verify at least 1 month in the period
- Not verified: person gets 30 days to show compliance before denial
- States must implement by January 1, 2027

## 6. Engine outcomes
- NOT_SUBJECT: outside the covered group
- EXEMPT: meets a mandatory or allowed hardship exemption (with reason)
- COMPLIANT: meets a compliance test (with which test)
- PENDING_VERIFICATION: missing data, 30-day notice issued
- NON_COMPLIANT: not met after the notice period
