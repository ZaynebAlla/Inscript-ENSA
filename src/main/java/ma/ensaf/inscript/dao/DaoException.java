package ma.ensaf.inscript.dao;

/** Exception non vérifiée : une servlet n'a pas à connaître SQLException. */
public class DaoException extends RuntimeException {
    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
