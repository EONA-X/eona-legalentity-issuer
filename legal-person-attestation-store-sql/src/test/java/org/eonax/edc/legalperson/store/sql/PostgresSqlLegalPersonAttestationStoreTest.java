package org.eonax.edc.legalperson.store.sql;

import org.eclipse.edc.json.JacksonTypeManager;
import org.eclipse.edc.junit.annotations.PostgresqlIntegrationTest;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.testfixtures.PostgresqlStoreSetupExtension;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStoreTestBase;
import org.eonax.edc.legalperson.store.sql.postgres.PostgresLegalPersonAttestationStatements;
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
class PostgresSqlLegalPersonAttestationStoreTest extends LegalPersonAttestationStoreTestBase {

    private final PostgresLegalPersonAttestationStatements statements = new PostgresLegalPersonAttestationStatements();
    private SqlLegalPersonAttestationStore store;

    @Override
    protected LegalPersonAttestationStore getStore() {
        return store;
    }

    @BeforeEach
    void setUp(PostgresqlStoreSetupExtension extension, QueryExecutor queryExecutor) throws IOException {
        store = new SqlLegalPersonAttestationStore(
                extension.getDataSourceRegistry(),
                extension.getDatasourceName(),
                extension.getTransactionContext(),
                statements,
                new JacksonTypeManager().getMapper(),
                queryExecutor);
        try (var in = getClass().getClassLoader().getResourceAsStream("legal-person-attestation-schema.sql")) {
            extension.runQuery(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @AfterEach
    void tearDown(PostgresqlStoreSetupExtension extension) {
        extension.runQuery("DROP TABLE " + statements.getLegalPersonAttestationTable() + " CASCADE");
    }
}
