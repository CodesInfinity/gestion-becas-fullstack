package es.educacion.becasapi.controller;

import es.educacion.becasapi.dto.CentroEducativoResponse;
import es.educacion.becasapi.service.SolicitudBecaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/centros")
public class CentroEducativoController {

    private final SolicitudBecaService service;

    public CentroEducativoController(SolicitudBecaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CentroEducativoResponse> listarCentros() {
        return service.listarCentros();
    }
}