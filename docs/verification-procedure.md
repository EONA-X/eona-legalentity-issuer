# Minimal verification procedure for the LegalPersonCredential

The EONA-X authority issues a `LegalPersonCredential` to a holder DID only if an attestation row exists for that DID
(`legal_person_attestation`, one row per holder). The row is written only after this procedure approves the request.

## Scope and limits

The procedure covers the claims of the credential: `name` (optional), `registrationNumber.type` (`VAT_ID`, `LEI` or
`EORI`) and `registrationNumber.value`, `legalAddress.countryCode`, `headquartersAddress.countryCode`.

The credential uses Gaia-X claim names but is not Gaia-X compliant. EONA-X verifies the registration number and the
country against public registries and records the applicant's mandate. It does not assert financial standing,
beneficial ownership or sanctions status.

## Process

![Verification procedure](verification-procedure.svg)

BPMN lanes: applicant, EONA-X authority, registry services, issuer service. The request is rejected if the registry
check fails (no active, consistent registration) or if the operator does not approve; no row is written in either case.

## Requirements

| Id | Requirement |
| --- | --- |
| R1 | The request carries the holder DID, `registrationNumber.type` and `.value`, `legalAddress.countryCode`, `headquartersAddress.countryCode`, and optionally `name`. A request missing one of the mandatory values is not processed. |
| R2 | The holder DID resolves, and the request reaches the issuer authenticated by that DID (the holder requests the credential through its own identity hub). A DID that cannot be resolved or authenticated is rejected. |
| R3 | The registration number exists and is active in the authoritative registry for its type: `VAT_ID` in VIES, `LEI` in the GLEIF database (status `ISSUED`, not lapsed or retired), `EORI` in the EU EORI validation service. A number the registry does not know, or reports inactive, is rejected. |
| R4 | When `name` is supplied, it matches the legal name the registry returns after normalization (case, punctuation, legal-form suffix). When the registry returns no name, the name is not asserted and the claim is left out. |
| R5 | Each country code is an ISO 3166-1 alpha-2 code. It is consistent with the registry data where the registry provides it (LEI legal and headquarters address; the country prefix of `VAT_ID` and `EORI`). An inconsistency goes to the operator, not to automatic approval. |
| R6 | An operator of the authority reviews the result of R2 to R5 and the applicant's mandate to represent the legal person, and records approve or reject with the operator identity and a timestamp. No automatic approval in the minimal procedure. |
| R7 | One attestation row per holder DID. A new request for a DID that already has a row replaces the row only after a new approval; the previous row stays in place until then. |
| R8 | The attestation row is written only after approval (R6). A holder without a row is not issued the credential. |
| R9 | Evidence is retained for each decision: registry queried, query timestamp, registry response (status and returned name and country), operator, decision, applicant mandate document reference. Retention period: see open questions. |
| R10 | The authority re-checks R3 for each issued credential at a fixed interval and on a notice of change. When the registry no longer reports the number as active, or the entity changes number or country, the authority deletes the row and revokes the credential. |

R8 holds in the issuer service as follows (observed in the DSE end-to-end test, `holderWithoutAttestationRowIsNotIssuedTheCredential`).
On IdentityHub 0.18.1 a holder without a row ends in holder request state `ERROR` with a `NullPointerException` in
`AttestationPipelineImpl.evaluate`, and the `required` flag of the attestation definition has no effect. On
IdentityHub 1.0.0-RC9 the pipeline fails explicitly, naming the holder, when the attestation definition has
`required: true`.

## Outcomes

| Result | Attestation row | Holder request | Credential |
| --- | --- | --- | --- |
| Approved (R6) | Written or replaced | Issued | `LegalPersonCredential` issued |
| Rejected (R2 to R6) | None, or the previous row unchanged (R7) | Not issued | None |
| Registry no longer reports the number as active (R10) | Deleted | A new request is not issued | Revoked |

## Open questions

- Evidence accepted for the applicant's mandate (signed declaration, extract of the register, power of attorney).
- Retention period of the evidence (R9) and where it is stored.
- Re-check interval for R10.
- Whether a later procedure may approve automatically when R3 to R5 pass and the registry provides the legal name.
- `name` for `VAT_ID` holders in member states whose VIES response carries no name.
