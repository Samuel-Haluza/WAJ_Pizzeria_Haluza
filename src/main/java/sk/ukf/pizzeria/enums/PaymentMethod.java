package sk.ukf.pizzeria.enums;

public enum PaymentMethod {
    CASH("Hotovosť pri prevzatí"),
    CARD("Karta pri prevzatí");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
