package org.eonax.edc.legalentity.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiVersionTest {

    @Test
    void shouldMatchTheEdcLine() {
        assertThat(ApiVersion.PATH).isEqualTo(System.getProperty("expectedApiVersion"));
    }
}
