package ma.ensaf.inscript.service;
import jakarta.ejb.ApplicationException;

@ApplicationException(rollback=true)
public class InscriptionException extends RuntimeException {
    public InscriptionException(String message){
        super(message);}
}
