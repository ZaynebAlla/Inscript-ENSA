package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

/**
 * Contrôleur du catalogue : une servlet, deux formes d'URL.
 *   /inscript/modules              la liste (paramètre facultatif ?filiere=GI)  -> vue modules.jsp
 *   /inscript/modules/M231         le détail d'un module                        -> vue module.jsp
 * La filière choisie est retenue dans un cookie (situation 3 du TP 1).
 */
@WebServlet({"/modules", "/modules/*"})
public class ModulesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();          // null pour /modules, "/M231" pour /modules/M231
        if (pathInfo == null || pathInfo.equals("/")) {
            lister(request, response);
        } else {
            detailler(pathInfo.substring(1), request, response);
        }
    }

    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String filiere = request.getParameter("filiere");
        if (filiere == null) {
            filiere = lireCookie(request, "derniereFiliere");
        } else if (filiere.equals("toutes")) {
            filiere = null;
            ecrireCookie(response, "derniereFiliere", "", 0);            // 0 : supprimer le cookie
        } else if (donnees.filiereExiste(filiere)) {
            ecrireCookie(response, "derniereFiliere", filiere, 30 * 24 * 3600);
        }
        if (filiere != null && !donnees.filiereExiste(filiere)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Filière inconnue : " + filiere);
            return;
        }
        List<Module> modules = filiere == null ? donnees.modules() : donnees.modulesDe(filiere);

        // "message" a pu être déposé par RechercheServlet : il reste dans la requête, la vue le lira
        request.setAttribute("titre", filiere == null ? "Catalogue des modules" : "Catalogue des modules " + filiere);
        request.setAttribute("filiere", filiere);
        request.setAttribute("modules", modules);
        request.getRequestDispatcher("/WEB-INF/vues/modules.jsp").forward(request, response);
    }

    private void detailler(String code, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        Module m = donnees.module(code);
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        request.setAttribute("titre", m.getCode() + " - " + m.getIntitule());
        request.setAttribute("module", m);
        request.getRequestDispatcher("/WEB-INF/vues/module.jsp").forward(request, response);
    }

    private static String lireCookie(HttpServletRequest request, String nom) {
        Cookie[] cookies = request.getCookies();          // null s'il n'y a aucun cookie
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals(nom)) {
                    return c.getValue();
                }
            }
        }
        return null;
    }

    private static void ecrireCookie(HttpServletResponse response, String nom, String valeur, int secondes) {
        Cookie cookie = new Cookie(nom, valeur);
        cookie.setMaxAge(secondes);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }
}
