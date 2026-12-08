package org.eonax.edc.legalentity.spi;

import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.StoreResult;

import java.util.stream.Stream;

/**
 * Persistence of {@link LegalEntityAttestation}. The holder id is unique: the IdentityHub database attestation
 * source reads one row per holder.
 */
public interface LegalEntityAttestationStore {

    String ATTESTATION_NOT_FOUND = "Legal entity attestation with ID %s could not be found";
    String ATTESTATION_ALREADY_EXISTS = "Legal entity attestation already exists (same id or same holder)";

    Stream<LegalEntityAttestation> query(QuerySpec querySpec);

    LegalEntityAttestation findById(String id);

    /**
     * Saves the attestation with the id it carries, or a generated one when the id is null.
     * Fails with ALREADY_EXISTS when the id or the holder id is taken.
     */
    StoreResult<LegalEntityAttestation> save(LegalEntityAttestation attestation);

    StoreResult<Void> update(LegalEntityAttestation attestation);

    StoreResult<LegalEntityAttestation> deleteById(String id);
}
