package org.eonax.edc.legalentity.api;

import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import org.eclipse.edc.api.auth.spi.RequiredScope;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The identity hub API authorization answers 403 on an endpoint that declares no required scope.
 */
class RequiredScopeTest {

    @Test
    void everyResourceMethod_shouldDeclareItsRequiredScope() {
        var actual = new TreeMap<String, String>();
        for (var method : LegalEntityAttestationApiController.class.getDeclaredMethods()) {
            if (isResourceMethod(method)) {
                var scope = method.getAnnotation(RequiredScope.class);
                actual.put(method.getName(), scope == null ? null : String.join(",", scope.value()));
            }
        }

        assertThat(actual).isEqualTo(Map.of(
                "createLegalEntityAttestation", "issuer-admin-api:attestation-legal-entity:write",
                "updateLegalEntityAttestation", "issuer-admin-api:attestation-legal-entity:write",
                "deleteLegalEntityAttestation", "issuer-admin-api:attestation-legal-entity:write",
                "queryLegalEntityAttestations", "issuer-admin-api:attestation-legal-entity:read"));
    }

    private boolean isResourceMethod(Method method) {
        return Arrays.asList(GET.class, POST.class, PUT.class, DELETE.class).stream().anyMatch(method::isAnnotationPresent);
    }
}
