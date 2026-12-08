package eu.eonax.edc.legalentity.defaults;

import org.eclipse.edc.query.CriterionOperatorRegistryImpl;
import eu.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import eu.eonax.edc.legalentity.spi.LegalEntityAttestationStoreTestBase;

class InMemoryLegalEntityAttestationStoreTest extends LegalEntityAttestationStoreTestBase {

    private final InMemoryLegalEntityAttestationStore store =
            new InMemoryLegalEntityAttestationStore(CriterionOperatorRegistryImpl.ofDefaults());

    @Override
    protected LegalEntityAttestationStore getStore() {
        return store;
    }
}
