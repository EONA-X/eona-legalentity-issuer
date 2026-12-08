package org.eonax.edc.legalentity.api;

import io.restassured.common.mapper.TypeRef;
import io.restassured.specification.RequestSpecification;

import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.issuerservice.spi.holder.model.Holder;
import org.eclipse.edc.junit.annotations.ApiTest;
import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.ServiceResult;
import org.eclipse.edc.spi.result.StoreResult;
import org.eclipse.edc.web.jersey.testfixtures.RestControllerTestBase;
import org.eonax.edc.legalentity.spi.LegalEntityAttestation;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.RegistrationNumberType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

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
class LegalEntityAttestationApiControllerTest extends RestControllerTestBase {

    private static final String PARTICIPANT_ID = "test-participant";
    private static final String HOLDER_ID = "did:web:acme";
    private final LegalEntityAttestationStore store = mock();
    private final HolderService holderService = mock();

    @Override
    protected Object controller() {
        return new LegalEntityAttestationApiController(store, new LegalEntityAttestationValidator(), holderService);
    }

    private static Holder holder(String did) {
        return Holder.Builder.newInstance().holderId(HOLDER_ID).participantContextId(PARTICIPANT_ID).did(did).holderName("ACME").build();
    }

    private void holderExists(String did) {
        when(holderService.queryHolders(any())).thenReturn(ServiceResult.success(List.of(holder(did))));
    }

    private void holderMissing() {
        when(holderService.queryHolders(any())).thenReturn(ServiceResult.success(List.of()));
    }

    private static LegalEntityAttestationDto withDid(String did) {
        return new LegalEntityAttestationDto("id-1", HOLDER_ID, "ACME", "VAT_ID", "FR12345678901", "FR", "DE", did);
    }

    private RequestSpecification baseRequest() {
        return given()
                .baseUri("http://localhost:" + port + ApiVersion.PATH + "/participants/" + PARTICIPANT_ID + "/attestation-legal-entity")
                .when();
    }

    private static LegalEntityAttestationDto dto(String id, String legalCountry) {
        return new LegalEntityAttestationDto(id, "did:web:acme", "ACME", "VAT_ID", "FR12345678901", legalCountry, "DE", null);
    }

    private static LegalEntityAttestation attestation(String id) {
        return new LegalEntityAttestation(id, "did:web:acme", "ACME", RegistrationNumberType.VAT_ID, "FR12345678901", "FR", "DE");
    }

    @Nested
    class Create {
        @Test
        void shouldReturn201WithTheStoredId() {
            holderExists(HOLDER_ID);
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
            verifyNoInteractions(holderService);
        }

        @Test
        void shouldReturn400_whenHolderIsUnknown() {
            holderMissing();

            var body = baseRequest().contentType(JSON).body(dto(null, "FR")).post()
                    .then().statusCode(400).extract().asString();

            assertThat(body).contains("holder 'did:web:acme' not found in participant context 'test-participant'");
            verifyNoInteractions(store);
        }

        @Test
        void shouldQueryTheHolderByHolderIdAndParticipantContext() {
            holderMissing();

            baseRequest().contentType(JSON).body(dto(null, "FR")).post().then().statusCode(400);

            verify(holderService).queryHolders(assertArg(spec -> assertThat(spec.getFilterExpression())
                    .containsExactlyInAnyOrder(
                            new Criterion("holderId", "=", HOLDER_ID),
                            new Criterion("participantContextId", "=", PARTICIPANT_ID))));
        }

        @Test
        void shouldReturn500_andNotTouchTheStore_whenHolderQueryFails() {
            when(holderService.queryHolders(any())).thenReturn(ServiceResult.unexpected("boom"));

            baseRequest().contentType(JSON).body(dto(null, "FR")).post().then().statusCode(500);

            verifyNoInteractions(store);
        }

        @Test
        void shouldReturn400_whenDidDoesNotMatchTheHolder() {
            holderExists("did:web:acme");

            var body = baseRequest().contentType(JSON).body(withDid("did:web:other")).post()
                    .then().statusCode(400).extract().asString();

            assertThat(body).contains("did 'did:web:other' does not match the DID 'did:web:acme' of holder 'did:web:acme'");
            verifyNoInteractions(store);
        }

        @Test
        void shouldReturn201_whenDidMatchesTheHolder() {
            holderExists("did:web:acme");
            when(store.save(any())).thenReturn(StoreResult.success(attestation("stored-id")));

            baseRequest().contentType(JSON).body(withDid("did:web:acme")).post().then().statusCode(201);
        }

        @Test
        void shouldReturn201_whenDidIsBlank() {
            holderExists("did:web:acme");
            when(store.save(any())).thenReturn(StoreResult.success(attestation("stored-id")));

            baseRequest().contentType(JSON).body(withDid(" ")).post().then().statusCode(201);
        }

        @Test
        void shouldReturn409_whenAlreadyExists() {
            holderExists(HOLDER_ID);
            when(store.save(any())).thenReturn(StoreResult.alreadyExists("exists"));

            baseRequest().contentType(JSON).body(dto(null, "FR")).post()
                    .then().statusCode(409);
        }
    }

    @Nested
    class Update {
        @Test
        void shouldReturn204() {
            holderExists(HOLDER_ID);
            when(store.update(any())).thenReturn(StoreResult.success());

            baseRequest().contentType(JSON).body(dto("id-1", "FR")).put()
                    .then().statusCode(204);
        }

        @Test
        void shouldReturn404_whenMissing() {
            holderExists(HOLDER_ID);
            when(store.update(any())).thenReturn(StoreResult.notFound("missing"));

            baseRequest().contentType(JSON).body(dto("id-1", "FR")).put()
                    .then().statusCode(404);
        }

        @Test
        void shouldReturn400_whenInvalid() {
            baseRequest().contentType(JSON).body(dto("id-1", "FRA")).put()
                    .then().statusCode(400);

            verifyNoInteractions(store);
            verifyNoInteractions(holderService);
        }

        @Test
        void shouldReturn400_whenHolderIsUnknown() {
            holderMissing();

            var body = baseRequest().contentType(JSON).body(dto("id-1", "FR")).put()
                    .then().statusCode(400).extract().asString();

            assertThat(body).contains("holder 'did:web:acme' not found in participant context 'test-participant'");
            verifyNoInteractions(store);
        }

        @Test
        void shouldReturn400_whenDidDoesNotMatchTheHolder() {
            holderExists("did:web:acme");

            var body = baseRequest().contentType(JSON).body(withDid("did:web:other")).put()
                    .then().statusCode(400).extract().asString();

            assertThat(body).contains("did 'did:web:other' does not match the DID 'did:web:acme' of holder 'did:web:acme'");
            verifyNoInteractions(store);
        }

        @Test
        void shouldReturn204_whenDidMatchesTheHolder() {
            holderExists("did:web:acme");
            when(store.update(any())).thenReturn(StoreResult.success());

            baseRequest().contentType(JSON).body(withDid("did:web:acme")).put().then().statusCode(204);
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
                    .then().log().ifError().statusCode(200).extract().as(new TypeRef<List<LegalEntityAttestation>>() {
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
                    .then().log().ifError().statusCode(200).extract().as(new TypeRef<List<LegalEntityAttestation>>() {
                    });

            assertThat(result).containsExactly(attestation("id-1"));
        }
    }
}
