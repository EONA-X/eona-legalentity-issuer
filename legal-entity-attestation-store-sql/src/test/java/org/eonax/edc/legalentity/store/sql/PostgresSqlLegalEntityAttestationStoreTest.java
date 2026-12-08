package org.eonax.edc.legalentity.store.sql;

import org.eclipse.edc.json.JacksonTypeManager;
import org.eclipse.edc.junit.annotations.PostgresqlIntegrationTest;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.testfixtures.PostgresqlStoreSetupExtension;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStoreTestBase;
import org.eonax.edc.legalentity.store.sql.postgres.PostgresLegalEntityAttestationStatements;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Runs the store contract on Postgres. Needs Docker: excluded from the default build,
 * run with {@code ./gradlew test -DincludeTags=PostgresqlIntegrationTest}.
 */
@PostgresqlIntegrationTest
@ExtendWith(PostgresqlStoreSetupExtension.class)
class PostgresSqlLegalEntityAttestationStoreTest extends LegalEntityAttestationStoreTestBase {

    private final PostgresLegalEntityAttestationStatements statements = new PostgresLegalEntityAttestationStatements();
    private SqlLegalEntityAttestationStore store;

    @Override
    protected LegalEntityAttestationStore getStore() {
        return store;
    }

    @BeforeEach
    void setUp(PostgresqlStoreSetupExtension extension, QueryExecutor queryExecutor) throws IOException {
        store = new SqlLegalEntityAttestationStore(
                extension.getDataSourceRegistry(),
                extension.getDatasourceName(),
                extension.getTransactionContext(),
                statements,
                new JacksonTypeManager(),
                queryExecutor);
        try (var in = getClass().getClassLoader().getResourceAsStream("legal-entity-attestation-schema.sql")) {
            extension.runQuery(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @AfterEach
    void tearDown(PostgresqlStoreSetupExtension extension) {
        extension.runQuery("DROP TABLE " + statements.getLegalEntityAttestationTable() + " CASCADE");
    }
}
