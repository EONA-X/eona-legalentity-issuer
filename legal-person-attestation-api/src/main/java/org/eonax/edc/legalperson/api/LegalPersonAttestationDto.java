package org.eonax.edc.legalperson.api;

/**
 * Request body of the attestation admin API. Strings only: validation reports every problem at once.
 */
public record LegalPersonAttestationDto(String id,
                                        String holderId,
                                        String name,
                                        String registrationNumberType,
                                        String registrationNumberValue,
                                        String legalAddressCountryCode,
                                        String headquartersAddressCountryCode) {
}
