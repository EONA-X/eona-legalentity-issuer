package org.eonax.edc.legalperson;

import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provider;
import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eonax.edc.legalperson.defaults.InMemoryLegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;

@Extension(value = LegalPersonAttestationDefaultServicesExtension.NAME)
public class LegalPersonAttestationDefaultServicesExtension implements ServiceExtension {

    public static final String NAME = "Legal Person Attestation Default Services";

    @Inject
    private CriterionOperatorRegistry criterionOperatorRegistry;

    @Override
    public String name() {
        return NAME;
    }

    @Provider(isDefault = true)
    public LegalPersonAttestationStore attestationStore() {
        return new InMemoryLegalPersonAttestationStore(criterionOperatorRegistry);
    }
}
