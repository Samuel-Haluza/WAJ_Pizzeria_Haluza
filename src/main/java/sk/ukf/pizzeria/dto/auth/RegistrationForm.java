package sk.ukf.pizzeria.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registračný formulár. Nie je to entita – používateľ si cez neho nemôže nastaviť
 * rolu, id ani časové pečiatky (rola je vždy CUSTOMER, nastaví ju UserService).
 */
public class RegistrationForm {

    @NotBlank(message = "Meno je povinné.")
    @Size(max = 50, message = "Meno môže mať najviac 50 znakov.")
    private String firstName;

    @NotBlank(message = "Priezvisko je povinné.")
    @Size(max = 50, message = "Priezvisko môže mať najviac 50 znakov.")
    private String lastName;

    @NotBlank(message = "Email je povinný.")
    @Size(max = 255, message = "Email môže mať najviac 255 znakov.")
    // @Email prepustí aj adresu bez domény (napr. jan@pizzeria), preto aj regulárny výraz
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

    @NotBlank(message = "Heslo je povinné.")
    @Size(min = 8, max = 72, message = "Heslo musí mať 8 až 72 znakov.")
    private String password;

    @NotBlank(message = "Potvrdenie hesla je povinné.")
    private String confirmPassword;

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
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
