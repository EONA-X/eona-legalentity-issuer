package org.eonax.edc.legalperson.store.sql;

import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provider;
import org.eclipse.edc.runtime.metamodel.annotation.Setting;
import org.eclipse.edc.spi.EdcException;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.types.TypeManager;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.bootstrapper.SqlSchemaBootstrapper;
import org.eclipse.edc.transaction.datasource.spi.DataSourceRegistry;
import org.eclipse.edc.transaction.spi.TransactionContext;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.eonax.edc.legalperson.store.sql.postgres.PostgresLegalPersonAttestationStatements;
import org.eonax.edc.legalperson.store.sql.schema.LegalPersonAttestationStatements;

@Extension(value = "SQL Legal Person Attestation Store")
public class SqlLegalPersonAttestationStoreExtension implements ServiceExtension {

    static final String SCHEMA_RESOURCE = "legal-person-attestation-schema.sql";

    @Setting(description = "The datasource to be used", defaultValue = DataSourceRegistry.DEFAULT_DATASOURCE, key = "edc.sql.store.legalperson.datasource")
    private String dataSourceName;

    @Inject
    private DataSourceRegistry dataSourceRegistry;

    @Inject
    private TransactionContext transactionContext;

    @Inject(required = false)
    private LegalPersonAttestationStatements statements;

    @Inject
    private TypeManager typeManager;

    @Inject
    private QueryExecutor queryExecutor;

    @Inject
    private SqlSchemaBootstrapper sqlSchemaBootstrapper;

    @Override
    public void start() {
        // Datasources are registered in initialize() by the connection pool extension, so all are known here.
        if (dataSourceRegistry.resolve(dataSourceName) == null) {
            throw new EdcException(("Datasource '%s' is not registered: it is the value of edc.sql.store.legalperson.datasource "
                    + "(default: '%s'). Configure edc.datasource.%s.url (and .user, .password), "
                    + "or set edc.sql.store.legalperson.datasource to a configured datasource.")
                    .formatted(dataSourceName, DataSourceRegistry.DEFAULT_DATASOURCE, dataSourceName));
        }
    }

    @Provider
    public LegalPersonAttestationStore sqlLegalPersonAttestationStore() {
        sqlSchemaBootstrapper.addStatementFromResource(dataSourceName, SCHEMA_RESOURCE);
        return new SqlLegalPersonAttestationStore(dataSourceRegistry, dataSourceName, transactionContext,
                statements == null ? new PostgresLegalPersonAttestationStatements() : statements,
                typeManager, queryExecutor);
    }
}
