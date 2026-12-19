package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.service.InscriptionService;
import ma.ensaf.inscript.service.InscriptionException;
import jakarta.persistence.OptimisticLockException;
import jakarta.ejb.EJBException;
import java.io.IOException;
import java.util.*;
@WebServlet(urlPatterns="/etudiant/panier",loadOnStartup=1)
public class PanierServlet extends HttpServlet {
    @Inject private ModuleDao dao;
    @Inject private InscriptionService service;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        HttpSession s=req.getSession();List<String> codes=panier(s);List<Module> modules=new ArrayList<>();
        for(String code:codes){Module m=dao.findByCode(code);if(m!=null)modules.add(m);}
        req.setAttribute("titre","Mon panier");req.setAttribute("modules",modules);
        req.setAttribute("flash",s.getAttribute("flash"));s.removeAttribute("flash");
        req.getRequestDispatcher("/WEB-INF/vues/panier.jsp").forward(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        HttpSession s=req.getSession();List<String> codes=panier(s);
        String action=req.getParameter("action"),code=req.getParameter("code");
        if("ajouter".equals(action)){
            if(code==null||dao.findByCode(code)==null){resp.sendError(400,"Module inconnu : "+code);return;}
            if(!codes.contains(code))codes.add(code);s.setAttribute("flash",code+" ajouté au panier");
        }else if("retirer".equals(action)){
            codes.remove(code);s.setAttribute("flash",code+" retiré du panier");
        }else if("valider".equals(action)){
            int n=0;List<String> refus=new ArrayList<>();String cne=(String)s.getAttribute("cne");
            for(String c:new ArrayList<>(codes)){
                try{service.inscrire(cne,c);n++;}
                catch(InscriptionException ex){refus.add(ex.getMessage());}
                catch(EJBException ex){
                    if(conflitOptimiste(ex))refus.add(c+" vient d’être modifié par une autre inscription : réessayez");
                    else throw new ServletException("Échec technique pendant l'inscription",ex);
                }
            }
            codes.clear();s.setAttribute("flash",n+" inscription(s) validée(s)"+
                    (refus.isEmpty()?"":". Refusées : "+String.join(" ; ",refus)));
            resp.sendRedirect(req.getContextPath()+"/etudiant/dossier");return;
        }else{resp.sendError(400,"Action inconnue : "+action);return;}
        resp.sendRedirect(req.getContextPath()+"/etudiant/panier");
    }
    private static boolean conflitOptimiste(Throwable t){
        for(Throwable e=t;e!=null;e=e.getCause()) if(e instanceof OptimisticLockException)return true;
        return false;
    }
    @SuppressWarnings("unchecked") private static List<String> panier(HttpSession s){
        Object value=s.getAttribute("panier");if(value instanceof List<?> l)return (List<String>)l;
        List<String> result=new ArrayList<>();s.setAttribute("panier",result);return result;
    }
}
