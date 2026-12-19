package ma.ensaf.inscript.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.dao.ModuleDaoJdbc;
import ma.ensaf.inscript.model.Donnees;

/**
 * Au démarrage de l'application : crée le DAO (une seule fois), puis les données,
 * et les range dans le ServletContext.
 */
@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext application = sce.getServletContext();

        // TP 2 : la connexion à la base vient du web.xml, pas du code
        String url = application.getInitParameter("db.url");
        String utilisateur = application.getInitParameter("db.utilisateur");
        String motDePasse = application.getInitParameter("db.motDePasse");

        // Indispensable sous Tomcat quand le pilote est dans WEB-INF/lib
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote MySQL introuvable dans WEB-INF/lib", e);
        }

        ModuleDao moduleDao = new ModuleDaoJdbc(url, utilisateur, motDePasse);
        application.setAttribute("moduleDao", moduleDao);

        Donnees donnees = new Donnees(moduleDao);

        // Situation 5 du TP 1 : le délai vient aussi du web.xml
        String delai = application.getInitParameter("delaiVerificationMs");
        if (delai != null) {
            donnees.setDelaiVerificationMs(Long.parseLong(delai.strip()));
        }

        application.setAttribute("donnees", donnees);
        System.out.println(">>> DemarrageListener.contextInitialized : " + donnees.modules().size()
                + " modules (MySQL), delai de verification " + donnees.getDelaiVerificationMs() + " ms");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Donnees donnees = (Donnees) sce.getServletContext().getAttribute("donnees");
        System.out.println(">>> DemarrageListener.contextDestroyed : "
                + donnees.nombreInscriptions() + " inscription(s) pendant cette execution");
    }
}
