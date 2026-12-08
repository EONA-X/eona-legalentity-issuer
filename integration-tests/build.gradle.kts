// Runs the module against the real IdentityHub issuer-service classes (attestation source, claims mapper) and Postgres.
// Needs Docker (Testcontainers): run with ./gradlew :integration-tests:test -DincludeTags=PostgresqlIntegrationTest
dependencies {
    testImplementation(project(":legal-entity-attestation-spi"))
    testImplementation(project(":legal-entity-attestation-api"))
    testImplementation(project(":legal-entity-attestation-store-sql"))
    testImplementation(libs.edc.issuerservice.db.attestations)
    testImplementation(libs.edc.issuerservice.issuance)
    testImplementation(libs.edc.issuerservice.issuance.spi)
    testImplementation(libs.edc.spi.core)
    testImplementation(libs.edc.core.junit)
    testImplementation(libs.edc.lib.sql)
    testImplementation(libs.edc.core.sql)
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.jackson.databind)
    testImplementation(libs.assertj)
    testImplementation(libs.mockito.junit.jupiter)
    testImplementation(libs.postgres)
    testImplementation(testFixtures(libs.edc.core.sql))
    testImplementation(testFixtures(libs.edc.sql.lease))
    testImplementation(testFixtures(libs.edc.sql.test.fixtures))
    testRuntimeOnly(libs.junit.jupiter.engine)
}
