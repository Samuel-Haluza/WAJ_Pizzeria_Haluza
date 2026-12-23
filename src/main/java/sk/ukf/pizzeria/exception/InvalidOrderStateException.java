package sk.ukf.pizzeria.exception;

// akcia nie je v aktuálnom stave objednávky povolená (napr. zrušenie objednávky v príprave) -> 409
public class InvalidOrderStateException extends RuntimeException {
    public InvalidOrderStateException(String message) {
        super(message);
    }
}
