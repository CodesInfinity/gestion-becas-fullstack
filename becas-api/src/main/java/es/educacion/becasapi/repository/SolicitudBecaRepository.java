package es.educacion.becasapi.repository;

import es.educacion.becasapi.model.EstadoBeca;
import es.educacion.becasapi.model.SolicitudBeca;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudBecaRepository extends JpaRepository<SolicitudBeca, Long> {

    @Query(
        value = "SELECT s FROM SolicitudBeca s JOIN FETCH s.centroEducativo",
        countQuery = "SELECT COUNT(s) FROM SolicitudBeca s"
    )
    Page<SolicitudBeca> findAllConCentro(Pageable pageable);

    @Query(
        value = "SELECT s FROM SolicitudBeca s JOIN FETCH s.centroEducativo WHERE s.estado = :estado",
        countQuery = "SELECT COUNT(s) FROM SolicitudBeca s WHERE s.estado = :estado"
    )
    Page<SolicitudBeca> findByEstadoConCentro(@Param("estado") EstadoBeca estado, Pageable pageable);

    @Query("SELECT s FROM SolicitudBeca s JOIN FETCH s.centroEducativo WHERE s.id = :id")
    Optional<SolicitudBeca> findByIdConCentro(@Param("id") Long id);
}