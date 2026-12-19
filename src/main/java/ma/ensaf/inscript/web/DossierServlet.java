package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/** Contrôleur du dossier de l'étudiant connecté (protégé par AuthFilter) -> vue dossier.jsp. */
@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        Etudiant etudiant = donnees.etudiant((String) session.getAttribute("cne"));
        List<Module> inscriptions = donnees.inscriptionsDe(etudiant.getCne());
        List<?> panier = (List<?>) session.getAttribute("panier");

        request.setAttribute("titre", "Dossier de " + etudiant.getPrenom() + " " + etudiant.getNom());
        deposerFlash(request, session);
        request.setAttribute("etudiant", etudiant);
        request.setAttribute("inscriptions", inscriptions);
        request.setAttribute("taillePanier", panier == null ? 0 : panier.size());
        request.setAttribute("connectes", getServletContext().getAttribute("connectes"));
        request.getRequestDispatcher("/WEB-INF/vues/dossier.jsp").forward(request, response);
    }

    /**
     * Un message « flash » : déposé dans la session avant une redirection, il passe dans un
     * attribut de requête pour la vue, puis est effacé de la session (affiché une seule fois).
     */
    static void deposerFlash(HttpServletRequest request, HttpSession session) {
        String message = (String) session.getAttribute("flash");
        if (message != null) {
            request.setAttribute("flash", message);
            session.removeAttribute("flash");
        }
    }
}
