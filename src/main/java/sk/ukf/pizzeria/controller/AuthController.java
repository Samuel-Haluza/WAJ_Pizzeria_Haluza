package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.dto.auth.RegistrationForm;
import sk.ukf.pizzeria.exception.EmailAlreadyExistsException;
import sk.ukf.pizzeria.exception.PasswordMismatchException;
import sk.ukf.pizzeria.service.UserService;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // samotné PRIHLÁSENIE (POST /auth/login) spracúva Spring Security, my iba zobrazíme stránku
    @GetMapping("/login")
    public String showLoginPage(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        if (principal != null) {
            return "redirect:/";
        }
        model.addAttribute("registrationForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) { return "auth/register"; }

        try {
            userService.register(form);
        } catch (PasswordMismatchException e) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            return "auth/register";
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", e.getMessage());
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("registerSuccess", true);
        return "redirect:/auth/login";
    }
}
