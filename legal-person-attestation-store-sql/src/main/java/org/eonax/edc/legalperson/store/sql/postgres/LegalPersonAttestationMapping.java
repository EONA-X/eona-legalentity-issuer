package org.eonax.edc.legalperson.store.sql.postgres;

import org.eclipse.edc.sql.translation.TranslationMapping;
import org.eonax.edc.legalperson.store.sql.schema.LegalPersonAttestationStatements;

/**
 * Maps the fields of {@code LegalPersonAttestation} to columns, for query translation.
 */
public class LegalPersonAttestationMapping extends TranslationMapping {

    public LegalPersonAttestationMapping(LegalPersonAttestationStatements statements) {
        add("id", statements.getIdColumn());
        add("holderId", statements.getHolderIdColumn());
        add("name", statements.getNameColumn());
        add("registrationNumberType", statements.getRegistrationNumberTypeColumn());
        add("registrationNumberValue", statements.getRegistrationNumberValueColumn());
        add("legalAddressCountryCode", statements.getLegalAddressCountryCodeColumn());
        add("headquartersAddressCountryCode", statements.getHeadquartersAddressCountryCodeColumn());
    }
}
