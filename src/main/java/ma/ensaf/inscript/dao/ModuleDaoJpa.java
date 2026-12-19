package ma.ensaf.inscript.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import ma.ensaf.inscript.model.Module;
import java.util.List;

@ApplicationScoped
@Transactional
public class ModuleDaoJpa implements ModuleDao {
    @PersistenceContext(unitName="inscript") private EntityManager em;
    public List<Module> findAll() {
        return em.createQuery("SELECT m FROM Module m ORDER BY m.filiere, m.semestre, m.code",Module.class).getResultList();
    }
    public List<Module> findByFiliere(String filiere) {
        return em.createQuery("SELECT m FROM Module m WHERE m.filiere = :filiere ORDER BY m.semestre, m.code",Module.class)
                .setParameter("filiere",filiere).getResultList();
    }
    public Module findByCode(String code) { return code==null?null:em.find(Module.class,code); }
    public void save(Module module) { em.persist(module); }
    public void delete(String code) {
        Module m=em.find(Module.class,code);
        if(m!=null) em.remove(m);
    }
}
