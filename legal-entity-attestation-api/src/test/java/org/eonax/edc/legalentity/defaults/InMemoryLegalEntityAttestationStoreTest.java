package org.eonax.edc.legalentity.defaults;

import org.eclipse.edc.query.CriterionOperatorRegistryImpl;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStoreTestBase;

class InMemoryLegalEntityAttestationStoreTest extends LegalEntityAttestationStoreTestBase {

    private final InMemoryLegalEntityAttestationStore store =
            new InMemoryLegalEntityAttestationStore(CriterionOperatorRegistryImpl.ofDefaults());

    @Override
    protected LegalEntityAttestationStore getStore() {
        return store;
    }
}
