# eona-legalperson-issuer

Issuer-service attestation for a Gaia-X-shaped `LegalPersonCredential`, for Eclipse EDC IdentityHub. One source tree builds against two EDC lines: EDC 0.18.1 and EDC 1.0.0-RC9.

The IdentityHub issuer service has a generic *database attestation source*: an attestation definition names a datasource and a table, and a credential definition maps columns to `credentialSubject` claims. It provides neither the rows nor an API to write them. This project provides both for the legal identity of a participant.

Design: two ADRs, "Shared issuer-service module for the Gaia-X-shaped legal identity credential" and "LegalPersonCredential issued by the EONA-X authority, with Gaia-X claim names". The credential is Gaia-X-shaped, not Gaia-X compliant: it is issued by the authority, not signed by the participant.

## Modules

| Module | Content |
|---|---|
| `legal-person-attestation-spi` | `LegalPersonAttestation`, `LegalPersonAttestationStore`, `RegistrationNumberType`; test fixtures with the store contract |
| `legal-person-attestation-api` | Admin API on the `ISSUERADMIN` context, validation, in-memory default store, credential definition template (`credential-definitions/legal-person.json`) |
| `legal-person-attestation-store-sql` | Postgres store, `legal-person-attestation-schema.sql` (bootstrapper), Flyway DDL copy `legal-person/legal-person-attestation.sql` |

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

There is one row per holder (`UNIQUE(holder_id)`): the database attestation source reads a single row per holder. `holder_id` must equal the `holderId` of the issuer `Holder` (`POST .../holders`), which is not necessarily its DID. `credentialSubject.id` is the DID of that holder.

## Admin API

`{prefix}/participants/{participantContextId}/attestation-legal-person`, prefix `/v1beta` on the 0.18 line, `/v1` on the 1.0 line

| HTTP | Path | Success | Errors |
|---|---|---|---|
| `POST` | `/` | `201`, body is the stored id (the client id is kept, a UUID is generated when absent) | `400` invalid, unknown holder or `did` mismatch, `409` id or holder exists |
| `PUT` | `/` | `204` | `400` (same cases as `POST`), `404` |
| `DELETE` | `/{id}` | `204` | `404` |
| `POST` | `/request` | `200`, `QuerySpec` body optional | |

Required scopes: `POST` and `PUT /` and `DELETE /{id}` need `issuer-admin-api:attestation-legal-person:write`, `POST /request` needs `issuer-admin-api:attestation-legal-person:read`. A host that enables the identity hub API authorization must grant them to the admin token or role, otherwise the call is answered `403`. An endpoint without a declared scope is answered `403` on EDC 1.0.

Body fields: `id`, `holderId`, `name`, `registrationNumberType`, `registrationNumberValue`, `legalAddressCountryCode`, `headquartersAddressCountryCode`, `did` (optional). Country codes are upper case; `fr` is rejected.

Holder check on `POST` and `PUT`, after field validation: the holder with `holderId` must exist in the path `participantContextId` (`HolderService`), otherwise `400` `{"errors":["holder '<holderId>' not found in participant context '<participantContextId>'"]}`. If `did` is non-blank and differs from the DID of the holder, `400` `{"errors":["did '<did>' does not match the DID '<holder did>' of holder '<holderId>'"]}`. `did` is only checked, not stored. A failing holder query is answered with the mapped EDC error (`500`). Nothing is stored in these cases.

## Use

Version: `0.1.0-edc<line>-SNAPSHOT`, line `0.18` or `1.0`. EDC is `compileOnly` in the modules: the host runtime provides it, the POMs pull no EDC artifact.

| | EDC 0.18.1 (dataspace-ecosystem issuer service) | EDC 1.0.0-RC9 (MDS issuer) |
|---|---|---|
| Coordinates | `org.eona-x.edc:legal-person-attestation-{api,store-sql}:0.1.0-edc0.18-SNAPSHOT` | `org.eona-x.edc:legal-person-attestation-{api,store-sql}:0.1.0-edc1.0-SNAPSHOT` |
| Admin path | `/v1beta/participants/{participantContextId}/attestation-legal-person` | `/v1/participants/{participantContextId}/attestation-legal-person` |
| Credential definition template | two definitions (`VC1_0_JWT`, `VC2_0_JOSE`) | one definition, no `format`: it takes the format of the issuer DCP profile |

For each host, in the issuer-service launcher:

```kotlin
runtimeOnly("org.eona-x.edc:legal-person-attestation-api:<version>")        // admin API + in-memory store
runtimeOnly("org.eona-x.edc:legal-person-attestation-store-sql:<version>")  // optional, replaces the in-memory store
```

The artifacts come from the GitLab package registry of this project, or `mavenLocal()` after `./gradlew publishToMavenLocal` (`-PedcLine=1.0` for the 1.0 line).

SQL store settings:

- `edc.sql.store.legalperson.datasource`: datasource name (`default` if unset). The same name must appear in three places:
  1. `edc.datasource.<name>.url|user|password`: the datasource itself (for `default`: `edc.datasource.default.*`);
  2. `edc.sql.store.legalperson.datasource=<name>`;
  3. `dataSourceName` of the attestation definition (`legalperson` in the template).

  The store fails at boot (`start()`) with a message naming `edc.sql.store.legalperson.datasource` when `<name>` is not a registered datasource. A mismatch of 3 with 1 is not detected at boot, only when a credential is issued.
- Schema: the module does not run Flyway. A deployment that manages its schema with Flyway copies `legal-person/legal-person-attestation.sql` (at the root of the `legal-person-attestation-store-sql` jar) into its own migration location, under its own version number. The file is not under `db/migration` on purpose: Flyway scans a location recursively, so a host with `classpath:db/migration` would otherwise apply it by itself, as version 1. Do not add its directory to a Flyway location. Otherwise the SQL bootstrapper creates the table from `legal-person-attestation-schema.sql` (same DDL; a test compares the two).

Embedded tests: the jars register `ServiceExtension`s (admin API, store). Keep them off the classpath of the other runtimes of the test (for example the wallet): add them to the issuer runtime only.

Provision the definitions from `credential-definitions/legal-person.json` (the template of the line in use, in the `api` jar): `attestationDefinition` on `/attestations`, each `credentialDefinitions` entry on `/credentialdefinitions`, under the admin prefix of the line.

## Observed credentials

- EDC 1.0.0-RC9 (MDS issuer, end-to-end): format `VC2_0_JOSE`, `@context` contains only the credentials v2 context, `credentialSchema` is empty.
- EDC 0.18.1 (dataspace-ecosystem issuer, end-to-end): `VC1_0_JWT` exercised.

## Known limits with IdentityHub 0.18.1

- `VC2_0_JOSE`: the 0.18.1 credential definition API has no `additionalContext` field, and the signed token carries only the credentials v2 context. `additionalContext` is signed from IdentityHub 1.0.0-RC6.
- On the 1.0 line the credential definition DTO has `additionalContext`; the template does not set it.
- `credentialSchema` is emitted by neither generator (0.18.1 and 1.0.0-RC9), so `jsonSchemaUrl` in the template is a placeholder that the issuer service requires but does not publish in the credential.
- An empty `name` is mapped with `required: false`: the attestation source returns the null column, the claims mapper writes nothing, and the credential has no `name` claim (checked in `integration-tests` on both lines, against Postgres).
- A holder without attestation row. The template sets `required: true` on the attestation definition. IdentityHub 1.0 then refuses the issuance with a failure naming the holder. IdentityHub 0.18.1 ignores the flag: the source returns a null result and the pipeline calls `putAll` on it, so the issuance process fails with a `NullPointerException` (read in the 0.18.1 source, not run end to end). On both lines, create the row before the holder asks for the credential.

## Build

The EDC line is the Gradle property `edcLine` (`0.18` by default, or `1.0`). `settings.gradle.kts` selects the version catalog: `gradle/libs.versions.toml` (0.18.1) or `gradle/libs-edc10.versions.toml` (1.0.0-RC9), with the same aliases. The base version is `baseVersion` in `gradle.properties`.

```
./gradlew build                                           # EDC 0.18.1
./gradlew -PedcLine=1.0 build                             # EDC 1.0.0-RC9
./gradlew [-PedcLine=1.0] test -DincludeTags=PostgresqlIntegrationTest   # Postgres store tests, need Docker (Testcontainers)
```

Code common to both lines is in `src/main`. What differs sits in `src/edc018/{java,resources}` and `src/edc10/{java,resources}` of `legal-person-attestation-api`: `ApiVersion` (path prefix) and the credential definition template. Other differences, handled in common code: the in-memory store filters with `CriterionOperatorRegistry` (`ReflectionBasedQueryResolver` is gone in 1.0), and the SQL store receives a `TypeManager` (the `AbstractSqlStore` constructor takes a Jackson 2 mapper in 0.18 and a Jackson 3 mapper in 1.0).

## Licence

Apache-2.0, see `LICENSE` and `NOTICE.md`.
