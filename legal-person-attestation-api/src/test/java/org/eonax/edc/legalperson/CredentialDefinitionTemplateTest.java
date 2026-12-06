package org.eonax.edc.legalperson;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.issuerservice.api.admin.credentialdefinition.v1.unstable.model.CredentialDefinitionDto;
import org.eclipse.edc.issuerservice.api.admin.credentials.v1.unstable.model.AttestationDefinitionRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

class CredentialDefinitionTemplateTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static JsonNode template;

    @BeforeAll
    static void load() throws IOException {
        try (var in = CredentialDefinitionTemplateTest.class.getResourceAsStream("/credential-definitions/legal-person.json")) {
            assertThat(in).as("template resource").isNotNull();
            template = MAPPER.readTree(in);
        }
    }

    private static List<JsonNode> definitions() {
        return StreamSupport.stream(template.get("credentialDefinitions").spliterator(), false).collect(Collectors.toList());
    }

    @Test
    void attestationDefinition_shouldDeserializeAsTheIssuerServiceRequest() throws IOException {
        var request = MAPPER.treeToValue(template.get("attestationDefinition"), AttestationDefinitionRequest.class);

        assertThat(request.id()).isEqualTo("legal-person-attestation-def-1");
        assertThat(request.attestationType()).isEqualTo("database");
        assertThat(request.configuration())
                .containsEntry("tableName", "legal_person_attestation")
                .containsEntry("dataSourceName", "legalperson")
                .containsEntry("idColumn", "holder_id");
    }

    @Test
    void attestationDefinition_shouldBeRequired_soAHolderWithoutRowIsRefused() {
        var configuration = template.get("attestationDefinition").get("configuration");

        assertThat(configuration.get("required")).as("configuration.required").isNotNull();
        assertThat(configuration.get("required").asBoolean()).isTrue();
    }

    @Test
    void shouldHoldTheDefinitionsOfTheEdcLine_overTheSameAttestation() {
        var expectedFormats = System.getProperty("expectedCredentialFormats", "").isEmpty()
                ? List.<String>of() : List.of(System.getProperty("expectedCredentialFormats").split(","));
        var defs = definitions();

        if (expectedFormats.isEmpty()) {
            // 1.0: the format comes from the issuer DCP profile, one definition
            assertThat(defs).hasSize(1);
            assertThat(defs).allSatisfy(d -> assertThat(d.has("format")).isFalse());
        } else {
            assertThat(defs).extracting(d -> d.get("format").asText()).containsExactlyInAnyOrderElementsOf(expectedFormats);
        }
        assertThat(defs).allSatisfy(d -> {
            assertThat(d.get("credentialType").asText()).isEqualTo("LegalPersonCredential");
            assertThat(d.get("attestations")).extracting(JsonNode::asText).containsExactly("legal-person-attestation-def-1");
        });
    }

    @Test
    void credentialDefinitions_shouldDeserializeAsTheIssuerServiceDto() throws IOException {
        for (var def : definitions()) {
            var dto = MAPPER.treeToValue(def, CredentialDefinitionDto.class);
            assertThat(dto.getCredentialType()).isEqualTo("LegalPersonCredential");
            assertThat(dto.getMappings()).hasSize(5);
        }
    }

    @Test
    void mappings_shouldBeExactlyTheAdrClaims_andNeverMapTheSubjectId() {
        for (var def : definitions()) {
            var mappings = new ArrayList<Map<String, Object>>();
            def.get("mappings").forEach(m -> mappings.add(MAPPER.convertValue(m, new com.fasterxml.jackson.core.type.TypeReference<>() {
            })));

            assertThat(mappings).extracting(m -> m.get("output")).containsExactlyInAnyOrder(
                    "credentialSubject.name",
                    "credentialSubject.registrationNumber.type",
                    "credentialSubject.registrationNumber.value",
                    "credentialSubject.legalAddress.countryCode",
                    "credentialSubject.headquartersAddress.countryCode");
            assertThat(mappings).extracting(m -> m.get("output")).doesNotContain("credentialSubject.id");
            assertThat(mappings).filteredOn(m -> "credentialSubject.name".equals(m.get("output")))
                    .singleElement().satisfies(m -> assertThat(m.get("required")).isEqualTo(false));
            assertThat(mappings).filteredOn(m -> !"credentialSubject.name".equals(m.get("output")))
                    .allSatisfy(m -> assertThat(m.get("required")).isEqualTo(true));
        }
    }

    @Test
    void mappingInputs_shouldBeTheTableColumns() {
        var inputs = definitions().get(0).get("mappings");
        var names = StreamSupport.stream(inputs.spliterator(), false).map(m -> m.get("input").asText()).collect(Collectors.toList());

        assertThat(names).containsExactlyInAnyOrder("name", "registration_number_type", "registration_number_value",
                "legal_address_country_code", "headquarters_address_country_code");
    }
}
