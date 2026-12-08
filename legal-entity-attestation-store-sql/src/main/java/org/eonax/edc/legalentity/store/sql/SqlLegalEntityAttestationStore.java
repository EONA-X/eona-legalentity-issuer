package org.eonax.edc.legalentity.store.sql;

import org.eclipse.edc.spi.persistence.EdcPersistenceException;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.result.StoreResult;
import org.eclipse.edc.spi.types.TypeManager;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.sql.store.AbstractSqlStore;
import org.eclipse.edc.transaction.datasource.spi.DataSourceRegistry;
import org.eclipse.edc.transaction.spi.TransactionContext;
import org.eonax.edc.legalentity.spi.LegalEntityAttestation;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.RegistrationNumberType;
import org.eonax.edc.legalentity.store.sql.schema.LegalEntityAttestationStatements;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import static java.lang.String.format;

/**
 * SQL store. A unique violation (SQLSTATE 23505, on the id or on the holder id) is reported as ALREADY_EXISTS.
 */
public class SqlLegalEntityAttestationStore extends AbstractSqlStore implements LegalEntityAttestationStore {

    private static final String UNIQUE_VIOLATION = "23505";

    private final LegalEntityAttestationStatements statements;

    public SqlLegalEntityAttestationStore(DataSourceRegistry dataSourceRegistry, String dataSourceName,
                                          TransactionContext transactionContext, LegalEntityAttestationStatements statements,
                                          TypeManager typeManager, QueryExecutor queryExecutor) {
        super(dataSourceRegistry, dataSourceName, transactionContext, typeManager.getMapper(), queryExecutor);
        this.statements = statements;
    }

    @Override
    public Stream<LegalEntityAttestation> query(QuerySpec spec) {
        Objects.requireNonNull(spec);
        return transactionContext.execute(() -> {
            try {
                var queryStmt = statements.createQuery(spec);
                return queryExecutor.query(getConnection(), true, this::mapResultSet, queryStmt.getQueryAsString(), queryStmt.getParameters());
            } catch (SQLException exception) {
                throw new EdcPersistenceException(exception);
            }
        });
    }

    @Override
    public LegalEntityAttestation findById(String id) {
        Objects.requireNonNull(id);
        return transactionContext.execute(() -> {
            try (var connection = getConnection()) {
                return findById(connection, id);
            } catch (Exception exception) {
                throw new EdcPersistenceException(exception);
            }
        });
    }

    @Override
    public StoreResult<LegalEntityAttestation> save(LegalEntityAttestation attestation) {
        var toSave = attestation.id() == null ? attestation.withId(UUID.randomUUID().toString()) : attestation;
        return transactionContext.execute(() -> {
            try (var connection = getConnection()) {
                queryExecutor.execute(connection, statements.getInsertTemplate(), toSave.id(), toSave.holderId(), toSave.name(),
                        toSave.registrationNumberType().name(), toSave.registrationNumberValue(),
                        toSave.legalAddressCountryCode(), toSave.headquartersAddressCountryCode());
                return StoreResult.success(toSave);
            } catch (Exception e) {
                if (isUniqueViolation(e)) {
                    return StoreResult.alreadyExists(ATTESTATION_ALREADY_EXISTS);
                }
                throw new EdcPersistenceException(e.getMessage(), e);
            }
        });
    }

    @Override
    public StoreResult<Void> update(LegalEntityAttestation attestation) {
        return transactionContext.execute(() -> {
            try (var connection = getConnection()) {
                if (!existsById(connection, attestation.id())) {
                    return StoreResult.notFound(format(ATTESTATION_NOT_FOUND, attestation.id()));
                }
                queryExecutor.execute(connection, statements.getUpdateTemplate(), attestation.id(), attestation.holderId(), attestation.name(),
                        attestation.registrationNumberType().name(), attestation.registrationNumberValue(),
                        attestation.legalAddressCountryCode(), attestation.headquartersAddressCountryCode(), attestation.id());
                return StoreResult.success();
            } catch (Exception e) {
                if (isUniqueViolation(e)) {
                    return StoreResult.alreadyExists(ATTESTATION_ALREADY_EXISTS);
                }
                throw new EdcPersistenceException(e.getMessage(), e);
            }
        });
    }

    @Override
    public StoreResult<LegalEntityAttestation> deleteById(String id) {
        Objects.requireNonNull(id);
        return transactionContext.execute(() -> {
            try (var connection = getConnection()) {
                var entity = findById(connection, id);
                if (entity == null) {
                    return StoreResult.notFound(format(ATTESTATION_NOT_FOUND, id));
                }
                queryExecutor.execute(connection, statements.getDeleteByIdTemplate(), id);
                return StoreResult.success(entity);
            } catch (Exception e) {
                throw new EdcPersistenceException(e.getMessage(), e);
            }
        });
    }

    private LegalEntityAttestation mapResultSet(ResultSet resultSet) throws SQLException {
        return new LegalEntityAttestation(
                resultSet.getString(statements.getIdColumn()),
                resultSet.getString(statements.getHolderIdColumn()),
                resultSet.getString(statements.getNameColumn()),
                RegistrationNumberType.parse(resultSet.getString(statements.getRegistrationNumberTypeColumn())),
                resultSet.getString(statements.getRegistrationNumberValueColumn()),
                resultSet.getString(statements.getLegalAddressCountryCodeColumn()),
                resultSet.getString(statements.getHeadquartersAddressCountryCodeColumn()));
    }

    private LegalEntityAttestation findById(Connection connection, String id) {
        return queryExecutor.single(connection, false, this::mapResultSet, statements.getFindByTemplate(), id);
    }

    private boolean existsById(Connection connection, String id) {
        try (var stream = queryExecutor.query(connection, false, resultSet -> resultSet.getLong(1), statements.getCountTemplate(), id)) {
            return stream.findFirst().orElse(0L) > 0;
        }
    }

    private boolean isUniqueViolation(Throwable error) {
        for (var cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && UNIQUE_VIOLATION.equals(sql.getSQLState())) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }
}
