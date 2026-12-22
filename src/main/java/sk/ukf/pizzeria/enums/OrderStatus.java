package sk.ukf.pizzeria.enums;

public enum OrderStatus {
    NEW("Nová", "text-bg-primary"),
    IN_PREPARATION("V príprave", "text-bg-warning"),
    READY("Pripravená", "text-bg-info"),
    IN_DELIVERY("Na rozvoze", "text-bg-secondary"),
    DELIVERED("Doručená", "text-bg-success"),
    CANCELLED("Zrušená", "text-bg-danger");

    private final String label;
    private final String badgeClass;

    OrderStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() { return label; }
    public String getBadgeClass() { return badgeClass; }
}
