package br.com.bibliotecagames.repository;

import br.com.bibliotecagames.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
