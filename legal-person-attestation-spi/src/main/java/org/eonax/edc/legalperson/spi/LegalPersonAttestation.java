package org.eonax.edc.legalperson.spi;

/**
 * Attestation of the legal identity of a participant, the source of a LegalPersonCredential.
 * There is one attestation per holder.
 *
 * @param id                              attestation id
 * @param holderId                        holderId of the issuer Holder, not necessarily its DID
 * @param name                            legal name, may be null
 * @param registrationNumberType          type of the registration number
 * @param registrationNumberValue         value of the registration number
 * @param legalAddressCountryCode         ISO 3166-1 alpha-2 country of the legal address
 * @param headquartersAddressCountryCode  ISO 3166-1 alpha-2 country of the headquarters address
 */
public record LegalPersonAttestation(String id,
                                     String holderId,
                                     String name,
                                     RegistrationNumberType registrationNumberType,
                                     String registrationNumberValue,
                                     String legalAddressCountryCode,
                                     String headquartersAddressCountryCode) {

    public LegalPersonAttestation withId(String newId) {
        return new LegalPersonAttestation(newId, holderId, name, registrationNumberType, registrationNumberValue,
                legalAddressCountryCode, headquartersAddressCountryCode);
    }
}
