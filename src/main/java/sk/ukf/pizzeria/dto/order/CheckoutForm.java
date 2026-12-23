package sk.ukf.pizzeria.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import sk.ukf.pizzeria.enums.PaymentMethod;

/**
 * Údaje k doručeniu pri odoslaní objednávky (predvyplnené z profilu).
 * Položky a ceny formulár neobsahuje – server ich vezme z košíka a z pizza_sizes.
 */
public class CheckoutForm {

    @NotBlank(message = "Telefónne číslo je povinné.")
    @Pattern(regexp = "^\\+421 ?9[0-9]{2} ?[0-9]{3} ?[0-9]{3}$",
             message = "Zadajte mobilné číslo v tvare +421 9xx xxx xxx.")
    private String phone;

    @NotBlank(message = "Ulica a číslo sú povinné.")
    @Size(max = 120, message = "Ulica môže mať najviac 120 znakov.")
    private String street;

    @NotBlank(message = "Mesto je povinné.")
    @Size(max = 60, message = "Mesto môže mať najviac 60 znakov.")
    private String city;

    @NotBlank(message = "PSČ je povinné.")
    @Pattern(regexp = "^$|^[0-9]{3} ?[0-9]{2}$", message = "PSČ zadajte v tvare 949 01.")
    private String postalCode;

    @Size(max = 500, message = "Poznámka môže mať najviac 500 znakov.")
    private String note;

    @NotNull(message = "Vyberte spôsob platby.")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    public PaymentMethod[] getPaymentOptions() { return PaymentMethod.values(); }

    // get a set metódy
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}
