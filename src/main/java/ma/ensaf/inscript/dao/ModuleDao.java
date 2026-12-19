package ma.ensaf.inscript.dao;

import java.util.List;
import ma.ensaf.inscript.model.Module;

public interface ModuleDao {
    List<Module> findAll();                     // triés par filière, semestre, code
    List<Module> findByFiliere(String filiere); // triés par semestre, code
    Module findByCode(String code);             // null si le module n'existe pas
    void save(Module module);                   // INSERT
    void delete(String code);                   // DELETE
    boolean prendrePlace(String code);          // retire une place s'il en reste
}
