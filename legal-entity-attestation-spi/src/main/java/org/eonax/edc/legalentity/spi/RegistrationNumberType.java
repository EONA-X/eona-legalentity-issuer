package org.eonax.edc.legalentity.spi;

/**
 * Type of the registration number of a legal entity, among the numbers Gaia-X trust anchors verify.
 */
public enum RegistrationNumberType {
    VAT_ID,
    LEI,
    EORI;

    /**
     * Parses the exact enum name. Case-sensitive: "vat_id" is rejected.
     */
    public static RegistrationNumberType parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Registration number type is required");
        }
        for (var type : values()) {
            if (type.name().equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown registration number type '%s', expected one of VAT_ID, LEI, EORI".formatted(value));
    }
}
