package es.educacion.becasapi.config;

import es.educacion.becasapi.model.CentroEducativo;
import es.educacion.becasapi.model.EstadoBeca;
import es.educacion.becasapi.model.SolicitudBeca;
import es.educacion.becasapi.repository.CentroEducativoRepository;
import es.educacion.becasapi.repository.SolicitudBecaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CentroEducativoRepository centroRepository;
    private final SolicitudBecaRepository solicitudRepository;

    public DataInitializer(
        CentroEducativoRepository centroRepository,
        SolicitudBecaRepository solicitudRepository
    ) {
        this.centroRepository = centroRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Override
    public void run(String... args) {
        if (centroRepository.count() > 0) {
            return;
        }

        CentroEducativo huelva = new CentroEducativo("21001234", "IES Alonso Sánchez", "Andalucía");
        CentroEducativo sevilla = new CentroEducativo("41005678", "IES San Isidoro", "Andalucía");
        CentroEducativo madrid = new CentroEducativo("28009012", "IES Ramiro de Maeztu", "Comunidad de Madrid");
        centroRepository.saveAll(List.of(huelva, sevilla, madrid));

        SolicitudBeca s1 = new SolicitudBeca("BEC-2026-00000001", "12345678A", "Lucía Navarro", new BigDecimal("1850.00"), huelva);
        SolicitudBeca s2 = new SolicitudBeca("BEC-2026-00000002", "23456789B", "Carlos Méndez", new BigDecimal("2400.50"), sevilla);
        SolicitudBeca s3 = new SolicitudBeca("BEC-2026-00000003", "34567890C", "Elena Morales", new BigDecimal("1200.00"), madrid);
        SolicitudBeca s4 = new SolicitudBeca("BEC-2026-00000004", "45678901D", "Javier Ruiz", new BigDecimal("3100.00"), huelva);
        s4.setEstado(EstadoBeca.SUBSANACION);
        SolicitudBeca s5 = new SolicitudBeca("BEC-2026-00000005", "56789012E", "Marta Torres", new BigDecimal("1600.00"), sevilla);
        s5.setEstado(EstadoBeca.SUBSANACION);
        SolicitudBeca s6 = new SolicitudBeca("BEC-2026-00000006", "67890123F", "Pablo Gil", new BigDecimal("2750.00"), madrid);
        s6.setEstado(EstadoBeca.CONCEDIDA);
        SolicitudBeca s7 = new SolicitudBeca("BEC-2026-00000007", "78901234G", "Sofía Herrera", new BigDecimal("950.00"), huelva);
        s7.setEstado(EstadoBeca.DENEGADA);

        solicitudRepository.saveAll(List.of(s1, s2, s3, s4, s5, s6, s7));
    }
}