package org.eonax.edc.legalentity.spi;

/**
 * Attestation of the legal identity of a participant, the source of a LegalEntityCredential.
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
public record LegalEntityAttestation(String id,
                                     String holderId,
                                     String name,
                                     RegistrationNumberType registrationNumberType,
                                     String registrationNumberValue,
                                     String legalAddressCountryCode,
                                     String headquartersAddressCountryCode) {

    public LegalEntityAttestation withId(String newId) {
        return new LegalEntityAttestation(newId, holderId, name, registrationNumberType, registrationNumberValue,
                legalAddressCountryCode, headquartersAddressCountryCode);
    }
}
