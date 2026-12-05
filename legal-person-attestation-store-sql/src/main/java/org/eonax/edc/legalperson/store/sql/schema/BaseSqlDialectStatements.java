package org.eonax.edc.legalperson.store.sql.schema;

import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.sql.translation.SqlOperatorTranslator;
import org.eclipse.edc.sql.translation.SqlQueryStatement;
import org.eonax.edc.legalperson.store.sql.postgres.LegalPersonAttestationMapping;

import static java.lang.String.format;

public class BaseSqlDialectStatements implements LegalPersonAttestationStatements {

    protected final SqlOperatorTranslator operatorTranslator;

    public BaseSqlDialectStatements(SqlOperatorTranslator operatorTranslator) {
        this.operatorTranslator = operatorTranslator;
    }

    @Override
    public String getDeleteByIdTemplate() {
        return executeStatement().delete(getLegalPersonAttestationTable(), getIdColumn());
    }

    @Override
    public String getFindByTemplate() {
        return format("SELECT * FROM %s WHERE %s = ?", getLegalPersonAttestationTable(), getIdColumn());
    }

    @Override
    public String getInsertTemplate() {
        return executeStatement()
                .column(getIdColumn())
                .column(getHolderIdColumn())
                .column(getNameColumn())
                .column(getRegistrationNumberTypeColumn())
                .column(getRegistrationNumberValueColumn())
                .column(getLegalAddressCountryCodeColumn())
                .column(getHeadquartersAddressCountryCodeColumn())
                .insertInto(getLegalPersonAttestationTable());
    }

    @Override
    public String getCountTemplate() {
        return format("SELECT COUNT (%s) FROM %s WHERE %s = ?", getIdColumn(), getLegalPersonAttestationTable(), getIdColumn());
    }

    @Override
    public String getUpdateTemplate() {
        return executeStatement()
                .column(getIdColumn())
                .column(getHolderIdColumn())
                .column(getNameColumn())
                .column(getRegistrationNumberTypeColumn())
                .column(getRegistrationNumberValueColumn())
                .column(getLegalAddressCountryCodeColumn())
                .column(getHeadquartersAddressCountryCodeColumn())
                .update(getLegalPersonAttestationTable(), getIdColumn());
    }

    @Override
    public SqlQueryStatement createQuery(QuerySpec querySpec) {
        var select = format("SELECT * FROM %s", getLegalPersonAttestationTable());
        return new SqlQueryStatement(select, querySpec, new LegalPersonAttestationMapping(this), operatorTranslator);
    }
}
