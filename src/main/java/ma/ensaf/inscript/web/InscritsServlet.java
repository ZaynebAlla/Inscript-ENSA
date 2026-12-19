package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/**
 * Contrôleur de l'administration (protégé par AdminFilter) -> vue inscrits.jsp.
 *   /admin/inscrits              un tableau de bord : inscrits par module, mode maintenance
 *   /admin/inscrits?code=M231    la liste des inscrits à un module
 */
@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String code = request.getParameter("code");
        if (code == null) {
            // une ligne par module : { module, inscrits (le nombre) }
            List<Map<String, Object>> lignes = new ArrayList<>();
            for (Module m : donnees.modules()) {
                lignes.add(Map.of("module", m, "inscrits", donnees.inscritsA(m.getCode()).size()));
            }
            request.setAttribute("titre", "Administration");
            DossierServlet.deposerFlash(request, request.getSession());   // message de suppression
            request.setAttribute("lignes", lignes);
            request.setAttribute("maintenance", Boolean.TRUE.equals(getServletContext().getAttribute("maintenance")));
        } else {
            Module m = donnees.module(code);
            if (m == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
                return;
            }
            List<Etudiant> inscrits = donnees.inscritsA(code);
            request.setAttribute("titre", "Inscrits à " + m.getCode() + " (" + inscrits.size() + ")");
            request.setAttribute("module", m);
            request.setAttribute("inscrits", inscrits);
        }
        request.getRequestDispatcher("/WEB-INF/vues/inscrits.jsp").forward(request, response);
    }
}
