package org.eonax.edc.legalentity.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import org.eclipse.edc.api.auth.spi.RequiredScope;
import org.eclipse.edc.issuerservice.spi.holder.HolderService;
import org.eclipse.edc.issuerservice.spi.holder.model.Holder;
import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eonax.edc.legalentity.spi.LegalEntityAttestation;
import org.eonax.edc.legalentity.spi.LegalEntityAttestationStore;
import org.eonax.edc.legalentity.spi.RegistrationNumberType;

import java.util.Collection;
import java.util.Map;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.eclipse.edc.spi.result.ServiceResult.from;
import static org.eclipse.edc.web.spi.exception.ServiceResultHandler.exceptionMapper;

@Consumes(APPLICATION_JSON)
@Produces(APPLICATION_JSON)
@Path(ApiVersion.PATH + "/participants/{participantContextId}/attestation-legal-entity")
public class LegalEntityAttestationApiController implements LegalEntityAttestationAdminApi {

    // The identity hub API authorization rejects (403) an endpoint that declares no required scope.
    public static final String WRITE_SCOPE = "issuer-admin-api:attestation-legal-entity:write";
    public static final String READ_SCOPE = "issuer-admin-api:attestation-legal-entity:read";

    private final LegalEntityAttestationStore store;
    private final LegalEntityAttestationValidator validator;
    private final HolderService holderService;

    public LegalEntityAttestationApiController(LegalEntityAttestationStore store, LegalEntityAttestationValidator validator, HolderService holderService) {
        this.store = store;
        this.holderService = holderService;
        this.validator = validator;
    }

    @POST
    @RequiredScope(WRITE_SCOPE)
    @Override
    public Response createLegalEntityAttestation(@PathParam("participantContextId") String participantContextId, LegalEntityAttestationDto dto) {
        var attestation = validated(participantContextId, dto);
        var saved = from(store.save(attestation)).orElseThrow(exceptionMapper(LegalEntityAttestation.class));
        return Response.status(Response.Status.CREATED).entity(saved.id()).build();
    }

    @PUT
    @RequiredScope(WRITE_SCOPE)
    @Override
    public void updateLegalEntityAttestation(@PathParam("participantContextId") String participantContextId, LegalEntityAttestationDto dto) {
        var attestation = validated(participantContextId, dto);
        from(store.update(attestation)).orElseThrow(exceptionMapper(LegalEntityAttestation.class, attestation.id()));
    }

    @DELETE
    @Path("/{id}")
    @RequiredScope(WRITE_SCOPE)
    @Override
    public void deleteLegalEntityAttestation(@PathParam("participantContextId") String participantContextId, @PathParam("id") String id) {
        from(store.deleteById(id)).orElseThrow(exceptionMapper(LegalEntityAttestation.class, id));
    }

    @POST
    @Path("/request")
    @RequiredScope(READ_SCOPE)
    @Override
    public Collection<LegalEntityAttestation> queryLegalEntityAttestations(@PathParam("participantContextId") String participantContextId, QuerySpec querySpec) {
        var spec = querySpec == null ? QuerySpec.Builder.newInstance().build() : querySpec;
        return store.query(spec).toList();
    }

    private LegalEntityAttestation validated(String participantContextId, LegalEntityAttestationDto dto) {
        if (dto == null) {
            throw badRequest(java.util.List.of("request body is required"));
        }
        var errors = validator.validate(dto);
        if (!errors.isEmpty()) {
            throw badRequest(errors);
        }
        checkHolder(participantContextId, dto);
        return new LegalEntityAttestation(
                dto.id(),
                dto.holderId(),
                dto.name(),
                RegistrationNumberType.parse(dto.registrationNumberType()),
                dto.registrationNumberValue(),
                dto.legalAddressCountryCode(),
                dto.headquartersAddressCountryCode());
    }

    private void checkHolder(String participantContextId, LegalEntityAttestationDto dto) {
        var query = QuerySpec.Builder.newInstance()
                .filter(new Criterion("holderId", "=", dto.holderId()))
                .filter(new Criterion("participantContextId", "=", participantContextId))
                .build();
        var holders = holderService.queryHolders(query).orElseThrow(exceptionMapper(Holder.class, dto.holderId()));
        var holder = holders.stream().findFirst().orElseThrow(() -> badRequest(java.util.List.of(
                "holder '%s' not found in participant context '%s'".formatted(dto.holderId(), participantContextId))));
        if (dto.did() != null && !dto.did().isBlank() && !dto.did().equals(holder.getDid())) {
            throw badRequest(java.util.List.of("did '%s' does not match the DID '%s' of holder '%s'"
                    .formatted(dto.did(), holder.getDid(), dto.holderId())));
        }
    }

    private BadRequestException badRequest(java.util.List<String> errors) {
        return new BadRequestException(Response.status(Response.Status.BAD_REQUEST)
                .type(APPLICATION_JSON)
                .entity(Map.of("errors", errors))
                .build());
    }
}
