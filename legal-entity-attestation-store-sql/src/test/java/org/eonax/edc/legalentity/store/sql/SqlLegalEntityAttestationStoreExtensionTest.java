package org.eonax.edc.legalentity.store.sql;

import org.eclipse.edc.boot.system.injection.ObjectFactory;
import org.eclipse.edc.junit.extensions.DependencyInjectionExtension;
import org.eclipse.edc.spi.EdcException;
import org.eclipse.edc.spi.system.configuration.ConfigFactory;
import java.util.Map;
import javax.sql.DataSource;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.json.JacksonTypeManager;
import org.eclipse.edc.spi.types.TypeManager;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.bootstrapper.SqlSchemaBootstrapper;
import org.eclipse.edc.transaction.datasource.spi.DataSourceRegistry;
import org.eclipse.edc.transaction.spi.TransactionContext;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(DependencyInjectionExtension.class)
class SqlLegalEntityAttestationStoreExtensionTest {

    private final SqlSchemaBootstrapper bootstrapper = mock();
    private final DataSourceRegistry registry = mock();

    @BeforeEach
    void setUp(ServiceExtensionContext context) {
        context.registerService(DataSourceRegistry.class, registry);
        context.registerService(TransactionContext.class, mock(TransactionContext.class));
        context.registerService(QueryExecutor.class, mock(QueryExecutor.class));
        context.registerService(SqlSchemaBootstrapper.class, bootstrapper);
        context.registerService(TypeManager.class, new JacksonTypeManager());
    }

    @Test
    void shouldProvideTheSqlStore_andRegisterTheSchema(SqlLegalEntityAttestationStoreExtension extension) {
        var store = extension.sqlLegalEntityAttestationStore();

        assertThat(store).isInstanceOf(LegalEntityAttestationStore.class).isInstanceOf(SqlLegalEntityAttestationStore.class);
        verify(bootstrapper).addStatementFromResource(any(), eq("legal-entity-attestation-schema.sql"));
    }

    @Test
    void start_shouldFail_whenTheConfiguredDatasourceIsNotRegistered(ServiceExtensionContext context, ObjectFactory factory) {
        when(context.getConfig()).thenReturn(ConfigFactory.fromMap(Map.of("edc.sql.store.legalentity.datasource", "legalentity")));
        var extension = factory.constructInstance(SqlLegalEntityAttestationStoreExtension.class);

        assertThatThrownBy(extension::start)
                .isInstanceOf(EdcException.class)
                .hasMessageContaining("edc.sql.store.legalentity.datasource")
                .hasMessageContaining("'legalentity'")
                .hasMessageContaining("edc.datasource.legalentity");
    }

    @Test
    void start_shouldFail_whenTheDefaultDatasourceIsNotRegistered(SqlLegalEntityAttestationStoreExtension extension) {
        assertThatThrownBy(extension::start)
                .isInstanceOf(EdcException.class)
                .hasMessageContaining("'default'")
                .hasMessageContaining("edc.datasource.default");
    }

    @Test
    void start_shouldPass_whenTheDatasourceIsRegistered(SqlLegalEntityAttestationStoreExtension extension) {
        when(registry.resolve("default")).thenReturn(mock(DataSource.class));

        assertThatCode(extension::start).doesNotThrowAnyException();
    }
}
