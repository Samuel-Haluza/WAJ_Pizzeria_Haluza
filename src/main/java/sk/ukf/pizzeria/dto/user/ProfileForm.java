package sk.ukf.pizzeria.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Úprava vlastného profilu. Neobsahuje id ani rolu – upravuje sa vždy
 * profil PRIHLÁSENÉHO používateľa (id berieme zo session, nie z formulára).
 */
public class ProfileForm {

    @NotBlank(message = "Meno je povinné.")
    @Size(max = 50, message = "Meno môže mať najviac 50 znakov.")
    private String firstName;

    @NotBlank(message = "Priezvisko je povinné.")
    @Size(max = 50, message = "Priezvisko môže mať najviac 50 znakov.")
    private String lastName;

    @NotBlank(message = "Email je povinný.")
    @Size(max = 255, message = "Email môže mať najviac 255 znakov.")
    @Email(message = "Email nemá správny formát.")
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$", message = "Email nemá správny formát.")
    private String email;

    @NotBlank(message = "Telefónne číslo je povinné.")
    @Pattern(regexp = "^\\+421 ?9[0-9]{2} ?[0-9]{3} ?[0-9]{3}$",
             message = "Zadajte mobilné číslo v tvare +421 9xx xxx xxx.")
    private String phone;

    @Size(max = 120, message = "Ulica môže mať najviac 120 znakov.")
    private String street;

    @Size(max = 60, message = "Mesto môže mať najviac 60 znakov.")
    private String city;

    @Pattern(regexp = "^$|^[0-9]{3} ?[0-9]{2}$", message = "PSČ zadajte v tvare 949 01.")
    private String postalCode;

    // get a set metódy
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
}
