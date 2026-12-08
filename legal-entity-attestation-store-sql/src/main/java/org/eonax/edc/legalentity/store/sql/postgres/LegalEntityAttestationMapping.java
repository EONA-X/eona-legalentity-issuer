package org.eonax.edc.legalentity.store.sql.postgres;

import org.eclipse.edc.sql.translation.TranslationMapping;
import org.eonax.edc.legalentity.store.sql.schema.LegalEntityAttestationStatements;

/**
 * Maps the fields of {@code LegalEntityAttestation} to columns, for query translation.
 */
public class LegalEntityAttestationMapping extends TranslationMapping {

    public LegalEntityAttestationMapping(LegalEntityAttestationStatements statements) {
        add("id", statements.getIdColumn());
        add("holderId", statements.getHolderIdColumn());
        add("name", statements.getNameColumn());
        add("registrationNumberType", statements.getRegistrationNumberTypeColumn());
        add("registrationNumberValue", statements.getRegistrationNumberValueColumn());
        add("legalAddressCountryCode", statements.getLegalAddressCountryCodeColumn());
        add("headquartersAddressCountryCode", statements.getHeadquartersAddressCountryCodeColumn());
    }
}
