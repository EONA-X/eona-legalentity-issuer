package org.eonax.edc.legalperson.store.sql.schema;

import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.sql.statement.SqlStatements;
import org.eclipse.edc.sql.translation.SqlQueryStatement;

/**
 * SQL statements of the legal person attestation store.
 */
public interface LegalPersonAttestationStatements extends SqlStatements {

    default String getLegalPersonAttestationTable() {
        return "legal_person_attestation";
    }

    default String getIdColumn() {
        return "id";
    }

    default String getHolderIdColumn() {
        return "holder_id";
    }

    default String getNameColumn() {
        return "name";
    }

    default String getRegistrationNumberTypeColumn() {
        return "registration_number_type";
    }

    default String getRegistrationNumberValueColumn() {
        return "registration_number_value";
    }

    default String getLegalAddressCountryCodeColumn() {
        return "legal_address_country_code";
    }

    default String getHeadquartersAddressCountryCodeColumn() {
        return "headquarters_address_country_code";
    }

    String getDeleteByIdTemplate();

    String getFindByTemplate();

    /**
     * Parameters, in order: id, holder_id, name, registration_number_type, registration_number_value,
     * legal_address_country_code, headquarters_address_country_code.
     */
    String getInsertTemplate();

    String getCountTemplate();

    /**
     * Parameters, in order: the seven columns as in the insert, then the id of the row to update.
     */
    String getUpdateTemplate();

    SqlQueryStatement createQuery(QuerySpec querySpec);
}
