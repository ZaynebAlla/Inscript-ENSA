package ma.ensaf.inscript.rest;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import ma.ensaf.inscript.service.InscriptionService;
@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
public class EtudiantResource {
    @Inject InscriptionService service;
    @Context SecurityContext securite;
    @GET @Path("{cne}/inscriptions")
    public Response inscriptions(@PathParam("cne") String cne) {
        // R6 : seul le titulaire ou l'administrateur peut lire le dossier.
        if (!securite.isUserInRole("admin") && (securite.getUserPrincipal() == null ||
                !cne.equals(securite.getUserPrincipal().getName())))
            return Response.status(403).entity(new Erreur("Accès refusé")).build();
        if (service.etudiant(cne) == null)
            return Response.status(404).entity(new Erreur("Étudiant inconnu : " + cne)).build();
        List<InscriptionDto> inscriptions = service.inscriptionsDe(cne).stream().map(InscriptionDto::de).toList();
        return Response.ok(inscriptions).build();
    }
}
