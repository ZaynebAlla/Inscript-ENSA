package ma.ensaf.inscript.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.OptimisticLockException;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Inscription;
import java.time.LocalDate;
import java.util.List;

/** Chaque appel public a une transaction EJB (REQUIRED) ; une exception met rollback=true. */
@Stateless
public class InscriptionService {
    @PersistenceContext(unitName="inscript") private EntityManager em;

    public Etudiant etudiant(String cne) {
        if(cne==null)return null;
        return em.createQuery("SELECT e FROM Etudiant e WHERE e.cne=:cne",Etudiant.class)
                .setParameter("cne",cne).getResultStream().findFirst().orElse(null);
    }
    public List<Inscription> inscriptionsDe(String cne) {
        return em.createQuery("SELECT i FROM Inscription i JOIN FETCH i.module WHERE i.etudiant.cne=:cne ORDER BY i.module.code",Inscription.class)
                .setParameter("cne",cne).getResultList();
    }
    public List<Inscription> inscritsA(String code) {
        return em.createQuery("SELECT i FROM Inscription i JOIN FETCH i.etudiant WHERE i.module.code=:code ORDER BY i.etudiant.nom",Inscription.class)
                .setParameter("code",code).getResultList();
    }
    public void inscrire(String cne,String code) {
        Etudiant e=etudiant(cne);
        Module m=code==null?null:em.find(Module.class,code);
        if(e==null || m==null)throw new InscriptionException("Étudiant ou module inconnu");
        if(dejaInscrit(e,m))throw new InscriptionException("Déjà inscrit(e) à "+code); // R2
        try {
            ajouter(e,m);
            em.flush(); // Détecte le conflit avant le retour au client.
        } catch (OptimisticLockException ex) {
            throw new InscriptionException(code+" vient d’être modifié par une autre inscription : réessayez");
        }
    }
    public int inscrireAuSemestre(String cne,int semestre) {
        Etudiant e=etudiant(cne);
        if(e==null)throw new InscriptionException("Étudiant inconnu");
        List<Module> modules=em.createQuery("SELECT m FROM Module m WHERE m.filiere=:f AND m.semestre=:s ORDER BY m.code",Module.class)
                .setParameter("f",e.getFiliere()).setParameter("s",semestre).getResultList();
        int n=0;
        for(Module m:modules) {
            if(dejaInscrit(e,m))continue;
            ajouter(e,m);
            n++;
        }
        em.flush(); // R4 : rollback intégral si une exception a lieu.
        return n;
    }
    // R5 : la désinscription est réservée à l'administration.
    @jakarta.annotation.security.RolesAllowed("admin")
    public boolean desinscrire(String cne, String code) {
        var inscriptions = em.createQuery("SELECT i FROM Inscription i WHERE i.etudiant.cne=:cne AND i.module.code=:code",Inscription.class)
                .setParameter("cne",cne).setParameter("code",code).getResultList();
        if (inscriptions.isEmpty()) return false;
        Inscription i = inscriptions.getFirst();
        Module m = i.getModule();
        em.remove(i);
        m.setPlaces(m.getPlaces()+1);
        em.flush();
        return true;
    }
    private boolean dejaInscrit(Etudiant e,Module m) {
        return em.createQuery("SELECT COUNT(i) FROM Inscription i WHERE i.etudiant.id=:e AND i.module.code=:m",Long.class)
                .setParameter("e",e.getId()).setParameter("m",m.getCode()).getSingleResult()>0;
    }
    private void ajouter(Etudiant e,Module m) {
        if(!m.getFiliere().equals(e.getFiliere())) // R1
            throw new InscriptionException(m.getCode()+" n'est pas un module de la filière "+e.getFiliere());
        if(m.isComplet()) // R3
            throw new InscriptionException(m.getCode()+" est complet");
        em.persist(new Inscription(e,m,LocalDate.now()));
        m.setPlaces(m.getPlaces()-1); // @Version protège la dernière place sans synchronized.
    }
}
