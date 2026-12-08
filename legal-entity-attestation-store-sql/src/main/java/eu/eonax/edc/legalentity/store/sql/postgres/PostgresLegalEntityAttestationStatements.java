package eu.eonax.edc.legalentity.store.sql.postgres;

import org.eclipse.edc.sql.translation.PostgresqlOperatorTranslator;
import eu.eonax.edc.legalentity.store.sql.schema.BaseSqlDialectStatements;

public class PostgresLegalEntityAttestationStatements extends BaseSqlDialectStatements {

    public PostgresLegalEntityAttestationStatements() {
        super(new PostgresqlOperatorTranslator());
    }
}
