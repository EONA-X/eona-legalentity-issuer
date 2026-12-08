package org.eonax.edc.legalentity.api;

/**
 * Request body of the attestation admin API. Strings only: validation reports every problem at once.
 * {@code did} is optional and not persisted: when set, it must match the DID of the holder.
 */
public record LegalEntityAttestationDto(String id,
                                        String holderId,
                                        String name,
                                        String registrationNumberType,
                                        String registrationNumberValue,
                                        String legalAddressCountryCode,
                                        String headquartersAddressCountryCode,
                                        String did) {
}
