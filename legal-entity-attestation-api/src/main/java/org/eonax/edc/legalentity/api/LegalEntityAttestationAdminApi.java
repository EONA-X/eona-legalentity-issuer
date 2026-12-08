package org.eonax.edc.legalentity.api;

import jakarta.ws.rs.core.Response;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eonax.edc.legalentity.spi.LegalEntityAttestation;

import java.util.Collection;

/**
 * Issuer admin API to write and read the legal entity attestations.
 */
public interface LegalEntityAttestationAdminApi {

    /**
     * Creates an attestation. 201 with the stored id, 400 when invalid, 409 when the id or the holder is taken.
     */
    Response createLegalEntityAttestation(String participantContextId, LegalEntityAttestationDto dto);

    /**
     * Updates an attestation. 204, 400 when invalid, 404 when missing.
     */
    void updateLegalEntityAttestation(String participantContextId, LegalEntityAttestationDto dto);

    /**
     * Deletes an attestation. 204, 404 when missing.
     */
    void deleteLegalEntityAttestation(String participantContextId, String id);

    /**
     * Queries attestations with a {@link QuerySpec}; a missing body means all.
     */
    Collection<LegalEntityAttestation> queryLegalEntityAttestations(String participantContextId, QuerySpec querySpec);
}
