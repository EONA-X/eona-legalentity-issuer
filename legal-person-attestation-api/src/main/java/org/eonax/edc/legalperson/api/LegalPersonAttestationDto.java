package org.eonax.edc.legalperson.api;

/**
 * Request body of the attestation admin API. Strings only: validation reports every problem at once.
 * {@code did} is optional and not persisted: when set, it must match the DID of the holder.
 */
public record LegalPersonAttestationDto(String id,
                                        String holderId,
                                        String name,
                                        String registrationNumberType,
                                        String registrationNumberValue,
                                        String legalAddressCountryCode,
                                        String headquartersAddressCountryCode,
                                        String did) {
}
