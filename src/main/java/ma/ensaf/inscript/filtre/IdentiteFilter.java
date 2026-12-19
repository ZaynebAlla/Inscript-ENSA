package ma.ensaf.inscript.filtre;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
public class IdentiteFilter implements Filter {
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req;
        String cne = r.getRemoteUser();
        if (cne != null && r.isUserInRole("etudiant")) {
            HttpSession session = r.getSession();
            if (!cne.equals(session.getAttribute("cne"))) {
                if (session.getAttribute("cne") != null) {
                    session.invalidate();
                    session = r.getSession();
                }
                session.setAttribute("cne",cne);
            }
        }
        chain.doFilter(req,res);
    }
}
