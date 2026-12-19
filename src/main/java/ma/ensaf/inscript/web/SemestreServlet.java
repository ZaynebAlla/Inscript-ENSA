package ma.ensaf.inscript.web;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.ensaf.inscript.service.*;
import java.io.IOException;
@WebServlet("/etudiant/semestre")
public class SemestreServlet extends HttpServlet {
    @Inject private InscriptionService service;
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        HttpSession s=req.getSession();String cne=(String)s.getAttribute("cne");
        try {
            int semestre=Integer.parseInt(req.getParameter("semestre"));
            if(semestre<1||semestre>10)throw new NumberFormatException();
            int n=service.inscrireAuSemestre(cne,semestre); // R4 : une transaction pour tout le semestre.
            s.setAttribute("flash",n+" inscription(s) au semestre "+semestre);
        } catch(NumberFormatException ex){s.setAttribute("flash","Semestre invalide");}
          catch(InscriptionException ex){s.setAttribute("flash",ex.getMessage());}
          catch(jakarta.ejb.EJBException ex){s.setAttribute("flash","Inscription concurrente : réessayez");}
        resp.sendRedirect(req.getContextPath()+"/etudiant/dossier");
    }
}
