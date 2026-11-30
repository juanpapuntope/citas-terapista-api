package pe.edu.senati.citas_terapista_api.cita.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Immutable;
import pe.edu.senati.citas_terapista_api.cliente.entity.Cliente;
import pe.edu.senati.citas_terapista_api.servicio.entity.Servicio;
import pe.edu.senati.citas_terapista_api.terapista.entity.Terapista;

/** Entidad de solo lectura mapeada a la tabla citas. */
@Entity
@Immutable
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "terapista_id", nullable = false)
    private Terapista terapista;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "recepcionista_id")
    private Long recepcionistaId;

    @Column(name = "hora_programada", nullable = false)
    private LocalDateTime horaProgramada;

    @Column(name = "hora_inicio")
    private LocalDateTime horaInicio;

    @Column(name = "hora_fin")
    private LocalDateTime horaFin;

    @Column(nullable = false, length = 12)
    private String estado;

    @Column
    private Integer valoracion;

    public Cita() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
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

    public Long getRecepcionistaId() {
        return recepcionistaId;
    }

    public void setRecepcionistaId(Long recepcionistaId) {
        this.recepcionistaId = recepcionistaId;
    }

    public LocalDateTime getHoraProgramada() {
        return horaProgramada;
    }

    public void setHoraProgramada(LocalDateTime horaProgramada) {
        this.horaProgramada = horaProgramada;
    }

    public LocalDateTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalDateTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalDateTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalDateTime horaFin) {
        this.horaFin = horaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getValoracion() {
        return valoracion;
    }

    public void setValoracion(Integer valoracion) {
        this.valoracion = valoracion;
    }
}
