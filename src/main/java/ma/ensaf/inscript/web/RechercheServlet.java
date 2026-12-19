package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {
    @Inject private ModuleDao dao;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        String q=req.getParameter("q");
        if(q==null||q.isBlank()) {resp.sendRedirect(req.getContextPath()+"/modules");return;}
        String motif=q.strip().toLowerCase(java.util.Locale.ROOT);
        List<Module> liste=dao.findAll().stream().filter(m->m.getCode().toLowerCase().contains(motif)
                 ||m.getIntitule().toLowerCase().contains(motif)).toList();
        if(liste.size()==1){req.getRequestDispatcher("/modules/"+liste.get(0).getCode()).forward(req,resp);return;}
        if(liste.isEmpty()){req.setAttribute("message","Aucun module ne correspond à « "+q+" »");
            req.getRequestDispatcher("/modules").forward(req,resp);return;}
        req.setAttribute("titre","Résultats de recherche");req.setAttribute("modules",liste);
        req.setAttribute("q",q);
        req.getRequestDispatcher("/WEB-INF/vues/resultats.jsp").forward(req,resp);
    }
}
