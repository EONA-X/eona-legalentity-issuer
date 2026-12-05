package org.eonax.edc.legalperson;

import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.junit.extensions.DependencyInjectionExtension;
import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.web.spi.WebService;
import org.eonax.edc.legalperson.api.LegalPersonAttestationApiController;
import org.eonax.edc.legalperson.defaults.InMemoryLegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.edc.identityhub.spi.webcontext.IdentityHubApiContext.ISSUERADMIN;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(DependencyInjectionExtension.class)
class LegalPersonAttestationApiExtensionTest {

    private final WebService webService = mock();

    @BeforeEach
    void setUp(ServiceExtensionContext context) {
        context.registerService(WebService.class, webService);
        context.registerService(LegalPersonAttestationStore.class, mock(LegalPersonAttestationStore.class));
        context.registerService(HolderService.class, mock(HolderService.class));
        context.registerService(CriterionOperatorRegistry.class, mock(CriterionOperatorRegistry.class));
    }

    @Test
    void shouldRegisterTheControllerOnTheIssuerAdminContext(ServiceExtensionContext context, LegalPersonAttestationApiExtension extension) {
        extension.initialize(context);

        verify(webService).registerResource(org.mockito.ArgumentMatchers.eq(ISSUERADMIN), isA(LegalPersonAttestationApiController.class));
    }

    @Test
    void shouldProvideAnInMemoryStoreByDefault(LegalPersonAttestationDefaultServicesExtension extension) {
        assertThat(extension.attestationStore()).isInstanceOf(InMemoryLegalPersonAttestationStore.class);
    }
}
