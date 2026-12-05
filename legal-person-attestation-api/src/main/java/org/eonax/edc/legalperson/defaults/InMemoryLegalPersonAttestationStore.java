package org.eonax.edc.legalperson.defaults;

import org.eclipse.edc.spi.query.CriterionOperatorRegistry;
import org.eclipse.edc.spi.query.QueryResolver;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.StoreResult;
import org.eclipse.edc.store.ReflectionBasedQueryResolver;
import org.eonax.edc.legalperson.spi.LegalPersonAttestation;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Default, non persistent store.
 */
public class InMemoryLegalPersonAttestationStore implements LegalPersonAttestationStore {

    private final Map<String, LegalPersonAttestation> attestations = new ConcurrentHashMap<>();
    private final QueryResolver<LegalPersonAttestation> queryResolver;

    public InMemoryLegalPersonAttestationStore(CriterionOperatorRegistry criterionOperatorRegistry) {
        queryResolver = new ReflectionBasedQueryResolver<>(LegalPersonAttestation.class, criterionOperatorRegistry);
    }

    @Override
    public Stream<LegalPersonAttestation> query(QuerySpec querySpec) {
        return queryResolver.query(attestations.values().stream(), querySpec);
    }

    @Override
    public LegalPersonAttestation findById(String id) {
        return attestations.get(id);
    }

    @Override
    public synchronized StoreResult<LegalPersonAttestation> save(LegalPersonAttestation attestation) {
        var toSave = attestation.id() == null ? attestation.withId(UUID.randomUUID().toString()) : attestation;
        var holderTaken = attestations.values().stream().anyMatch(a -> a.holderId().equals(toSave.holderId()));
        if (attestations.containsKey(toSave.id()) || holderTaken) {
            return StoreResult.alreadyExists(ATTESTATION_ALREADY_EXISTS);
        }
        attestations.put(toSave.id(), toSave);
        return StoreResult.success(toSave);
    }

    @Override
    public synchronized StoreResult<Void> update(LegalPersonAttestation attestation) {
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
    public synchronized StoreResult<LegalPersonAttestation> deleteById(String id) {
        var removed = attestations.remove(id);
        return removed == null ? StoreResult.notFound(ATTESTATION_NOT_FOUND.formatted(id)) : StoreResult.success(removed);
    }
}
