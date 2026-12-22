package sk.ukf.pizzeria.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Email " + email + " už používa iný účet.");
    }
}
