package org.eonax.edc.legalperson.it;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.issuerservice.issuance.database.DatabaseAttestationSourceFactory;
import org.eclipse.edc.issuerservice.issuance.mapping.IssuanceClaimsMapperImpl;
import org.eclipse.edc.issuerservice.spi.issuance.attestation.AttestationContext;
import org.eclipse.edc.issuerservice.spi.issuance.attestation.AttestationSource;
import org.eclipse.edc.issuerservice.spi.issuance.model.AttestationDefinition;
import org.eclipse.edc.issuerservice.spi.issuance.model.MappingDefinition;
import org.eclipse.edc.json.JacksonTypeManager;
import org.eclipse.edc.junit.annotations.PostgresqlIntegrationTest;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.testfixtures.PostgresqlStoreSetupExtension;
import org.eonax.edc.legalperson.spi.LegalPersonAttestation;
import org.eonax.edc.legalperson.spi.RegistrationNumberType;
import org.eonax.edc.legalperson.store.sql.SqlLegalPersonAttestationStore;
import org.eonax.edc.legalperson.store.sql.postgres.PostgresLegalPersonAttestationStatements;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Feeds rows written by this module's SQL store through the IdentityHub database attestation source and claims mapper,
 * with the definitions of the shipped template. Run with
 * {@code ./gradlew :integration-tests:test -DincludeTags=PostgresqlIntegrationTest}.
 */
@PostgresqlIntegrationTest
@ExtendWith(PostgresqlStoreSetupExtension.class)
class AttestationSourceChainIntegrationTest {

    private static final String HOLDER = "did:web:acme.example";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final PostgresLegalPersonAttestationStatements STATEMENTS = new PostgresLegalPersonAttestationStatements();

    private SqlLegalPersonAttestationStore store;
    private AttestationSource source;
    private List<MappingDefinition> mappings;

    @BeforeEach
    void setUp(PostgresqlStoreSetupExtension extension, QueryExecutor queryExecutor) throws IOException {
        try (var in = getClass().getClassLoader().getResourceAsStream("legal-person-attestation-schema.sql")) {
            extension.runQuery(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        store = new SqlLegalPersonAttestationStore(extension.getDataSourceRegistry(), extension.getDatasourceName(),
                extension.getTransactionContext(), STATEMENTS, new JacksonTypeManager(), queryExecutor);

        JsonNode template;
        try (var in = getClass().getClassLoader().getResourceAsStream("credential-definitions/legal-person.json")) {
            template = MAPPER.readTree(in);
        }
        @SuppressWarnings("unchecked")
        var configuration = new HashMap<String, Object>(MAPPER.convertValue(template.get("attestationDefinition").get("configuration"), Map.class));
        // the template names the datasource "legalperson"; a deployment points it at its own datasource
        configuration.put("dataSourceName", extension.getDatasourceName());
        var definition = AttestationDefinition.Builder.newInstance()
                .id(template.get("attestationDefinition").get("id").asText())
                .participantContextId("issuer")
                .attestationType(template.get("attestationDefinition").get("attestationType").asText())
                .configuration(configuration)
                .build();
        source = attestationSourceFactory(extension, queryExecutor).createSource(definition);

        mappings = new java.util.ArrayList<>();
        template.get("credentialDefinitions").get(0).get("mappings").forEach(m ->
                mappings.add(new MappingDefinition(m.get("input").asText(), m.get("output").asText(), m.get("required").asBoolean())));
    }

    /**
     * EDC 0.18 builds the factory with three arguments, EDC 1.0 adds a Jackson 3 mapper supplier: pick the constructor
     * that exists, so that the same test runs on both lines.
     */
    private static DatabaseAttestationSourceFactory attestationSourceFactory(PostgresqlStoreSetupExtension extension, QueryExecutor queryExecutor) {
        try {
            var constructors = DatabaseAttestationSourceFactory.class.getConstructors();
            var three = java.util.Arrays.stream(constructors).filter(c -> c.getParameterCount() == 3).findFirst();
            if (three.isPresent()) {
                return (DatabaseAttestationSourceFactory) three.get().newInstance(extension.getTransactionContext(), queryExecutor, extension.getDataSourceRegistry());
            }
            var jsonMapperClass = Class.forName("tools.jackson.databind.json.JsonMapper");
            var builder = jsonMapperClass.getMethod("builder").invoke(null);
            var buildMethod = builder.getClass().getMethod("build");
            buildMethod.setAccessible(true);
            var mapper = buildMethod.invoke(builder);
            java.util.function.Supplier<Object> supplier = () -> mapper;
            return (DatabaseAttestationSourceFactory) constructors[0].newInstance(extension.getTransactionContext(), queryExecutor, extension.getDataSourceRegistry(), supplier);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @AfterEach
    void tearDown(PostgresqlStoreSetupExtension extension) {
        extension.runQuery("DROP TABLE " + STATEMENTS.getLegalPersonAttestationTable() + " CASCADE");
    }

    private AttestationContext contextOf(String id) {
        var context = mock(AttestationContext.class);
        when(context.participantContextId()).thenReturn(id);
        return context;
    }

    /**
     * Applies every mapping and merges the results, as the issuance flow does for the credential subject.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> mapClaims(Map<String, Object> attestation) {
        var mapper = new IssuanceClaimsMapperImpl();
        var merged = new LinkedHashMap<String, Object>();
        for (var mapping : mappings) {
            var result = mapper.apply(mapping, attestation);
            assertThat(result.succeeded()).as(mapping.input() + " -> " + result.getFailureDetail()).isTrue();
            merge(merged, result.getContent());
        }
        return merged;
    }

    @SuppressWarnings("unchecked")
    private void merge(Map<String, Object> target, Map<String, Object> source) {
        source.forEach((key, value) -> {
            if (value instanceof Map && target.get(key) instanceof Map) {
                merge((Map<String, Object>) target.get(key), (Map<String, Object>) value);
            } else {
                target.put(key, value);
            }
        });
    }

    @Test
    void shouldProduceTheCredentialSubjectClaims_forAFullRow() {
        store.save(new LegalPersonAttestation("a1", HOLDER, "ACME SAS", RegistrationNumberType.VAT_ID, "FR12345678901", "FR", "DE"));

        var attestation = source.execute(contextOf(HOLDER));

        assertThat(attestation.succeeded()).isTrue();
        assertThat(mapClaims(attestation.getContent())).isEqualTo(Map.of("credentialSubject", Map.of(
                "name", "ACME SAS",
                "registrationNumber", Map.of("type", "VAT_ID", "value", "FR12345678901"),
                "legalAddress", Map.of("countryCode", "FR"),
                "headquartersAddress", Map.of("countryCode", "DE"))));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldOmitTheNameClaim_whenTheNameIsNull() {
        store.save(new LegalPersonAttestation("a2", HOLDER, null, RegistrationNumberType.LEI, "529900T8BM49AURSDO55", "FR", "FR"));

        var attestation = source.execute(contextOf(HOLDER));

        var subject = (Map<String, Object>) mapClaims(attestation.getContent()).get("credentialSubject");
        assertThat(subject).doesNotContainKey("name");
        assertThat(subject).containsKeys("registrationNumber", "legalAddress", "headquartersAddress");
    }

    /**
     * The template marks the attestation required. IdentityHub 1.0 then refuses a holder without row with an explicit
     * failure. IdentityHub 0.18 ignores the flag and returns a null result, which the pipeline would put in a
     * putAll (NullPointerException): create the row before the holder asks for the credential.
     */
    @Test
    void shouldRefuseAHolderWithoutAttestation_onIdentityHub10_andReturnNullOn018() {
        store.save(new LegalPersonAttestation("a3", HOLDER, "ACME", RegistrationNumberType.EORI, "FR123", "FR", "FR"));

        var attestation = source.execute(contextOf("did:web:unknown.example"));

        if ("/v1".equals(System.getProperty("expectedApiVersion"))) {
            assertThat(attestation.failed()).isTrue();
            assertThat(attestation.getFailureDetail()).contains("did:web:unknown.example");
        } else {
            assertThat(attestation.succeeded()).isTrue();
            assertThat(attestation.getContent()).isNull();
        }
    }

    @Test
    void shouldFailTheRequiredMappings_whenTheSourceReturnsNoClaims() {
        var mapper = new IssuanceClaimsMapperImpl();

        var required = mappings.stream().filter(MappingDefinition::required).toList();

        assertThat(required).isNotEmpty();
        assertThat(required).allSatisfy(m -> assertThat(mapper.apply(m, Map.of()).failed()).as(m.input()).isTrue());
    }

    @Test
    void shouldExposeEveryMappingInputAsAColumn() {
        store.save(new LegalPersonAttestation("a4", HOLDER, null, RegistrationNumberType.VAT_ID, "FR1", "FR", "FR"));

        var attestation = source.execute(contextOf(HOLDER)).getContent();

        assertThat(attestation.keySet()).containsAll(mappings.stream().map(MappingDefinition::input).toList());
    }
}
