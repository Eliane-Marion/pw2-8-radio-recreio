package br.com.radiorecreio.repository;

import br.com.radiorecreio.model.MusicaRecreio;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MusicaRecreioRepository extends JpaRepository<MusicaRecreio, Long> {
    // Serializa alterações na mesma música para não perder votos concorrentes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MusicaRecreio m where m.id = :id")
    Optional<MusicaRecreio> buscarParaAlterar(@Param("id") Long id);
}
