package br.com.bibliotecagames.repository;

import br.com.bibliotecagames.model.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GamesRepository extends JpaRepository<Games, Long> {

    List<Games> findByNomeContainingIgnoreCase(String nome);

    // Novo método para filtrar por plataforma

    List<Games> findByPlataformaIgnoreCase(String plataforma);
}