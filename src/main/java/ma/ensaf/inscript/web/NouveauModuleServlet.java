package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
@WebServlet("/admin/modules/nouveau")
public class NouveauModuleServlet extends HttpServlet {
    @Inject private ModuleDao dao;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        afficher(req,resp,Map.of());
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String code=req.getParameter("code"),intitule=req.getParameter("intitule"),filiere=req.getParameter("filiere");
        Integer semestre=nombre(req.getParameter("semestre")),places=nombre(req.getParameter("places"));
        Map<String,String> errors=new LinkedHashMap<>();
        if(code==null||!code.matches("[A-Z][0-9]{3}"))errors.put("code","Une lettre majuscule et trois chiffres");
        else if(dao.findByCode(code)!=null)errors.put("code","Ce code existe déjà");
        if(intitule==null||intitule.isBlank())errors.put("intitule","L'intitulé est obligatoire");
        if(!"GI".equals(filiere)&&!"GM".equals(filiere))errors.put("filiere","Filière inconnue");
        if(semestre==null||semestre<1||semestre>10)errors.put("semestre","Un nombre de 1 à 10");
        if(places==null||places<0)errors.put("places","Un nombre positif ou nul");
        if(!errors.isEmpty()){afficher(req,resp,errors);return;}
        dao.save(new Module(code,intitule.strip(),filiere,semestre,places));
        resp.sendRedirect(req.getContextPath()+"/modules/"+code);
    }
    private void afficher(HttpServletRequest req,HttpServletResponse resp,Map<String,String> errors)throws ServletException,IOException{
        req.setAttribute("titre","Nouveau module");req.setAttribute("erreurs",errors);
        req.getRequestDispatcher("/WEB-INF/vues/formulaire-module.jsp").forward(req,resp);
    }
    private static Integer nombre(String n){try{return Integer.valueOf(n.strip());}catch(Exception e){return null;}}
}
