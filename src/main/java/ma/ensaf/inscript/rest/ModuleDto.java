package ma.ensaf.inscript.rest;
import ma.ensaf.inscript.model.Module;
public record ModuleDto(String code, String intitule, String filiere, int semestre, int places, boolean complet) {
    public static ModuleDto de(Module m) {
        return new ModuleDto(m.getCode(), m.getIntitule(), m.getFiliere(), m.getSemestre(), m.getPlaces(), m.isComplet());
    }
}
