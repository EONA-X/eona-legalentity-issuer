package org.eonax.edc.legalperson.api;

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
import org.eclipse.edc.spi.query.QuerySpec;
import org.eonax.edc.legalperson.spi.LegalPersonAttestation;
import org.eonax.edc.legalperson.spi.LegalPersonAttestationStore;
import org.eonax.edc.legalperson.spi.RegistrationNumberType;

import java.util.Collection;
import java.util.Map;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.eclipse.edc.spi.result.ServiceResult.from;
import static org.eclipse.edc.web.spi.exception.ServiceResultHandler.exceptionMapper;

@Consumes(APPLICATION_JSON)
@Produces(APPLICATION_JSON)
@Path(ApiVersion.PATH + "/participants/{participantContextId}/attestation-legal-person")
public class LegalPersonAttestationApiController implements LegalPersonAttestationAdminApi {

    // The identity hub API authorization rejects (403) an endpoint that declares no required scope.
    public static final String WRITE_SCOPE = "issuer-admin-api:attestation-legal-person:write";
    public static final String READ_SCOPE = "issuer-admin-api:attestation-legal-person:read";

    private final LegalPersonAttestationStore store;
    private final LegalPersonAttestationValidator validator;

    public LegalPersonAttestationApiController(LegalPersonAttestationStore store, LegalPersonAttestationValidator validator) {
        this.store = store;
        this.validator = validator;
    }

    @POST
    @RequiredScope(WRITE_SCOPE)
    @Override
    public Response createLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, LegalPersonAttestationDto dto) {
        var attestation = validated(dto);
        var saved = from(store.save(attestation)).orElseThrow(exceptionMapper(LegalPersonAttestation.class));
        return Response.status(Response.Status.CREATED).entity(saved.id()).build();
    }

    @PUT
    @RequiredScope(WRITE_SCOPE)
    @Override
    public void updateLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, LegalPersonAttestationDto dto) {
        var attestation = validated(dto);
        from(store.update(attestation)).orElseThrow(exceptionMapper(LegalPersonAttestation.class, attestation.id()));
    }

    @DELETE
    @Path("/{id}")
    @RequiredScope(WRITE_SCOPE)
    @Override
    public void deleteLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, @PathParam("id") String id) {
        from(store.deleteById(id)).orElseThrow(exceptionMapper(LegalPersonAttestation.class, id));
    }

    @POST
    @Path("/request")
    @RequiredScope(READ_SCOPE)
    @Override
    public Collection<LegalPersonAttestation> queryLegalPersonAttestations(@PathParam("participantContextId") String participantContextId, QuerySpec querySpec) {
        var spec = querySpec == null ? QuerySpec.Builder.newInstance().build() : querySpec;
        return store.query(spec).toList();
    }

    private LegalPersonAttestation validated(LegalPersonAttestationDto dto) {
        if (dto == null) {
            throw badRequest(java.util.List.of("request body is required"));
        }
        var errors = validator.validate(dto);
        if (!errors.isEmpty()) {
            throw badRequest(errors);
        }
        return new LegalPersonAttestation(
                dto.id(),
                dto.holderId(),
                dto.name(),
                RegistrationNumberType.parse(dto.registrationNumberType()),
                dto.registrationNumberValue(),
                dto.legalAddressCountryCode(),
                dto.headquartersAddressCountryCode());
    }

    private BadRequestException badRequest(java.util.List<String> errors) {
        return new BadRequestException(Response.status(Response.Status.BAD_REQUEST)
                .type(APPLICATION_JSON)
                .entity(Map.of("errors", errors))
                .build());
    }
}
