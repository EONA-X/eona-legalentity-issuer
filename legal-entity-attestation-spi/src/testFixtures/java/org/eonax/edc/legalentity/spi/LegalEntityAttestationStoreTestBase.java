package org.eonax.edc.legalentity.spi;

import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.query.SortOrder;
import org.eclipse.edc.spi.result.StoreFailure;
import org.eclipse.edc.spi.result.StoreResult;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract of a {@link LegalEntityAttestationStore}, shared by the in-memory and the SQL implementations.
 */
public abstract class LegalEntityAttestationStoreTestBase {

    protected abstract LegalEntityAttestationStore getStore();

    protected LegalEntityAttestation attestation(String id, String holderId) {
        return new LegalEntityAttestation(id, holderId, "ACME SAS", RegistrationNumberType.VAT_ID, "FR12345678901", "FR", "DE");
    }

    protected LegalEntityAttestation attestation() {
        return attestation(UUID.randomUUID().toString(), "did:web:" + UUID.randomUUID());
    }

    @Nested
    class Save {
        @Test
        void shouldKeepTheGivenId() {
            var attestation = attestation("fixed-id", "did:web:a");

            var result = getStore().save(attestation);

            assertThat(result.succeeded()).isTrue();
            assertThat(result.getContent().id()).isEqualTo("fixed-id");
            assertThat(getStore().findById("fixed-id")).usingRecursiveComparison().isEqualTo(attestation);
        }

        @Test
        void shouldGenerateAnIdWhenNull() {
            var result = getStore().save(attestation(null, "did:web:a"));

            assertThat(result.succeeded()).isTrue();
            assertThat(result.getContent().id()).isNotBlank();
            assertThat(getStore().findById(result.getContent().id())).isNotNull();
        }

        @Test
        void shouldAcceptANullName() {
            var withoutName = new LegalEntityAttestation("n1", "did:web:a", null, RegistrationNumberType.LEI, "529900T8BM49AURSDO55", "FR", "FR");

            assertThat(getStore().save(withoutName).succeeded()).isTrue();
            assertThat(getStore().findById("n1").name()).isNull();
        }

        @Test
        void shouldFail_whenIdAlreadyExists() {
            getStore().save(attestation("same-id", "did:web:a"));

            var result = getStore().save(attestation("same-id", "did:web:b"));

            assertThat(result.failed()).isTrue();
            assertThat(result.reason()).isEqualTo(StoreFailure.Reason.ALREADY_EXISTS);
        }

        @Test
        void shouldFail_whenHolderAlreadyHasAnAttestation() {
            getStore().save(attestation("id-1", "did:web:same"));

            var result = getStore().save(attestation("id-2", "did:web:same"));

            assertThat(result.failed()).isTrue();
            assertThat(result.reason()).isEqualTo(StoreFailure.Reason.ALREADY_EXISTS);
        }
    }

    @Nested
    class FindById {
        @Test
        void shouldReturnNull_whenNotFound() {
            assertThat(getStore().findById("not-exist")).isNull();
        }
    }

    @Nested
    class Update {
        @Test
        void shouldUpdateAnExistingAttestation() {
            getStore().save(attestation("u1", "did:web:a"));
            var changed = new LegalEntityAttestation("u1", "did:web:a", "New name", RegistrationNumberType.EORI, "FR123", "BE", "BE");

            var result = getStore().update(changed);

            assertThat(result.succeeded()).isTrue();
            assertThat(getStore().findById("u1")).usingRecursiveComparison().isEqualTo(changed);
        }

        @Test
        void shouldReturnNotFound_whenMissing() {
            var result = getStore().update(attestation());

            assertThat(result.failed()).isTrue();
            assertThat(result.reason()).isEqualTo(StoreFailure.Reason.NOT_FOUND);
        }
    }

    @Nested
    class Query {
        @Test
        void shouldFilterByHolderId() {
            var first = attestation();
            var second = attestation();
            getStore().save(first);
            getStore().save(second);

            var spec = QuerySpec.Builder.newInstance().filter(new Criterion("holderId", "=", first.holderId())).build();

            assertThat(getStore().query(spec)).containsExactly(first);
        }

        @Test
        void shouldFilterByLegalAddressCountryCode() {
            getStore().save(new LegalEntityAttestation("q1", "did:web:fr", null, RegistrationNumberType.VAT_ID, "FR1", "FR", "FR"));
            getStore().save(new LegalEntityAttestation("q2", "did:web:de", null, RegistrationNumberType.VAT_ID, "DE1", "DE", "DE"));

            var spec = QuerySpec.Builder.newInstance().filter(new Criterion("legalAddressCountryCode", "=", "DE")).build();

            assertThat(getStore().query(spec)).extracting(LegalEntityAttestation::id).containsExactly("q2");
        }

        @Test
        void shouldSortAndPage() {
            getStore().save(new LegalEntityAttestation("p1", "did:web:c", null, RegistrationNumberType.VAT_ID, "1", "FR", "FR"));
            getStore().save(new LegalEntityAttestation("p2", "did:web:a", null, RegistrationNumberType.VAT_ID, "2", "FR", "FR"));
            getStore().save(new LegalEntityAttestation("p3", "did:web:b", null, RegistrationNumberType.VAT_ID, "3", "FR", "FR"));

            var spec = QuerySpec.Builder.newInstance().sortField("holderId").offset(1).limit(1).build();

            assertThat(getStore().query(spec)).extracting(LegalEntityAttestation::id).containsExactly("p3");
        }
    }

    @Nested
    class QuerySorting {
        private void saveThree() {
            getStore().save(new LegalEntityAttestation("s1", "did:web:c", "C", RegistrationNumberType.LEI, "1", "FR", "FR"));
            getStore().save(new LegalEntityAttestation("s2", "did:web:a", "A", RegistrationNumberType.LEI, "2", "FR", "FR"));
            getStore().save(new LegalEntityAttestation("s3", "did:web:b", "B", RegistrationNumberType.LEI, "3", "FR", "FR"));
        }

        @Test
        void shouldSortAscending() {
            saveThree();
            var spec = QuerySpec.Builder.newInstance().sortField("holderId").sortOrder(SortOrder.ASC).build();

            assertThat(getStore().query(spec)).extracting(LegalEntityAttestation::holderId)
                    .containsExactly("did:web:a", "did:web:b", "did:web:c");
        }

        @Test
        void shouldSortDescending() {
            saveThree();
            var spec = QuerySpec.Builder.newInstance().sortField("holderId").sortOrder(SortOrder.DESC).build();

            assertThat(getStore().query(spec)).extracting(LegalEntityAttestation::holderId)
                    .containsExactly("did:web:c", "did:web:b", "did:web:a");
        }
    }

    @Nested
    class DeleteById {
        @Test
        void shouldReturnNotFound_whenMissing() {
            var result = getStore().deleteById("missing");

            assertThat(result.failed()).isTrue();
            assertThat(result.reason()).isEqualTo(StoreFailure.Reason.NOT_FOUND);
        }

        @Test
        void shouldDeleteAndReturnTheAttestation() {
            var attestation = attestation();
            getStore().save(attestation);

            StoreResult<LegalEntityAttestation> result = getStore().deleteById(attestation.id());

            assertThat(result.succeeded()).isTrue();
            assertThat(result.getContent()).usingRecursiveComparison().isEqualTo(attestation);
            assertThat(getStore().findById(attestation.id())).isNull();
        }
    }
}
