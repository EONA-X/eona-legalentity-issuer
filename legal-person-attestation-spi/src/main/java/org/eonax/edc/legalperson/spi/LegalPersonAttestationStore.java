package org.eonax.edc.legalperson.spi;

import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.StoreResult;

import java.util.stream.Stream;

/**
 * Persistence of {@link LegalPersonAttestation}. The holder id is unique: the IdentityHub database attestation
 * source reads one row per holder.
 */
public interface LegalPersonAttestationStore {

    String ATTESTATION_NOT_FOUND = "Legal person attestation with ID %s could not be found";
    String ATTESTATION_ALREADY_EXISTS = "Legal person attestation already exists (same id or same holder)";

    Stream<LegalPersonAttestation> query(QuerySpec querySpec);

    LegalPersonAttestation findById(String id);

    /**
     * Saves the attestation with the id it carries, or a generated one when the id is null.
     * Fails with ALREADY_EXISTS when the id or the holder id is taken.
     */
    StoreResult<LegalPersonAttestation> save(LegalPersonAttestation attestation);

    StoreResult<Void> update(LegalPersonAttestation attestation);

    StoreResult<LegalPersonAttestation> deleteById(String id);
}
