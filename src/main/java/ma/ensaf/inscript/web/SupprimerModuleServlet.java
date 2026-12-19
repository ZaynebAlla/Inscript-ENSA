package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.service.InscriptionService;
import java.io.IOException;
@WebServlet("/admin/modules/supprimer")
public class SupprimerModuleServlet extends HttpServlet {
    @Inject private ModuleDao dao;@Inject private InscriptionService service;
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException {
        String code=req.getParameter("code");HttpSession s=req.getSession();
        if(code==null||dao.findByCode(code)==null)s.setAttribute("flash","Module inconnu");
        else if(!service.inscritsA(code).isEmpty())s.setAttribute("flash",code+" a des inscrits : suppression refusée");
        else {dao.delete(code);s.setAttribute("flash",code+" supprimé");}
        resp.sendRedirect(req.getContextPath()+"/admin/inscrits");
    }
}
