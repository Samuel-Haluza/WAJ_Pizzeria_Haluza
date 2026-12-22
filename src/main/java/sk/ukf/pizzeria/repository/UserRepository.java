package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);                                // registrácia – jedinečný email

    Optional<User> findByEmailAndDeletedAtIsNull(String email);         // prihlásenie (deaktivovaný účet sa neprihlási)

    boolean existsByEmailAndIdNot(String email, Long id);               // úprava profilu – email nesmie mať iný účet

    Optional<User> findByIdAndDeletedAtIsNull(Long id);
}
