package org.eonax.edc.legalperson.store.sql;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eonax.edc.legalperson.store.sql.postgres.PostgresLegalPersonAttestationStatements;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationFileTest {

    private static final String SCHEMA = "legal-person-attestation-schema.sql";
    private static final String MIGRATION = "legal-person/legal-person-attestation.sql";
    private static final Pattern COLUMN = Pattern.compile("^\\s+([a-z_]+)\\s+(?:varchar|char\\(2\\))", Pattern.MULTILINE);

    private static String read(String resource) throws IOException {
        try (var in = MigrationFileTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertThat(in).as(resource).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Set<String> columns(String ddl) {
        var result = new LinkedHashSet<String>();
        var matcher = COLUMN.matcher(ddl);
        while (matcher.find()) {
            result.add(matcher.group(1));
        }
        return result;
    }

    private static String normalize(String ddl) {
        return ddl.replaceAll("--.*", "").replaceAll("\\s+", " ").trim().toLowerCase();
    }

    @Test
    void migrationAndBootstrapperSchema_shouldDeclareTheSameTable() throws IOException {
        assertThat(normalize(read(MIGRATION))).isEqualTo(normalize(read(SCHEMA)));
    }

    @Test
    void migrationCopy_shouldNotBeUnderADbMigrationLocation() throws IOException {
        // Flyway scans a classpath location recursively: a host configured with classpath:db/migration would
        // apply a script found below it, under the version of the file name, ahead of its own scripts.
        var roots = MigrationFileTest.class.getClassLoader().getResources("db/migration");
        while (roots.hasMoreElements()) {
            var url = roots.nextElement();
            try (var files = java.nio.file.Files.walk(java.nio.file.Path.of(java.net.URI.create(url.toString())))) {
                assertThat(files.filter(java.nio.file.Files::isRegularFile)).as(url.toString()).isEmpty();
            } catch (java.nio.file.FileSystemNotFoundException e) {
                // a jar of a dependency: not ours
            }
        }
    }

    @Test
    void ddl_shouldEnforceOneRowPerHolderAndValidCodes() throws IOException {
        var ddl = normalize(read(MIGRATION));

        assertThat(ddl).contains("unique (holder_id)");
        assertThat(ddl).contains("'vat_id'", "'lei'", "'eori'");
        assertThat(ddl).contains("~ '^[a-z]{2}$'".replace("[a-z]", "[A-Z]").toLowerCase());
    }

    @Test
    void columns_shouldMatchTheStatements() throws IOException {
        var statements = new PostgresLegalPersonAttestationStatements();

        assertThat(columns(read(SCHEMA))).containsExactlyInAnyOrder(
                statements.getIdColumn(), statements.getHolderIdColumn(), statements.getNameColumn(),
                statements.getRegistrationNumberTypeColumn(), statements.getRegistrationNumberValueColumn(),
                statements.getLegalAddressCountryCodeColumn(), statements.getHeadquartersAddressCountryCodeColumn());
    }

    @Test
    void credentialTemplateInputs_shouldBeColumnsOfTheTable() throws IOException {
        var template = new ObjectMapper().readTree(read("credential-definitions/legal-person.json"));
        var ddlColumns = columns(read(SCHEMA));

        for (var def : template.get("credentialDefinitions")) {
            for (var mapping : def.get("mappings")) {
                assertThat(ddlColumns).contains(mapping.get("input").asText());
            }
        }
        assertThat(ddlColumns).contains(template.get("attestationDefinition").get("configuration").get("idColumn").asText());
    }
}
