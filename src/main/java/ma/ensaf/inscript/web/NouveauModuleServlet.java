package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

/** Contrôleur de création d'un module (administrateur). Les erreurs sont affichées champ par champ. */
@WebServlet("/admin/modules/nouveau")
public class NouveauModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        afficher(request, response, Map.of());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String code = request.getParameter("code");
        String intitule = request.getParameter("intitule");
        String filiere = request.getParameter("filiere");
        Map<String, String> erreurs = new LinkedHashMap<>();

        if (code == null || !code.matches("[A-Z][0-9]{3}")) {
            erreurs.put("code", "Une lettre majuscule et trois chiffres (ex. M231)");
        } else if (donnees.module(code) != null) {
            erreurs.put("code", "Ce code existe déjà");
        }
        if (intitule == null || intitule.isBlank()) {
            erreurs.put("intitule", "L'intitulé est obligatoire");
        }
        if (!donnees.filiereExiste(filiere)) {
            erreurs.put("filiere", "Filière inconnue");
        }
        Integer semestre = entier(request.getParameter("semestre"));
        if (semestre == null || semestre < 1 || semestre > 10) {
            erreurs.put("semestre", "Un nombre de 1 à 10");
        }
        Integer places = entier(request.getParameter("places"));
        if (places == null || places < 0) {
            erreurs.put("places", "Un nombre positif ou nul");
        }
        if (!erreurs.isEmpty()) {
            afficher(request, response, erreurs);          // même requête : les valeurs saisies sont encore là
            return;
        }
        donnees.ajouterModule(new Module(code, intitule.strip(), filiere, semestre, places));
        response.sendRedirect(request.getContextPath() + "/modules/" + code);
    }

    /** Affiche le formulaire (vue formulaire-module.jsp) ; les valeurs saisies sont relues par la vue dans ${param}. */
    private void afficher(HttpServletRequest request, HttpServletResponse response, Map<String, String> erreurs)
            throws ServletException, IOException {
        request.setAttribute("titre", "Nouveau module");
        request.setAttribute("erreurs", erreurs);
        request.getRequestDispatcher("/WEB-INF/vues/formulaire-module.jsp").forward(request, response);
    }

    private static Integer entier(String texte) {
        try {
            return Integer.valueOf(texte.strip());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
