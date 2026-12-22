package sk.ukf.pizzeria.config;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.enums.Role;

import java.util.Collection;
import java.util.Set;

/**
 * Prihlásený používateľ uložený v SecurityContext (v session).
 * Obsahuje len údaje potrebné na prihlásenie, autorizáciu a zobrazenie v hlavičke.
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String firstName, lastName, email, password;
    private final Role role;
    private final Set<GrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = user.getEmail();
        this.password = user.getPasswordHash();
        this.role = user.getRole();
        // v DB je jedna rola (CUSTOMER), Spring Security požaduje tvar ROLE_CUSTOMER
        this.authorities = Set.of(new SimpleGrantedAuthority(role.getAuthority()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return email; }

    public String getInitials() {
        String first = firstName != null && !firstName.isBlank()
                ? firstName.substring(0, 1) : "";
        String last = lastName != null && !lastName.isBlank()
                ? lastName.substring(0, 1) : "";

        return (first + last).toUpperCase();
    }

    public String getFullName() { return firstName + " " + lastName; }
    public String getRoleLabel() { return role.getLabel(); }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
}
