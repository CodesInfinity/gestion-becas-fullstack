package es.educacion.becasapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "centros_educativos")
public class CentroEducativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_centro", nullable = false, unique = true, length = 8)
    private String codigoCentro;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "comunidad_autonoma", nullable = false)
    private String comunidadAutonoma;

    @OneToMany(mappedBy = "centroEducativo", fetch = FetchType.LAZY)
    private List<SolicitudBeca> solicitudes = new ArrayList<>();

    protected CentroEducativo() {}

    public CentroEducativo(String codigoCentro, String nombre, String comunidadAutonoma) {
        this.codigoCentro = codigoCentro;
        this.nombre = nombre;
        this.comunidadAutonoma = comunidadAutonoma;
    }

    public Long getId() { return id; }
    public String getCodigoCentro() { return codigoCentro; }
    public String getNombre() { return nombre; }
    public String getComunidadAutonoma() { return comunidadAutonoma; }
    public List<SolicitudBeca> getSolicitudes() { return solicitudes; }
}