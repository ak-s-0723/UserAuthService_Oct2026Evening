package org.example.userauthserviceoct2026evening.repos;

import org.example.userauthserviceoct2026evening.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepo extends JpaRepository<Role,Long> {

    Optional<Role> findByValue(String value);
}
