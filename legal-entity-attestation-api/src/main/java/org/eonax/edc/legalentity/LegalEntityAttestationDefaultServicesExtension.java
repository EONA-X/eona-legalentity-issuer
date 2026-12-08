package org.eonax.edc.legalentity;

import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provider;
import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eonax.edc.legalentity.defaults.InMemoryLegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;

@Extension(value = LegalEntityAttestationDefaultServicesExtension.NAME)
public class LegalEntityAttestationDefaultServicesExtension implements ServiceExtension {

    public static final String NAME = "Legal Entity Attestation Default Services";

    @Inject
    private CriterionOperatorRegistry criterionOperatorRegistry;

    @Override
    public String name() {
        return NAME;
    }

    @Provider(isDefault = true)
    public LegalEntityAttestationStore attestationStore() {
        return new InMemoryLegalEntityAttestationStore(criterionOperatorRegistry);
    }
}
