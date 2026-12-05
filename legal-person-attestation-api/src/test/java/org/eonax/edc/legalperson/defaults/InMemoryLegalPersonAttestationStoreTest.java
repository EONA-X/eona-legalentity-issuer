package org.eonax.edc.legalperson.defaults;

import org.eclipse.edc.query.CriterionOperatorRegistryImpl;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStoreTestBase;

class InMemoryLegalPersonAttestationStoreTest extends LegalPersonAttestationStoreTestBase {

    private final InMemoryLegalPersonAttestationStore store =
            new InMemoryLegalPersonAttestationStore(CriterionOperatorRegistryImpl.ofDefaults());

    @Override
    protected LegalPersonAttestationStore getStore() {
        return store;
    }
}
