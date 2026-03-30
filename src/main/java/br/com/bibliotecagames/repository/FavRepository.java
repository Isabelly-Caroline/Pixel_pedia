package br.com.bibliotecagames.repository;

import br.com.bibliotecagames.model.FavGames;
import br.com.bibliotecagames.model.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FavRepository extends JpaRepository<FavGames,Long> {
    void deleteByNome(String nome);
    List<FavGames> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndGameId(Long usuarioId, Long gameId);
}
