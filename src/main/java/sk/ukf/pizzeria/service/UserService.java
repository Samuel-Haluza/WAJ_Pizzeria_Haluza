package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.dto.auth.RegistrationForm;
import sk.ukf.pizzeria.dto.user.PasswordChangeForm;
import sk.ukf.pizzeria.dto.user.ProfileForm;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.enums.Role;
import sk.ukf.pizzeria.exception.EmailAlreadyExistsException;
import sk.ukf.pizzeria.exception.InvalidPasswordException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.exception.PasswordMismatchException;
import sk.ukf.pizzeria.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegistrationForm form) {
        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        String email = normalizeEmail(form.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setEmail(email);
        user.setPhone(normalizePhone(form.getPhone()));
        user.setStreet(blankToNull(form.getStreet()));
        user.setCity(blankToNull(form.getCity()));
        user.setPostalCode(normalizePostalCode(form.getPostalCode()));

        // uloží sa iba hash hesla, nikdy nie čitateľné heslo
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));

        // pri registrácii vzniká VŽDY zákaznícky účet – rolu si používateľ nemôže zvoliť
        user.setRole(Role.CUSTOMER);

        userRepository.save(user);
    }

    // vlastníctvo: #userId musí byť id prihláseného používateľa
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated() and #userId == authentication.principal.id")
    public ProfileForm findProfileForm(Long userId) {
        User user = findActiveUser(userId);

        ProfileForm form = new ProfileForm();
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        form.setStreet(user.getStreet());
        form.setCity(user.getCity());
        form.setPostalCode(user.getPostalCode());

        return form;
    }

    @Transactional
    @PreAuthorize("isAuthenticated() and #userId == authentication.principal.id")
    public void updateProfile(Long userId, ProfileForm form) {
        User user = findActiveUser(userId);

        String email = normalizeEmail(form.getEmail());
        if (userRepository.existsByEmailAndIdNot(email, userId)) {
            throw new EmailAlreadyExistsException(email);
        }

        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setEmail(email);
        user.setPhone(normalizePhone(form.getPhone()));
        user.setStreet(blankToNull(form.getStreet()));
        user.setCity(blankToNull(form.getCity()));
        user.setPostalCode(normalizePostalCode(form.getPostalCode()));
        // save() netreba – Hibernate zmeny uloží pri ukončení transakcie
    }

    @Transactional
    @PreAuthorize("isAuthenticated() and #userId == authentication.principal.id")
    public void changePassword(Long userId, PasswordChangeForm form) {
        User user = findActiveUser(userId);

        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException();
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        user.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
    }

    // po zmene profilu treba obnoviť údaje prihláseného používateľa v session
    @Transactional(readOnly = true)
    public UserPrincipal loadPrincipal(Long userId) {
        return new UserPrincipal(findActiveUser(userId));
    }

    private User findActiveUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ObjectNotFoundException("Používateľ", userId));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    // +421 901 111 111 -> +421901111111 (jednotný tvar v DB)
    private String normalizePhone(String phone) {
        return phone.replace(" ", "");
    }

    // 94901 -> 949 01
    private String normalizePostalCode(String postalCode) {
        String digits = blankToNull(postalCode);
        if (digits == null) {
            return null;
        }
        digits = digits.replace(" ", "");
        return digits.substring(0, 3) + " " + digits.substring(3);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
