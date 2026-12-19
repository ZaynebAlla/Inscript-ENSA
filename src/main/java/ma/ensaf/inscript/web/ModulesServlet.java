package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import java.io.IOException;
import java.util.List;

@WebServlet({"/modules", "/modules/*"})
public class ModulesServlet extends HttpServlet {
    @Inject private ModuleDao moduleDao;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        String chemin=req.getPathInfo();
        if (chemin!=null && !chemin.equals("/")) {
            String code=chemin.substring(1);
            Module m=moduleDao.findByCode(code);
            if(m==null){ resp.sendError(404,"Module inconnu : "+code);return; }
            req.setAttribute("titre",m.getCode()+" - "+m.getIntitule());
            req.setAttribute("module",m);
            req.getRequestDispatcher("/WEB-INF/vues/module.jsp").forward(req,resp);
            return;
        }
        String filiere=req.getParameter("filiere");
        if(filiere==null){
            Cookie[] cc=req.getCookies(); if(cc!=null) for(Cookie c:cc)
                if(c.getName().equals("derniereFiliere")){filiere=c.getValue();break;}
        } else if(filiere.equals("toutes")){
            Cookie c=new Cookie("derniereFiliere", "");c.setHttpOnly(true);c.setMaxAge(0);
            c.setPath(req.getContextPath().isEmpty()?"/":req.getContextPath());resp.addCookie(c);filiere=null;
        } else if(filiere.equals("GI")||filiere.equals("GM")){
            Cookie c=new Cookie("derniereFiliere",filiere);c.setHttpOnly(true);c.setMaxAge(30*24*3600);
            c.setPath(req.getContextPath().isEmpty()?"/":req.getContextPath());resp.addCookie(c);
        }
        if(filiere!=null && !filiere.equals("GI") && !filiere.equals("GM")){
            resp.sendError(404,"Filière inconnue : "+filiere);return;
        }
        List<Module> liste=filiere==null?moduleDao.findAll():moduleDao.findByFiliere(filiere);
        req.setAttribute("titre",filiere==null?"Catalogue des modules":"Catalogue des modules "+filiere);
        req.setAttribute("modules",liste);req.setAttribute("filiere",filiere);
        req.getRequestDispatcher("/WEB-INF/vues/modules.jsp").forward(req,resp);
    }
}
