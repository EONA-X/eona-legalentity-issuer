package org.eonax.edc.legalperson.store.sql;

import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eonax.edc.legalperson.store.sql.postgres.PostgresLegalPersonAttestationStatements;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LegalPersonAttestationStatementsTest {

    private final PostgresLegalPersonAttestationStatements statements = new PostgresLegalPersonAttestationStatements();

    @Test
    void insertTemplate_shouldCarryEveryColumnIncludingTheId() {
        assertThat(statements.getInsertTemplate())
                .contains("legal_person_attestation")
                .contains("id", "holder_id", "name", "registration_number_type", "registration_number_value",
                        "legal_address_country_code", "headquarters_address_country_code");
    }

    @Test
    void updateTemplate_shouldSetEveryColumnAndFilterOnId() {
        assertThat(statements.getUpdateTemplate())
                .startsWith("UPDATE legal_person_attestation SET")
                .contains("holder_id = ?", "name = ?", "registration_number_type = ?", "registration_number_value = ?",
                        "legal_address_country_code = ?", "headquarters_address_country_code = ?")
                .contains("WHERE id = ?");
    }

    @Test
    void deleteAndFindTemplates_shouldFilterOnId() {
        assertThat(statements.getDeleteByIdTemplate()).contains("legal_person_attestation").contains("WHERE id = ?");
        assertThat(statements.getFindByTemplate()).isEqualTo("SELECT * FROM legal_person_attestation WHERE id = ?");
    }

    @Test
    void createQuery_shouldTranslateFieldsToColumns() {
        var spec = QuerySpec.Builder.newInstance()
                .filter(new Criterion("holderId", "=", "did:web:a"))
                .filter(new Criterion("legalAddressCountryCode", "=", "FR"))
                .build();

        var query = statements.createQuery(spec);

        assertThat(query.getQueryAsString()).contains("holder_id = ?").contains("legal_address_country_code = ?");
        assertThat(query.getParameters()).startsWith("did:web:a", "FR");
    }
}
