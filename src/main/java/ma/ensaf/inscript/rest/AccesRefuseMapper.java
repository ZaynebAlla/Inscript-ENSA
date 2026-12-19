package ma.ensaf.inscript.rest;
import jakarta.ejb.EJBAccessException;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
@Provider
public class AccesRefuseMapper implements ExceptionMapper<EJBAccessException> {
    public Response toResponse(EJBAccessException e) {
        return Response.status(403).type(MediaType.APPLICATION_JSON)
                .entity(new Erreur("Accès refusé : action réservée à un administrateur")).build();
    }
}
