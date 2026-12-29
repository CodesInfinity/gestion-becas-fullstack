package es.educacion.becasapi.controller;

import es.educacion.becasapi.dto.CambiarEstadoRequest;
import es.educacion.becasapi.dto.CrearSolicitudRequest;
import es.educacion.becasapi.dto.SolicitudBecaResponse;
import es.educacion.becasapi.model.EstadoBeca;
import es.educacion.becasapi.service.SolicitudBecaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/solicitudes")
public class SolicitudBecaController {

    private final SolicitudBecaService service;

    public SolicitudBecaController(SolicitudBecaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<SolicitudBecaResponse> listar(
        @RequestParam(required = false) EstadoBeca estado,
        @PageableDefault(size = 5, sort = "fechaRegistro", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return service.listarSolicitudes(estado, pageable);
    }

    @GetMapping("/{id}")
    public SolicitudBecaResponse obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<SolicitudBecaResponse> crear(@Valid @RequestBody CrearSolicitudRequest request) {
        SolicitudBecaResponse creada = service.crearSolicitud(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(creada.id())
            .toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @PatchMapping("/{id}/estado")
    public SolicitudBecaResponse cambiarEstado(
        @PathVariable Long id,
        @Valid @RequestBody CambiarEstadoRequest request
    ) {
        return service.cambiarEstado(id, request.estado());
    }
}