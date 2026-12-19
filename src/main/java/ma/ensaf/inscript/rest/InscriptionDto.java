package ma.ensaf.inscript.rest;
import java.time.LocalDate;
import ma.ensaf.inscript.model.Inscription;
public record InscriptionDto(String code, String intitule, int semestre, LocalDate date) {
    public static InscriptionDto de(Inscription i) {
        var m = i.getModule();
        return new InscriptionDto(m.getCode(), m.getIntitule(), m.getSemestre(), i.getDateInscription());
    }
}
