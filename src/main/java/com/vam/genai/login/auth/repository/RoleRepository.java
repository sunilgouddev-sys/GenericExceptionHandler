package com.vam.genai.login.auth.repository;

import com.vam.genai.login.auth.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);

    Role save(Role roleAdmin);
}
