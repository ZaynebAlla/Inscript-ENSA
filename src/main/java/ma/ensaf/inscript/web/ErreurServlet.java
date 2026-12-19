package ma.ensaf.inscript.web;
import jakarta.json.Json;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Les refus produits par le conteneur sont également en JSON pour l'API. */
@WebServlet("/erreur")
public class ErreurServlet extends HttpServlet {
    @Override protected void service(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        Integer statut = (Integer) req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        String adresse = (String) req.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        if (statut == null) statut = 404;
        resp.setStatus(statut);
        String message = statut == 401 ? "Authentification requise" : "Accès refusé";
        if (adresse != null && adresse.startsWith(req.getContextPath()+"/api/")) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().print(Json.createObjectBuilder().add("erreur",message).build());
        } else {
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().print(message);
        }
    }
}
