package sk.ukf.pizzeria.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordChangeForm {

    @NotBlank(message = "Aktuálne heslo je povinné.")
    private String currentPassword;

    @NotBlank(message = "Nové heslo je povinné.")
    @Size(min = 8, max = 72, message = "Nové heslo musí mať 8 až 72 znakov.")
    private String newPassword;

    @NotBlank(message = "Potvrdenie nového hesla je povinné.")
    private String confirmPassword;

    // get a set metódy
    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
