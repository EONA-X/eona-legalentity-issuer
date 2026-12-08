package org.eonax.edc.legalentity;

import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.junit.extensions.DependencyInjectionExtension;
import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.web.spi.WebService;
import org.eonax.edc.legalentity.api.LegalEntityAttestationApiController;
import org.eonax.edc.legalentity.defaults.InMemoryLegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.edc.identityhub.spi.webcontext.IdentityHubApiContext.ISSUERADMIN;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(DependencyInjectionExtension.class)
class LegalEntityAttestationApiExtensionTest {

    private final WebService webService = mock();

    @BeforeEach
    void setUp(ServiceExtensionContext context) {
        context.registerService(WebService.class, webService);
        context.registerService(LegalEntityAttestationStore.class, mock(LegalEntityAttestationStore.class));
        context.registerService(HolderService.class, mock(HolderService.class));
        context.registerService(CriterionOperatorRegistry.class, mock(CriterionOperatorRegistry.class));
    }

    @Test
    void shouldRegisterTheControllerOnTheIssuerAdminContext(ServiceExtensionContext context, LegalEntityAttestationApiExtension extension) {
        extension.initialize(context);

        verify(webService).registerResource(org.mockito.ArgumentMatchers.eq(ISSUERADMIN), isA(LegalEntityAttestationApiController.class));
    }

    @Test
    void shouldProvideAnInMemoryStoreByDefault(LegalEntityAttestationDefaultServicesExtension extension) {
        assertThat(extension.attestationStore()).isInstanceOf(InMemoryLegalEntityAttestationStore.class);
    }
}
