package org.eonax.edc.legalperson.api;

import org.eonax.edc.legalperson.spi.RegistrationNumberType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Validates a {@link LegalPersonAttestationDto}. Country codes are ISO 3166-1 alpha-2, upper case.
 */
public class LegalPersonAttestationValidator {

    private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());

    /**
     * @return one message per problem, empty when valid
     */
    public List<String> validate(LegalPersonAttestationDto dto) {
        var errors = new ArrayList<String>();
        if (isBlank(dto.holderId())) {
            errors.add("holderId is required");
        }
        try {
            RegistrationNumberType.parse(dto.registrationNumberType());
        } catch (IllegalArgumentException e) {
            errors.add("registrationNumberType: " + e.getMessage());
        }
        if (isBlank(dto.registrationNumberValue())) {
            errors.add("registrationNumberValue is required");
        }
        checkCountry("legalAddressCountryCode", dto.legalAddressCountryCode(), errors);
        checkCountry("headquartersAddressCountryCode", dto.headquartersAddressCountryCode(), errors);
        return errors;
    }

    private void checkCountry(String field, String code, List<String> errors) {
        if (code == null || !COUNTRIES.contains(code)) {
            errors.add("%s must be an upper case ISO 3166-1 alpha-2 code, got '%s'".formatted(field, code));
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
