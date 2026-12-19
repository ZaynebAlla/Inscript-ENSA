package ma.ensaf.inscript.rest;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import ma.ensaf.inscript.service.InscriptionException;
@Provider
public class InscriptionExceptionMapper implements ExceptionMapper<InscriptionException> {
    public Response toResponse(InscriptionException e) {
        return Response.status(409).type(MediaType.APPLICATION_JSON).entity(new Erreur(e.getMessage())).build();
    }
}
