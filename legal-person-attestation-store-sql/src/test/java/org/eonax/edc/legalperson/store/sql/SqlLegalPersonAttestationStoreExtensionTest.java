package org.eonax.edc.legalperson.store.sql;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.junit.extensions.DependencyInjectionExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.types.TypeManager;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.bootstrapper.SqlSchemaBootstrapper;
import org.eclipse.edc.transaction.datasource.spi.DataSourceRegistry;
import org.eclipse.edc.transaction.spi.TransactionContext;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(DependencyInjectionExtension.class)
class SqlLegalPersonAttestationStoreExtensionTest {

    private final SqlSchemaBootstrapper bootstrapper = mock();

    @BeforeEach
    void setUp(ServiceExtensionContext context) {
        context.registerService(DataSourceRegistry.class, mock(DataSourceRegistry.class));
        context.registerService(TransactionContext.class, mock(TransactionContext.class));
        context.registerService(QueryExecutor.class, mock(QueryExecutor.class));
        context.registerService(SqlSchemaBootstrapper.class, bootstrapper);
        var typeManager = mock(TypeManager.class);
        when(typeManager.getMapper()).thenReturn(new ObjectMapper());
        context.registerService(TypeManager.class, typeManager);
    }

    @Test
    void shouldProvideTheSqlStore_andRegisterTheSchema(SqlLegalPersonAttestationStoreExtension extension) {
        var store = extension.sqlLegalPersonAttestationStore();

        assertThat(store).isInstanceOf(LegalPersonAttestationStore.class).isInstanceOf(SqlLegalPersonAttestationStore.class);
        verify(bootstrapper).addStatementFromResource(any(), eq("legal-person-attestation-schema.sql"));
    }
}
