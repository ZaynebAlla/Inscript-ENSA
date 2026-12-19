package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Inscription;
import ma.ensaf.inscript.service.InscriptionService;
@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {
    @Inject private ModuleDao dao;
    @Inject private InscriptionService service;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String code=req.getParameter("code");req.setAttribute("titre","Administration");
        if(code!=null){
            Module m=dao.findByCode(code);if(m==null){resp.sendError(404,"Module inconnu : "+code);return;}
            req.setAttribute("module",m);req.setAttribute("inscrits",service.inscritsA(code));
        }else{
            List<Map<String,Object>> lignes=new ArrayList<>();
            for(Module m:dao.findAll()){
                Map<String,Object> ligne=new LinkedHashMap<>();ligne.put("module",m);
                ligne.put("nombre",service.inscritsA(m.getCode()).size());lignes.add(ligne);
            }
            req.setAttribute("lignes",lignes);
        }
        req.setAttribute("maintenance",Boolean.TRUE.equals(getServletContext().getAttribute("maintenance")));
        req.setAttribute("flash",req.getSession().getAttribute("flash"));req.getSession().removeAttribute("flash");
        req.getRequestDispatcher("/WEB-INF/vues/inscrits.jsp").forward(req,resp);
    }
}
