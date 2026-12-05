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
import org.eclipse.edc.identityhub.api.Versions;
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
@Path(Versions.UNSTABLE + "/participants/{participantContextId}/attestation-legal-person")
public class LegalPersonAttestationApiController implements LegalPersonAttestationAdminApi {

    private final LegalPersonAttestationStore store;
    private final LegalPersonAttestationValidator validator;

    public LegalPersonAttestationApiController(LegalPersonAttestationStore store, LegalPersonAttestationValidator validator) {
        this.store = store;
        this.validator = validator;
    }

    @POST
    @Override
    public Response createLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, LegalPersonAttestationDto dto) {
        var attestation = validated(dto);
        var saved = from(store.save(attestation)).orElseThrow(exceptionMapper(LegalPersonAttestation.class));
        return Response.status(Response.Status.CREATED).entity(saved.id()).build();
    }

    @PUT
    @Override
    public void updateLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, LegalPersonAttestationDto dto) {
        var attestation = validated(dto);
        from(store.update(attestation)).orElseThrow(exceptionMapper(LegalPersonAttestation.class, attestation.id()));
    }

    @DELETE
    @Path("/{id}")
    @Override
    public void deleteLegalPersonAttestation(@PathParam("participantContextId") String participantContextId, @PathParam("id") String id) {
        from(store.deleteById(id)).orElseThrow(exceptionMapper(LegalPersonAttestation.class, id));
    }

    @POST
    @Path("/request")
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
