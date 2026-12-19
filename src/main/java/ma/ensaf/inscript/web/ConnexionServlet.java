package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.service.InscriptionService;
import java.io.IOException;
import java.util.Collections;
@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {
    @Inject private InscriptionService service;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        afficher(req,resp,null);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String id=req.getParameter("identifiant"), mdp=req.getParameter("motDePasse");
        String adminPwd=getServletContext().getInitParameter("admin.motDePasse");
        if("admin".equals(id) && adminPwd!=null && adminPwd.equals(mdp)) {
            HttpSession s=sessionPropre(req);s.setAttribute("role","admin");
            resp.sendRedirect(req.getContextPath()+"/admin/inscrits");return;
        }
        Etudiant e=service.authentifier(id,mdp);
        if(e==null){afficher(req,resp,"CNE ou mot de passe incorrect");return;}
        HttpSession s=sessionPropre(req);s.setAttribute("role","etudiant");s.setAttribute("cne",e.getCne());
        resp.sendRedirect(req.getContextPath()+"/etudiant/dossier");
    }
    private HttpSession sessionPropre(HttpServletRequest req){
        HttpSession s=req.getSession();req.changeSessionId();
        for(String name:Collections.list(s.getAttributeNames()))s.removeAttribute(name);
        return s;
    }
    private void afficher(HttpServletRequest req,HttpServletResponse resp,String erreur)throws ServletException,IOException{
        req.setAttribute("titre","Connexion");req.setAttribute("erreur",erreur);
        req.getRequestDispatcher("/WEB-INF/vues/connexion.jsp").forward(req,resp);
    }
}
