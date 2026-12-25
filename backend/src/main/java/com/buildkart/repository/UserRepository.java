package com.buildkart.repository;
import com.buildkart.entity.AppUser;
import com.buildkart.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRole(Role role);
    List<AppUser> findAllByOrderByCreatedAtDesc();
}
