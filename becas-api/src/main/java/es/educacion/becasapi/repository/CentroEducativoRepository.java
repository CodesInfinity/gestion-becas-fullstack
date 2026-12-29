package es.educacion.becasapi.repository;

import es.educacion.becasapi.model.CentroEducativo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CentroEducativoRepository extends JpaRepository<CentroEducativo, Long> {
    Optional<CentroEducativo> findByCodigoCentro(String codigoCentro);
}