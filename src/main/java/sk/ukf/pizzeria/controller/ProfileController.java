package sk.ukf.pizzeria.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.dto.user.PasswordChangeForm;
import sk.ukf.pizzeria.dto.user.ProfileForm;
import sk.ukf.pizzeria.exception.EmailAlreadyExistsException;
import sk.ukf.pizzeria.exception.InvalidPasswordException;
import sk.ukf.pizzeria.exception.PasswordMismatchException;
import sk.ukf.pizzeria.service.UserService;

// profil má každý prihlásený používateľ (zákazník, kuchár, kuriér)
@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final UserService userService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showProfile(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("profileForm", userService.findProfileForm(principal.getId()));
        return "profile/edit";
    }

    @PostMapping
    public String updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                @Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                HttpServletRequest request, HttpServletResponse response) {

        if (bindingResult.hasErrors()) { return "profile/edit"; }

        try {
            userService.updateProfile(principal.getId(), form);
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", e.getMessage());
            return "profile/edit";
        }

        refreshPrincipal(principal.getId(), request, response);
        redirectAttributes.addFlashAttribute("profileSuccess", true);
        return "redirect:/profile";
    }

    @GetMapping("/password")
    public String showPasswordForm(Model model) {
        model.addAttribute("passwordForm", new PasswordChangeForm());
        return "profile/password";
    }

    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal UserPrincipal principal,
                                 @Valid @ModelAttribute("passwordForm") PasswordChangeForm form,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 HttpServletRequest request, HttpServletResponse response) {

        if (bindingResult.hasErrors()) { return "profile/password"; }

        try {
            userService.changePassword(principal.getId(), form);
        } catch (InvalidPasswordException e) {
            bindingResult.rejectValue("currentPassword", "password.invalid", e.getMessage());
            return "profile/password";
        } catch (PasswordMismatchException e) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            return "profile/password";
        }

        refreshPrincipal(principal.getId(), request, response);
        redirectAttributes.addFlashAttribute("passwordSuccess", true);
        return "redirect:/profile";
    }

    // UserPrincipal v session je kópia údajov z času prihlásenia -> po zmene ho nahradíme novým
    private void refreshPrincipal(Long userId, HttpServletRequest request, HttpServletResponse response) {
        UserPrincipal updated = userService.loadPrincipal(userId);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                updated, null, updated.getAuthorities()));
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
