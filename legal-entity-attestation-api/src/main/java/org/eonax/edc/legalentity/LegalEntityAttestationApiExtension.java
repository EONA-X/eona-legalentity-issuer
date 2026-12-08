package org.eonax.edc.legalentity;

import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.web.spi.WebService;
import org.eonax.edc.legalentity.api.LegalEntityAttestationApiController;
import org.eonax.edc.legalentity.api.LegalEntityAttestationValidator;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;

import static org.eclipse.edc.identityhub.spi.webcontext.IdentityHubApiContext.ISSUERADMIN;

@Extension(value = LegalEntityAttestationApiExtension.NAME)
public class LegalEntityAttestationApiExtension implements ServiceExtension {

    public static final String NAME = "Legal Entity Attestation API";

    @Inject
    private WebService webService;

    @Inject
    private LegalEntityAttestationStore attestationStore;

    @Inject
    private HolderService holderService;

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void initialize(ServiceExtensionContext context) {
        webService.registerResource(ISSUERADMIN, new LegalEntityAttestationApiController(attestationStore, new LegalEntityAttestationValidator(), holderService));
    }
}
