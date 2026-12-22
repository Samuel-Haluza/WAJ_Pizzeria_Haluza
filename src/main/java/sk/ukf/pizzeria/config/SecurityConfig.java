package sk.ukf.pizzeria.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/pizza/**", "/auth/login", "/auth/register",
                                "/error", "/error/**",
                                "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                        .requestMatchers("/customer/**").hasRole("CUSTOMER")
                        .requestMatchers("/cook/**").hasRole("COOK")
                        .requestMatchers("/courier/**").hasRole("COURIER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")

                        .usernameParameter("email")
                        .passwordParameter("password")

                        // po prihlásení: kuchár do kuchyne, kuriér na rozvoz,
                        // zákazník tam, kam pôvodne smeroval (napr. do košíka), inak na ponuku
                        .successHandler((request, response, authentication) -> {
                            if (authentication.getPrincipal() instanceof UserPrincipal principal) {
                                switch (principal.getRole()) {
                                    case COOK -> { response.sendRedirect("/cook/orders"); return; }
                                    case COURIER -> { response.sendRedirect("/courier/orders"); return; }
                                    default -> { }
                                }
                            }
                            SavedRequestAwareAuthenticationSuccessHandler handler = new SavedRequestAwareAuthenticationSuccessHandler();
                            handler.setDefaultTargetUrl("/");
                            handler.onAuthenticationSuccess(request, response, authentication);
                        })

                        .failureHandler((request, response, exception) -> {
                            addFlashAttribute(request, response, "loginError");
                            response.sendRedirect("/auth/login");
                        })
                        .permitAll()
                )

                .logout(logout -> logout

                        .logoutUrl("/auth/logout")

                        .logoutSuccessHandler((request, response, authentication) -> {
                            addFlashAttribute(request, response, "logoutSuccess");
                            response.sendRedirect("/auth/login");
                        })

                        .permitAll()
                )

                .exceptionHandling(ex -> ex.accessDeniedPage("/error/forbidden"))

                .build();
    }

    private void addFlashAttribute(HttpServletRequest request, HttpServletResponse response, String attributeName) {
        FlashMap flashMap = new FlashMap();
        flashMap.put(attributeName, true);
        new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);
    }
}
