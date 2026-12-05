package org.eonax.edc.legalperson.api;

import jakarta.ws.rs.core.Response;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eonax.edc.legalperson.spi.LegalPersonAttestation;

import java.util.Collection;

/**
 * Issuer admin API to write and read the legal person attestations.
 */
public interface LegalPersonAttestationAdminApi {

    /**
     * Creates an attestation. 201 with the stored id, 400 when invalid, 409 when the id or the holder is taken.
     */
    Response createLegalPersonAttestation(String participantContextId, LegalPersonAttestationDto dto);

    /**
     * Updates an attestation. 204, 400 when invalid, 404 when missing.
     */
    void updateLegalPersonAttestation(String participantContextId, LegalPersonAttestationDto dto);

    /**
     * Deletes an attestation. 204, 404 when missing.
     */
    void deleteLegalPersonAttestation(String participantContextId, String id);

    /**
     * Queries attestations with a {@link QuerySpec}; a missing body means all.
     */
    Collection<LegalPersonAttestation> queryLegalPersonAttestations(String participantContextId, QuerySpec querySpec);
}
