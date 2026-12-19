package ma.ensaf.inscript.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ma.ensaf.inscript.model.Module;

/** La seule classe qui connaît SQL. */
public class ModuleDaoJdbc implements ModuleDao {

    private static final String COLONNES = "code, intitule, filiere, semestre, places";

    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ModuleDaoJdbc(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    private Connection connexion() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    private Module lire(ResultSet rs) throws SQLException {
        return new Module(rs.getString("code"), rs.getString("intitule"),
                rs.getString("filiere"), rs.getInt("semestre"), rs.getInt("places"));
    }

    @Override
    public List<Module> findAll() {
        String sql = "SELECT " + COLONNES + " FROM module ORDER BY filiere, semestre, code";
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Module> modules = new ArrayList<>();
            while (rs.next()) {
                modules.add(lire(rs));
            }
            return modules;
        } catch (SQLException e) {
            throw new DaoException("Lecture des modules impossible", e);
        }
    }

    @Override
    public List<Module> findByFiliere(String filiere) {
        String sql = "SELECT " + COLONNES + " FROM module WHERE filiere = ? ORDER BY semestre, code";
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, filiere);                       // jamais de concaténation
            try (ResultSet rs = ps.executeQuery()) {
                List<Module> modules = new ArrayList<>();
                while (rs.next()) {
                    modules.add(lire(rs));
                }
                return modules;
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture des modules impossible : " + filiere, e);
        }
    }

    @Override
    public Module findByCode(String code) {
        String sql = "SELECT " + COLONNES + " FROM module WHERE code = ?";
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? lire(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du module impossible : " + code, e);
        }
    }

    @Override
    public void save(Module m) {
        String sql = "INSERT INTO module (" + COLONNES + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, m.getCode());
            ps.setString(2, m.getIntitule());
            ps.setString(3, m.getFiliere());
            ps.setInt(4, m.getSemestre());
            ps.setInt(5, m.getPlaces());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Enregistrement impossible : " + m.getCode(), e);
        }
    }

    @Override
    public void delete(String code) {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM module WHERE code = ?")) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Suppression impossible : " + code, e);
        }
    }

    @Override
    public boolean prendrePlace(String code) {
        // Vérifier ET retirer dans la même instruction : MySQL l'exécute de façon atomique (R3).
        String sql = "UPDATE module SET places = places - 1 WHERE code = ? AND places > 0";
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Prise de place impossible : " + code, e);
        }
    }
}
