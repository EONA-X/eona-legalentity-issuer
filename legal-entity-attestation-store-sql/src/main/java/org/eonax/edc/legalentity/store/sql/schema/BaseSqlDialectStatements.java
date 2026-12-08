package org.eonax.edc.legalentity.store.sql.schema;

import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.sql.translation.SqlOperatorTranslator;
import org.eclipse.edc.sql.translation.SqlQueryStatement;
import org.eonax.edc.legalentity.store.sql.postgres.LegalEntityAttestationMapping;

import static java.lang.String.format;

public class BaseSqlDialectStatements implements LegalEntityAttestationStatements {

    protected final SqlOperatorTranslator operatorTranslator;

    public BaseSqlDialectStatements(SqlOperatorTranslator operatorTranslator) {
        this.operatorTranslator = operatorTranslator;
    }

    @Override
    public String getDeleteByIdTemplate() {
        return executeStatement().delete(getLegalEntityAttestationTable(), getIdColumn());
    }

    @Override
    public String getFindByTemplate() {
        return format("SELECT * FROM %s WHERE %s = ?", getLegalEntityAttestationTable(), getIdColumn());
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
                .insertInto(getLegalEntityAttestationTable());
    }

    @Override
    public String getCountTemplate() {
        return format("SELECT COUNT (%s) FROM %s WHERE %s = ?", getIdColumn(), getLegalEntityAttestationTable(), getIdColumn());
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
                .update(getLegalEntityAttestationTable(), getIdColumn());
    }

    @Override
    public SqlQueryStatement createQuery(QuerySpec querySpec) {
        var select = format("SELECT * FROM %s", getLegalEntityAttestationTable());
        return new SqlQueryStatement(select, querySpec, new LegalEntityAttestationMapping(this), operatorTranslator);
    }
}
