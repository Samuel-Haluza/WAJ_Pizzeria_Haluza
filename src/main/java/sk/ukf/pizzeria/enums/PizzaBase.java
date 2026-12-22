package sk.ukf.pizzeria.enums;

public enum PizzaBase {
    TOMATO("Paradajkový základ"),
    CREAM("Smotanový základ");

    private final String label;

    PizzaBase(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
