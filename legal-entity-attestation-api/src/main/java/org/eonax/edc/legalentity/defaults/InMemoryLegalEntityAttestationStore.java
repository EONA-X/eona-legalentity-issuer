package org.eonax.edc.legalentity.defaults;

import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.query.SortOrder;
import org.eclipse.edc.spi.result.StoreResult;
import org.eonax.edc.legalentity.spi.LegalEntityAttestation;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;

import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Default, non persistent store.
 */
public class InMemoryLegalEntityAttestationStore implements LegalEntityAttestationStore {

    private final Map<String, LegalEntityAttestation> attestations = new ConcurrentHashMap<>();
    private final CriterionOperatorRegistry criterionOperatorRegistry;

    public InMemoryLegalEntityAttestationStore(CriterionOperatorRegistry criterionOperatorRegistry) {
        this.criterionOperatorRegistry = criterionOperatorRegistry;
    }

    @Override
    public Stream<LegalEntityAttestation> query(QuerySpec querySpec) {
        Predicate<LegalEntityAttestation> filter = querySpec.getFilterExpression().stream()
                .map(criterionOperatorRegistry::<LegalEntityAttestation>toPredicate)
                .reduce(Predicate::and)
                .orElse(a -> true);
        var stream = attestations.values().stream().filter(filter);
        if (querySpec.getSortField() != null) {
            stream = stream.sorted(comparator(querySpec));
        }
        return stream.skip(querySpec.getOffset()).limit(querySpec.getLimit());
    }

    private Comparator<LegalEntityAttestation> comparator(QuerySpec querySpec) {
        var field = querySpec.getSortField();
        Comparator<LegalEntityAttestation> comparator = Comparator.comparing(
                a -> (Comparable) value(a, field), Comparator.nullsFirst(Comparator.naturalOrder()));
        return querySpec.getSortOrder() == SortOrder.DESC ? comparator.reversed() : comparator;
    }

    private Object value(LegalEntityAttestation attestation, String field) {
        try {
            var accessor = LegalEntityAttestation.class.getMethod(field);
            return accessor.invoke(attestation);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Unknown sort field: " + field, e);
        }
    }

    @Override
    public LegalEntityAttestation findById(String id) {
        return attestations.get(id);
    }

    @Override
    public synchronized StoreResult<LegalEntityAttestation> save(LegalEntityAttestation attestation) {
        var toSave = attestation.id() == null ? attestation.withId(UUID.randomUUID().toString()) : attestation;
        var holderTaken = attestations.values().stream().anyMatch(a -> a.holderId().equals(toSave.holderId()));
        if (attestations.containsKey(toSave.id()) || holderTaken) {
            return StoreResult.alreadyExists(ATTESTATION_ALREADY_EXISTS);
        }
        attestations.put(toSave.id(), toSave);
        return StoreResult.success(toSave);
    }

    @Override
    public synchronized StoreResult<Void> update(LegalEntityAttestation attestation) {
        if (!attestations.containsKey(attestation.id())) {
            return StoreResult.notFound(ATTESTATION_NOT_FOUND.formatted(attestation.id()));
        }
        var holderTaken = attestations.values().stream()
                .anyMatch(a -> a.holderId().equals(attestation.holderId()) && !a.id().equals(attestation.id()));
        if (holderTaken) {
            return StoreResult.alreadyExists(ATTESTATION_ALREADY_EXISTS);
        }
        attestations.put(attestation.id(), attestation);
        return StoreResult.success();
    }

    @Override
    public synchronized StoreResult<LegalEntityAttestation> deleteById(String id) {
        var removed = attestations.remove(id);
        return removed == null ? StoreResult.notFound(ATTESTATION_NOT_FOUND.formatted(id)) : StoreResult.success(removed);
    }
}
