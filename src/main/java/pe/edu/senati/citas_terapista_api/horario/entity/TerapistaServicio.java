package pe.edu.senati.citas_terapista_api.horario.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import pe.edu.senati.citas_terapista_api.servicio.entity.Servicio;
import pe.edu.senati.citas_terapista_api.terapista.entity.Terapista;

/** Entidad de solo lectura mapeada a la tabla terapista_servicios. */
@Entity
@Immutable
@Table(name = "terapista_servicios")
public class TerapistaServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "terapista_id", nullable = false)
    private Terapista terapista;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    public TerapistaServicio() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Terapista getTerapista() {
        return terapista;
    }

    public void setTerapista(Terapista terapista) {
        this.terapista = terapista;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }
}
