package org.eonax.edc.legalperson.store.sql.postgres;

import org.eclipse.edc.sql.translation.PostgresqlOperatorTranslator;
import org.eonax.edc.legalperson.store.sql.schema.BaseSqlDialectStatements;

public class PostgresLegalPersonAttestationStatements extends BaseSqlDialectStatements {

    public PostgresLegalPersonAttestationStatements() {
        super(new PostgresqlOperatorTranslator());
    }
}
