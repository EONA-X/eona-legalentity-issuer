# Minimal Verification Procedure

Recommended before an issuer delivers a `LegalEntityCredential` with this module. The module stores and serves
the attestation rows; it does not verify anything. The verification is the issuer's, and this procedure is the
minimum the module's data model assumes.

The issuer system issues the credential only if an attestation row exists for the holder DID (one row per holder).
The row is written only after the procedure approves the request.

## Scope and limits

The procedure covers the claims of the credential: `name` (optional), `registrationNumber.type` (`VAT_ID`, `LEI`
or `EORI`) and `registrationNumber.value`, `legalAddress.countryCode`, `headquartersAddress.countryCode`.

The credential uses Gaia-X claim names but is not Gaia-X compliant. The procedure checks the registration number
and the country against public registries and records the applicant's mandate. It does not assert financial
standing, beneficial ownership or sanctions status.

## Process

![Minimal Verification Procedure](verification-procedure.svg)

Lanes: applicant, issuer (the reviewer), registry services, issuer system. The request is rejected if the registry
check fails (no active, consistent registration) or if the reviewer does not approve. No row is written in either
case.

## Requirements

The key words MUST and SHOULD are used as in RFC 2119.

| Id | Requirement |
| --- | --- |
| R1 | The request MUST carry the holder DID, `registrationNumber.type` and `.value`, both country codes, and MAY carry `name`. A request missing a mandatory value MUST NOT be processed. |
| R2 | The holder DID MUST resolve, and the request MUST reach the issuer authenticated by that DID. |
| R3 | The registration number MUST be active in the authoritative registry for its type, for example VIES for `VAT_ID`, GLEIF for `LEI` (status `ISSUED`, not lapsed), the EU EORI validation service for `EORI`. |
| R4 | A supplied `name` MUST match the legal name the registry returns after normalization (case, punctuation, legal-form suffix). When the registry returns no name, the claim MUST be left out. |
| R5 | Country codes MUST be ISO 3166-1 alpha-2 (the module's API validates this) and SHOULD be consistent with the registry data where it exists. An inconsistency SHOULD go to the reviewer, not to automatic approval. |
| R6 | A reviewer of the issuer SHOULD review the result of R2 to R5 and the applicant's mandate to represent the legal entity, and record approve or reject with identity and timestamp. Automatic approval is not part of the minimal procedure. |
| R7 | There MUST be one attestation row per holder DID. A new request SHOULD replace the row only after a new approval. |
| R8 | The row MUST be written only after approval. A holder without a row MUST NOT be issued the credential. |
| R9 | Evidence SHOULD be retained per decision: registry, query time, returned status, name and country, reviewer, decision, mandate document reference. |
| R10 | The issuer SHOULD re-check R3 for each issued credential periodically and on a notice of change. If the number is no longer active or changes, it SHOULD delete the row and revoke the credential. |

## Behavior of the module without a row

R8 relies on the issuer service. On IdentityHub 0.18.1 a holder without a row ends in holder request state `ERROR`
(a `NullPointerException` in `AttestationPipelineImpl.evaluate`), and the `required` flag of the attestation
definition has no effect. On 1.0.0-RC9 the pipeline fails explicitly, naming the holder, when the attestation
definition has `required: true`. The credential definition templates of the module set `required: true`.

## Instances

An issuer that adopts this procedure registers its own version with its roles, evidence rules and intervals. The
EONA-X authority's version is registered in `eona-x/eona-architecture-decision-records`,
`docs/procedures/legal-entity-credential-verification.md`.
