package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import ma.ensaf.inscript.service.InscriptionService;
@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {
    @Inject private InscriptionService service;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        HttpSession session=req.getSession(false);String cne=(String)session.getAttribute("cne");
        req.setAttribute("titre","Mon dossier");req.setAttribute("etudiant",service.etudiant(cne));
        req.setAttribute("inscriptions",service.inscriptionsDe(cne));
        Object flash=session.getAttribute("flash");session.removeAttribute("flash");req.setAttribute("flash",flash);
        Object panier=session.getAttribute("panier");req.setAttribute("taillePanier",panier instanceof List<?> l?l.size():0);
        AtomicInteger connectes=(AtomicInteger)getServletContext().getAttribute("connectes");
        req.setAttribute("connectes",connectes==null?0:connectes.get());
        req.getRequestDispatcher("/WEB-INF/vues/dossier.jsp").forward(req,resp);
    }
}
