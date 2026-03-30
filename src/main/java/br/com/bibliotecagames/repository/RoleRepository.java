package br.com.bibliotecagames.repository;

import br.com.bibliotecagames.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String name);
}
