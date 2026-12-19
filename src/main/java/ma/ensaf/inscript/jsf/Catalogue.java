package ma.ensaf.inscript.jsf;

import jakarta.inject.*;
import jakarta.faces.view.ViewScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.application.FacesMessage;
import jakarta.security.enterprise.SecurityContext;
import java.io.Serializable;
import java.util.List;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.*;

@Named @ViewScoped
public class Catalogue implements Serializable {

    private int semestre = 3;

    @Inject ModuleDao dao;
    @Inject InscriptionService service;
    @Inject SecurityContext securite;

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public List<Module> getModules() {
        var e = service.etudiant(securite.getCallerPrincipal().getName());
        return dao.findByFiliere(e.getFiliere()).stream()
                .filter(m -> m.getSemestre() == semestre).toList();
    }

    public void inscrire(String code) {
        try {
            service.inscrire(securite.getCallerPrincipal().getName(),code);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Inscription enregistrée : " + code));
        } catch (InscriptionException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Inscription refusée : " + e.getMessage(),null));
        }
    }
}
