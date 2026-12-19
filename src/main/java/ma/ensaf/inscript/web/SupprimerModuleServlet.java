package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;

/**
 * Suppression d'un module (administrateur, protégé par AdminFilter). POST seulement :
 * une suppression ne doit jamais se déclencher par un simple lien. Se termine par une redirection.
 * Un module qui a des inscrits ne se supprime pas.
 */
@WebServlet("/admin/modules/supprimer")
public class SupprimerModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String code = request.getParameter("code");
        if (donnees.module(code) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        String message;
        if (!donnees.inscritsA(code).isEmpty()) {
            message = code + " a des inscrits : suppression refusée";
        } else {
            donnees.supprimerModule(code);
            message = code + " supprimé";
        }
        request.getSession().setAttribute("flash", message);      // affiché une fois par /admin/inscrits
        response.sendRedirect(request.getContextPath() + "/admin/inscrits");
    }
}
