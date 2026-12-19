package ma.ensaf.inscript.outils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.dao.ModuleDaoJdbc;
import ma.ensaf.inscript.model.Module;

/** Essai du DAO sans Tomcat : Run As > Java Application. */
public class EssaiDao {

    private static final String URL = "jdbc:mysql://localhost:3306/inscript_ensa";
    private static final String UTILISATEUR = "inscript";
    private static final String MOT_DE_PASSE = "inscript2026";

    public static void main(String[] args) {
        ModuleDao dao = new ModuleDaoJdbc(URL, UTILISATEUR, MOT_DE_PASSE);

        // --- Étape 2 : le DAO fonctionne
        dao.findByFiliere("GI").forEach(m -> System.out.println(m.getCode() + " " + m.getPlaces()));

        Module m233 = dao.findByCode("M233");
        System.out.println(m233.getCode() + " places=" + m233.getPlaces());

        System.out.println(dao.findByCode("Z999"));   // null

        // --- Étape 6 : l'injection SQL
        String piege = "GI' OR '1'='1";

        System.out.println();
        System.out.println("=== PreparedStatement (le DAO) avec : " + piege);
        List<Module> sures = dao.findByFiliere(piege);
        System.out.println(sures.size() + " module(s) renvoye(s)");
        sures.forEach(m -> System.out.println("  " + m.getCode()));

        System.out.println();
        System.out.println("=== Statement + concatenation (FAUTIF) avec : " + piege);
        List<Module> fautifs = findByFiliereFautif(piege);
        System.out.println(fautifs.size() + " module(s) renvoye(s)");
        fautifs.forEach(m -> System.out.println("  " + m.getCode()));
    }

    /**
     * VOLONTAIREMENT FAUTIF, pour l'expérience du TP 2 seulement.
     * La valeur est collée dans la requête : elle devient du SQL.
     * Ne jamais mettre ce code dans l'application.
     */
    private static List<Module> findByFiliereFautif(String filiere) {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module"
                + " WHERE filiere = '" + filiere + "' ORDER BY semestre, code";
        System.out.println("SQL envoye : " + sql);
        try (Connection cx = DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            List<Module> modules = new ArrayList<>();
            while (rs.next()) {
                modules.add(new Module(rs.getString("code"), rs.getString("intitule"),
                        rs.getString("filiere"), rs.getInt("semestre"), rs.getInt("places")));
            }
            return modules;
        } catch (SQLException e) {
            throw new RuntimeException("Requete fautive impossible", e);
        }
    }
}
