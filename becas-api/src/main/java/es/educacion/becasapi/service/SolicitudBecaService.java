package es.educacion.becasapi.service;

import es.educacion.becasapi.dto.CentroEducativoResponse;
import es.educacion.becasapi.dto.CrearSolicitudRequest;
import es.educacion.becasapi.dto.SolicitudBecaResponse;
import es.educacion.becasapi.exception.RecursoNoEncontradoException;
import es.educacion.becasapi.exception.TransicionEstadoInvalidaException;
import es.educacion.becasapi.model.CentroEducativo;
import es.educacion.becasapi.model.EstadoBeca;
import es.educacion.becasapi.model.SolicitudBeca;
import es.educacion.becasapi.repository.CentroEducativoRepository;
import es.educacion.becasapi.repository.SolicitudBecaRepository;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudBecaService {

    private static final Map<EstadoBeca, Set<EstadoBeca>> TRANSICIONES_PERMITIDAS = Map.of(
        EstadoBeca.PENDIENTE, Set.of(EstadoBeca.SUBSANACION, EstadoBeca.CONCEDIDA, EstadoBeca.DENEGADA),
        EstadoBeca.SUBSANACION, Set.of(EstadoBeca.CONCEDIDA, EstadoBeca.DENEGADA),
        EstadoBeca.CONCEDIDA, Set.of(),
        EstadoBeca.DENEGADA, Set.of()
    );

    private final SolicitudBecaRepository solicitudRepository;
    private final CentroEducativoRepository centroRepository;

    public SolicitudBecaService(
        SolicitudBecaRepository solicitudRepository,
        CentroEducativoRepository centroRepository
    ) {
        this.solicitudRepository = solicitudRepository;
        this.centroRepository = centroRepository;
    }

    @Transactional(readOnly = true)
    public Page<SolicitudBecaResponse> listarSolicitudes(EstadoBeca estado, Pageable pageable) {
        Page<SolicitudBeca> pagina = (estado == null)
            ? solicitudRepository.findAllConCentro(pageable)
            : solicitudRepository.findByEstadoConCentro(estado, pageable);

        return pagina.map(SolicitudBecaResponse::from);
    }

    @Transactional(readOnly = true)
    public SolicitudBecaResponse obtenerPorId(Long id) {
        SolicitudBeca solicitud = solicitudRepository.findByIdConCentro(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada con id: " + id));
        return SolicitudBecaResponse.from(solicitud);
    }

    @Transactional(readOnly = true)
    public List<CentroEducativoResponse> listarCentros() {
        return centroRepository.findAll().stream()
            .map(CentroEducativoResponse::from)
            .toList();
    }

    @Transactional
    public SolicitudBecaResponse crearSolicitud(CrearSolicitudRequest request) {
        CentroEducativo centro = centroRepository.findById(request.centroId())
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Centro educativo no encontrado con id: " + request.centroId()
            ));

        String codigoExpediente = "BEC-" + Year.now().getValue() + "-"
            + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);

        SolicitudBeca nueva = new SolicitudBeca(
            codigoExpediente,
            request.dniSolicitante().trim().toUpperCase(Locale.ROOT),
            request.nombreSolicitante().trim(),
            request.importe(),
            centro
        );

        SolicitudBeca guardada = solicitudRepository.save(nueva);
        return SolicitudBecaResponse.from(guardada);
    }

    @Transactional
    public SolicitudBecaResponse cambiarEstado(Long id, EstadoBeca nuevoEstado) {
        SolicitudBeca solicitud = solicitudRepository.findByIdConCentro(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada con id: " + id));

        EstadoBeca estadoActual = solicitud.getEstado();
        Set<EstadoBeca> permitidos = TRANSICIONES_PERMITIDAS.getOrDefault(estadoActual, Set.of());

        if (!permitidos.contains(nuevoEstado)) {
            throw new TransicionEstadoInvalidaException(
                "No se puede pasar de " + estadoActual + " a " + nuevoEstado
            );
        }

        solicitud.setEstado(nuevoEstado);
        return SolicitudBecaResponse.from(solicitud);
    }
}