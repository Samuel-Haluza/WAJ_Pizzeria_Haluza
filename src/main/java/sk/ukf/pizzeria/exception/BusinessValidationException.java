package sk.ukf.pizzeria.exception;

/**
 * Porušenie biznis pravidla, ktoré patrí ku konkrétnemu poľu formulára
 * (napr. názov už existuje). Controller ho prevedie na chybu poľa cez rejectValue.
 */
public class BusinessValidationException extends RuntimeException {
    private final String field;

    public BusinessValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}
