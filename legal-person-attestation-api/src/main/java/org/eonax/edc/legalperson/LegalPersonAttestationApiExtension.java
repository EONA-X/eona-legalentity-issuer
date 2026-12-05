package org.eonax.edc.legalperson;

import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.web.spi.WebService;
import org.eonax.edc.legalperson.api.LegalPersonAttestationApiController;
import org.eonax.edc.legalperson.api.LegalPersonAttestationValidator;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;

import static org.eclipse.edc.identityhub.spi.webcontext.IdentityHubApiContext.ISSUERADMIN;

@Extension(value = LegalPersonAttestationApiExtension.NAME)
public class LegalPersonAttestationApiExtension implements ServiceExtension {

    public static final String NAME = "Legal Person Attestation API";

    @Inject
    private WebService webService;

    @Inject
    private LegalPersonAttestationStore attestationStore;

    @Inject
    private HolderService holderService;

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void initialize(ServiceExtensionContext context) {
        webService.registerResource(ISSUERADMIN, new LegalPersonAttestationApiController(attestationStore, new LegalPersonAttestationValidator(), holderService));
    }
}
