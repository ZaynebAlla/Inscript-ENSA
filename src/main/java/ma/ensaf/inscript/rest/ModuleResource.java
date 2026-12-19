package ma.ensaf.inscript.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionService;

@Path("/modules")
@Produces(MediaType.APPLICATION_JSON)
public class ModuleResource {

    @Inject ModuleDao moduleDao;
    @Inject InscriptionService service;
    @Context UriInfo uri;

    @GET
    public List<ModuleDto> liste(@QueryParam("filiere") String filiere) {
        return (filiere == null || filiere.isBlank()
                ? moduleDao.findAll()
                : moduleDao.findByFiliere(filiere))
                .stream().map(ModuleDto::de).toList();
    }

    @GET @Path("{code}")
    public ModuleDto lire(@PathParam("code") String code) {
        Module m = moduleDao.findByCode(code);
        if (m == null)
            throw new NotFoundException(Response.status(404)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new Erreur("Module inconnu : " + code)).build());

        return ModuleDto.de(m);
    }

    @POST @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(NouveauModule m) {
        if (m == null || m.code() == null || !m.code().matches("[A-Z][0-9]{3}"))
            return erreur(400,"Une lettre majuscule et trois chiffres");

        if (m.intitule() == null || m.intitule().isBlank())
            return erreur(400,"L'intitulé est obligatoire");

        if (!"GI".equals(m.filiere()) && !"GM".equals(m.filiere()))
            return erreur(400,"Filière inconnue");

        if (m.semestre() == null || m.semestre() < 1 || m.semestre() > 10)
            return erreur(400,"Un nombre de 1 à 10");

        if (m.places() == null || m.places() < 0)
            return erreur(400,"Un nombre positif ou nul");

        if (moduleDao.findByCode(m.code()) != null)
            return erreur(409,"Ce code existe déjà");

        Module module = new Module(m.code(),m.intitule().strip(),
                m.filiere(),m.semestre(),m.places());

        moduleDao.save(module);

        return Response.created(uri.getAbsolutePathBuilder()
                        .path(m.code()).build())
                .entity(ModuleDto.de(module)).build();
    }

    @DELETE @Path("{code}")
    public Response supprimer(@PathParam("code") String code) {
        if (moduleDao.findByCode(code) == null)
            return erreur(404,"Module inconnu : " + code);

        if (!service.inscritsA(code).isEmpty())
            return erreur(409,code + " a des inscrits : suppression refusée");

        moduleDao.delete(code);
        return Response.noContent().build();
    }

    private Response erreur(int statut,String message) {
        return Response.status(statut)
                .entity(new Erreur(message)).build();
    }

    public record NouveauModule(String code,String intitule,
                                String filiere,Integer semestre,Integer places) {}
}
