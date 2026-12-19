package ma.ensaf.inscript.rest;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import ma.ensaf.inscript.service.InscriptionService;
@Path("/inscriptions")
@Produces(MediaType.APPLICATION_JSON)
public class InscriptionResource {
    @Inject InscriptionService service;
    @Context SecurityContext securite;
    @POST @Consumes(MediaType.APPLICATION_JSON)
    public Response inscrire(DemandeInscription demande) {
        // R6 : l'étudiant ne peut agir que pour lui-même.
        if (demande == null || securite.getUserPrincipal() == null ||
                !securite.isUserInRole("etudiant") || !securite.getUserPrincipal().getName().equals(demande.cne()))
            return Response.status(403).entity(new Erreur("Accès refusé")).build();
        service.inscrire(demande.cne(),demande.code());
        return Response.status(201).entity(demande).build();
    }
    @DELETE @Path("{cne}/{code}")
    public Response supprimer(@PathParam("cne") String cne,@PathParam("code") String code) {
        if (!service.desinscrire(cne,code))
            return Response.status(404).entity(new Erreur("Aucune inscription de " + cne + " à " + code)).build();
        return Response.noContent().build();
    }
}
