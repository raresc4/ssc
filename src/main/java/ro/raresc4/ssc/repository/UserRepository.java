package ro.raresc4.ssc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.raresc4.ssc.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
