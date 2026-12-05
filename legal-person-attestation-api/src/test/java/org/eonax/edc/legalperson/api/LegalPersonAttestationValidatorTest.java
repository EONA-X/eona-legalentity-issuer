package org.eonax.edc.legalperson.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class LegalPersonAttestationValidatorTest {

    private final LegalPersonAttestationValidator validator = new LegalPersonAttestationValidator();

    private LegalPersonAttestationDto dto(String type, String value, String legal, String hq) {
        return new LegalPersonAttestationDto(null, "did:web:acme", "ACME", type, value, legal, hq, null);
    }

    @Test
    void shouldAcceptAValidAttestation() {
        assertThat(validator.validate(dto("VAT_ID", "FR12345678901", "FR", "DE"))).isEmpty();
    }

    @Test
    void shouldAcceptANullName() {
        var dto = new LegalPersonAttestationDto(null, "did:web:acme", null, "LEI", "529900T8BM49AURSDO55", "FR", "FR", null);

        assertThat(validator.validate(dto)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "fr", "FRA", "XX", "F", " " })
    void shouldRejectBadLegalAddressCountryCode(String code) {
        assertThat(validator.validate(dto("VAT_ID", "FR1", code, "FR"))).anyMatch(m -> m.contains("legalAddressCountryCode"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "de", "DEU", "ZZ" })
    void shouldRejectBadHeadquartersCountryCode(String code) {
        assertThat(validator.validate(dto("VAT_ID", "FR1", "FR", code))).anyMatch(m -> m.contains("headquartersAddressCountryCode"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "vat_id", "SIREN" })
    void shouldRejectBadRegistrationNumberType(String type) {
        assertThat(validator.validate(dto(type, "FR1", "FR", "FR"))).anyMatch(m -> m.contains("registrationNumberType"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " " })
    void shouldRejectBlankRegistrationNumberValue(String value) {
        assertThat(validator.validate(dto("VAT_ID", value, "FR", "FR"))).anyMatch(m -> m.contains("registrationNumberValue"));
    }

    @Test
    void shouldRejectMissingHolderId() {
        var dto = new LegalPersonAttestationDto(null, " ", "ACME", "VAT_ID", "FR1", "FR", "FR", null);

        assertThat(validator.validate(dto)).anyMatch(m -> m.contains("holderId"));
    }

    @Test
    void shouldReportEveryProblem() {
        var dto = new LegalPersonAttestationDto(null, null, null, null, null, null, null, null);

        assertThat(validator.validate(dto)).hasSize(5);
    }
}
