package org.eonax.edc.legalperson.spi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationNumberTypeTest {

    @ParameterizedTest
    @ValueSource(strings = { "VAT_ID", "LEI", "EORI" })
    void parse_shouldAcceptKnownTypes(String value) {
        assertThat(RegistrationNumberType.parse(value)).isEqualTo(RegistrationNumberType.valueOf(value));
    }

    @ParameterizedTest
    @ValueSource(strings = { "vat_id", "SIREN", "", " " })
    void parse_shouldRejectUnknownTypes(String value) {
        assertThatThrownBy(() -> RegistrationNumberType.parse(value)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parse_shouldRejectNull() {
        assertThatThrownBy(() -> RegistrationNumberType.parse(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
