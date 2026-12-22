package sk.ukf.pizzeria.exception;

// pri zmene hesla bolo zadané nesprávne aktuálne heslo
public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException() {
        super("Aktuálne heslo nie je správne.");
    }
}
