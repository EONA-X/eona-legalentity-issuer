# eona-legalperson-issuer

Issuer-service attestation for a Gaia-X-shaped `LegalPersonCredential`, for Eclipse EDC IdentityHub (0.18.1).

The IdentityHub issuer service has a generic *database attestation source*: an attestation definition names a datasource and a table, and a credential definition maps columns to `credentialSubject` claims. It provides neither the rows nor an API to write them. This project provides both for the legal identity of a participant.

Design: two ADRs, "Shared issuer-service module for the Gaia-X-shaped legal identity credential" and "LegalPersonCredential issued by the EONA-X authority, with Gaia-X claim names". The credential is Gaia-X-shaped, not Gaia-X compliant: it is issued by the authority, not signed by the participant.

## Modules

| Module | Content |
|---|---|
| `legal-person-attestation-spi` | `LegalPersonAttestation`, `LegalPersonAttestationStore`, `RegistrationNumberType`; test fixtures with the store contract |
| `legal-person-attestation-api` | Admin API on the `ISSUERADMIN` context, validation, in-memory default store, credential definition template (`credential-definitions/legal-person.json`) |
| `legal-person-attestation-store-sql` | Postgres store, `legal-person-attestation-schema.sql` (bootstrapper), Flyway file `db/migration/legal-person/V1__legal_person_attestation.sql` |

Group id `org.eona-x.edc`, packages `org.eonax.edc.legalperson`. Only `org.eclipse.edc` SPI is used.

## Claims

| Column | Claim | Required |
|---|---|---|
| `name` | `credentialSubject.name` | no |
| `registration_number_type` (`VAT_ID`, `LEI`, `EORI`) | `credentialSubject.registrationNumber.type` | yes |
| `registration_number_value` | `credentialSubject.registrationNumber.value` | yes |
| `legal_address_country_code` (ISO 3166-1 alpha-2) | `credentialSubject.legalAddress.countryCode` | yes |
| `headquarters_address_country_code` (ISO 3166-1 alpha-2) | `credentialSubject.headquartersAddress.countryCode` | yes |

`credentialSubject.id` is set by the issuer service to the holder DID and is not mapped. The values are declarative: nothing checks them against a registry.

There is one row per holder (`UNIQUE(holder_id)`): the database attestation source reads a single row per holder. `holder_id` is the participant DID.

## Admin API

`{/v1beta}/participants/{participantContextId}/attestation-legal-person`

| HTTP | Path | Success | Errors |
|---|---|---|---|
| `POST` | `/` | `201`, body is the stored id (the client id is kept, a UUID is generated when absent) | `400` invalid, `409` id or holder exists |
| `PUT` | `/` | `204` | `400`, `404` |
| `DELETE` | `/{id}` | `204` | `404` |
| `POST` | `/request` | `200`, `QuerySpec` body optional | |

Body fields: `id`, `holderId`, `name`, `registrationNumberType`, `registrationNumberValue`, `legalAddressCountryCode`, `headquartersAddressCountryCode`. Country codes are upper case; `fr` is rejected.

## Use

Add the modules to the issuer-service launcher. With the SQL store, the datasource is `edc.sql.store.legalperson.datasource` (default datasource if unset). The module does not run Flyway: a deployment that manages its schema with Flyway copies `V1__legal_person_attestation.sql` into its migration location; otherwise the bootstrapper creates the table.

Provision the definitions from `credential-definitions/legal-person.json`: `attestationDefinition` on `/attestations`, each `credentialDefinitions` entry on `/credentialdefinitions`. The `dataSourceName` of the attestation definition must name the datasource that holds the table (`legalperson` in the template).

## Known limits with IdentityHub 0.18.1

- `VC2_0_JOSE`: the 0.18.1 credential definition API has no `additionalContext` field, and the signed token carries only the credentials v2 context. `additionalContext` is signed from IdentityHub 1.0.0-RC6.
- `credentialSchema` is emitted by neither generator (0.18.1 and 1.0.0-RC9), so `jsonSchemaUrl` in the template is a placeholder that the issuer service requires but does not publish in the credential.
- An empty `name` is mapped with `required: false`. The behaviour of the attestation source on a null column is checked in an integration test against a running issuer service, not here.

## Build

```
./gradlew build                                   # unit tests, Java 17 target
./gradlew test -DincludeTags=PostgresqlIntegrationTest   # Postgres store tests, need Docker (Testcontainers)
```

## Licence

Apache-2.0, see `LICENSE` and `NOTICE.md`.
