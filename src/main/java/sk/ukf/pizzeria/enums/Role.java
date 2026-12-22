package sk.ukf.pizzeria.enums;

public enum Role {
    CUSTOMER("Zákazník"),
    COOK("Kuchár"),
    COURIER("Kuriér");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    // tvar, ktorý vyžaduje Spring Security: ROLE_<NAZOV>
    public String getAuthority() { return "ROLE_" + name(); }
}
