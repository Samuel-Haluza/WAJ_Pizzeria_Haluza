package sk.ukf.pizzeria.enums;

public enum PizzaSizeType {
    SMALL("Malá", 25),
    MEDIUM("Stredná", 32),
    LARGE("Veľká", 40);

    private final String label;
    private final int diameterCm;

    PizzaSizeType(String label, int diameterCm) {
        this.label = label;
        this.diameterCm = diameterCm;
    }

    public String getLabel() { return label; }
    public int getDiameterCm() { return diameterCm; }
}
