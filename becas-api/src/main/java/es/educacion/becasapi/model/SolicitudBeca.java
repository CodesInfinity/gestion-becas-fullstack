package es.educacion.becasapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_beca")
public class SolicitudBeca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_expediente", nullable = false, unique = true)
    private String codigoExpediente;

    @Column(name = "dni_solicitante", nullable = false, length = 9)
    private String dniSolicitante;

    @Column(name = "nombre_solicitante", nullable = false)
    private String nombreSolicitante;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBeca estado;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "centro_id", nullable = false)
    private CentroEducativo centroEducativo;

    protected SolicitudBeca() {}

    public SolicitudBeca(String codigoExpediente, String dniSolicitante, String nombreSolicitante,
                         BigDecimal importe, CentroEducativo centroEducativo) {
        this.codigoExpediente = codigoExpediente;
        this.dniSolicitante = dniSolicitante;
        this.nombreSolicitante = nombreSolicitante;
        this.importe = importe;
        this.estado = EstadoBeca.PENDIENTE;
        this.fechaRegistro = LocalDateTime.now();
        this.centroEducativo = centroEducativo;
    }

    public Long getId() { return id; }
    public String getCodigoExpediente() { return codigoExpediente; }
    public String getDniSolicitante() { return dniSolicitante; }
    public String getNombreSolicitante() { return nombreSolicitante; }
    public BigDecimal getImporte() { return importe; }
    public EstadoBeca getEstado() { return estado; }
    public void setEstado(EstadoBeca estado) { this.estado = estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public CentroEducativo getCentroEducativo() { return centroEducativo; }
}