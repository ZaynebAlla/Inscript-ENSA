package ma.ensaf.inscript.dao;
import ma.ensaf.inscript.model.Module;
import java.util.List;

public interface ModuleDao {
    List<Module> findAll();
    List<Module> findByFiliere(String filiere);
    Module findByCode(String code);
    void save(Module module);
    void delete(String code);
}
