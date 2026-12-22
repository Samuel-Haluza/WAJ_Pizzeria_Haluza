package sk.ukf.pizzeria.exception;

// záznam neexistuje -> globálne spracovanie, stránka 404
public class ObjectNotFoundException extends RuntimeException {
    public ObjectNotFoundException(String entityName, Object id) {
        super(entityName + " s identifikátorom „" + id + "“ neexistuje.");
    }
}
