package sk.ukf.pizzeria.exception;

public class PasswordMismatchException extends RuntimeException {
    public PasswordMismatchException() {
        super("Heslá sa nezhodujú.");
    }
}
