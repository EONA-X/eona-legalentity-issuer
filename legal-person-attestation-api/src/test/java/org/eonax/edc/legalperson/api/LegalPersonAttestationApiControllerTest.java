package org.eonax.edc.legalperson.api;

import io.restassured.common.mapper.TypeRef;
import io.restassured.specification.RequestSpecification;
import org.eclipse.edc.identityhub.api.Versions;
import org.eclipse.edc.junit.annotations.ApiTest;
import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.StoreResult;
import org.eclipse.edc.web.jersey.testfixtures.RestControllerTestBase;
import org.eonax.edc.legalperson.spi.LegalPersonAttestation;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.RegistrationNumberType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ApiTest
class LegalPersonAttestationApiControllerTest extends RestControllerTestBase {

    private static final String PARTICIPANT_ID = "test-participant";
    private final LegalPersonAttestationStore store = mock();

    @Override
    protected Object controller() {
        return new LegalPersonAttestationApiController(store, new LegalPersonAttestationValidator());
    }

    private RequestSpecification baseRequest() {
        var participant = Base64.getUrlEncoder().encodeToString(PARTICIPANT_ID.getBytes());
        return given()
                .baseUri("http://localhost:" + port + Versions.UNSTABLE + "/participants/" + participant + "/attestation-legal-person")
                .when();
    }

    private static LegalPersonAttestationDto dto(String id, String legalCountry) {
        return new LegalPersonAttestationDto(id, "did:web:acme", "ACME", "VAT_ID", "FR12345678901", legalCountry, "DE");
    }

    private static LegalPersonAttestation attestation(String id) {
        return new LegalPersonAttestation(id, "did:web:acme", "ACME", RegistrationNumberType.VAT_ID, "FR12345678901", "FR", "DE");
    }

    @Nested
    class Create {
        @Test
        void shouldReturn201WithTheStoredId() {
            when(store.save(any())).thenReturn(StoreResult.success(attestation("stored-id")));

            var id = baseRequest().contentType(JSON).body(dto("client-id", "FR")).post()
                    .then().log().ifError().statusCode(201).extract().asString();

            assertThat(id).contains("stored-id");
            verify(store).save(assertArg(a -> {
                assertThat(a.id()).isEqualTo("client-id");
                assertThat(a.registrationNumberType()).isEqualTo(RegistrationNumberType.VAT_ID);
                assertThat(a.legalAddressCountryCode()).isEqualTo("FR");
            }));
        }

        @Test
        void shouldReturn400_andNotTouchTheStore_whenCountryIsInvalid() {
            baseRequest().contentType(JSON).body(dto(null, "fr")).post()
                    .then().statusCode(400);

            verifyNoInteractions(store);
        }

        @Test
        void shouldReturn409_whenAlreadyExists() {
            when(store.save(any())).thenReturn(StoreResult.alreadyExists("exists"));

            baseRequest().contentType(JSON).body(dto(null, "FR")).post()
                    .then().statusCode(409);
        }
    }

    @Nested
    class Update {
        @Test
        void shouldReturn204() {
            when(store.update(any())).thenReturn(StoreResult.success());

            baseRequest().contentType(JSON).body(dto("id-1", "FR")).put()
                    .then().statusCode(204);
        }

        @Test
        void shouldReturn404_whenMissing() {
            when(store.update(any())).thenReturn(StoreResult.notFound("missing"));

            baseRequest().contentType(JSON).body(dto("id-1", "FR")).put()
                    .then().statusCode(404);
        }

        @Test
        void shouldReturn400_whenInvalid() {
            baseRequest().contentType(JSON).body(dto("id-1", "FRA")).put()
                    .then().statusCode(400);

            verifyNoInteractions(store);
        }
    }

    @Nested
    class Delete {
        @Test
        void shouldReturn204() {
            when(store.deleteById("id-1")).thenReturn(StoreResult.success(attestation("id-1")));

            baseRequest().delete("/id-1").then().statusCode(204);
        }

        @Test
        void shouldReturn404_whenMissing() {
            when(store.deleteById("id-1")).thenReturn(StoreResult.notFound("missing"));

            baseRequest().delete("/id-1").then().statusCode(404);
        }
    }

    @Nested
    class Query {
        @Test
        void shouldQueryWithoutBody() {
            when(store.query(assertArg(spec -> assertThat(spec.getFilterExpression()).isEmpty())))
                    .thenReturn(Stream.of(attestation("id-1")));

            var result = baseRequest().contentType(JSON).post("/request")
                    .then().log().ifError().statusCode(200).extract().as(new TypeRef<List<LegalPersonAttestation>>() {
                    });

            assertThat(result).containsExactly(attestation("id-1"));
        }

        @Test
        void shouldQueryWithBody() {
            var criterion = new Criterion("holderId", "=", "did:web:acme");
            when(store.query(assertArg(spec -> assertThat(spec.getFilterExpression()).hasSize(1))))
                    .thenReturn(Stream.of(attestation("id-1")));

            var result = baseRequest().contentType(JSON)
                    .body(QuerySpec.Builder.newInstance().filter(criterion).build()).post("/request")
                    .then().log().ifError().statusCode(200).extract().as(new TypeRef<List<LegalPersonAttestation>>() {
                    });

            assertThat(result).containsExactly(attestation("id-1"));
        }
    }
}
