package com.JeanEsguerra.atiende.ticket.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_nombre", nullable = false, length = 100)
    private String clienteNombre;

    @Column(name = "cliente_contacto", nullable = false, length = 120)
    private String clienteContacto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CanalTicket canal;

    @Column(nullable = false, length = 2000)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTicket estado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrioridadTicket prioridad;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Sentimiento sentimiento;

    @Column(length = 500)
    private String resumen;

    @Column(name = "numero_pedido")
    private Integer numeroPedido;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_ia", nullable = false, length = 20)
    private EstadoIA estadoIA = EstadoIA.PENDIENTE;

    @Column(name = "intentos_ia", nullable = false)
    private int intentosIA;

    public Ticket() {
    }

    public Ticket(Long id, String clienteNombre, String clienteContacto, CanalTicket canal, String mensaje,
            EstadoTicket estado, PrioridadTicket prioridad, LocalDateTime fechaCreacion,
            LocalDateTime fechaActualizacion) {
        this(id, clienteNombre, clienteContacto, canal, mensaje, estado, prioridad, null, null, null, null,
                fechaCreacion, fechaActualizacion);
    }

    public Ticket(Long id, String clienteNombre, String clienteContacto, CanalTicket canal, String mensaje,
            EstadoTicket estado, PrioridadTicket prioridad, Categoria categoria, Sentimiento sentimiento,
            String resumen, Integer numeroPedido, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.clienteNombre = clienteNombre;
        this.clienteContacto = clienteContacto;
        this.canal = canal;
        this.mensaje = mensaje;
        this.estado = estado;
        this.prioridad = prioridad;
        this.categoria = categoria;
        this.sentimiento = sentimiento;
        this.resumen = resumen;
        this.numeroPedido = numeroPedido;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    @PrePersist
    void alCrear() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = fechaCreacion;
        if (estadoIA == null) {
            estadoIA = EstadoIA.PENDIENTE;
        }
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }
}
