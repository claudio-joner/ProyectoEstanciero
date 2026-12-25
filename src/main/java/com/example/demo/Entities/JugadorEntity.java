package com.example.demo.Entities;

import com.example.demo.Model.Enums.EstadoJugador;
import com.example.demo.Model.Enums.Peon;
import com.example.demo.Model.Enums.PerfilEnum;
import com.example.demo.Model.Enums.TipoCarta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "jugadores")
@Data
public class JugadorEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "peon")
    @Enumerated(EnumType.STRING)
    private Peon peon;

    @Column(name = "perfil")
    @Enumerated(EnumType.STRING)
    private PerfilEnum perfilEnum;

    @Column(name = "estado")
    @Enumerated(EnumType.STRING)
    private EstadoJugador estado;

    @Column(name = "turno_retenido")
    private Integer turnoRetenido;

    @Column(name = "turno")
    private Integer turno;

    @Column(name = "cuenta")
    private Integer cuenta;

    @Column(name = "es_bot")
    private boolean bot;

    @Column(name = "posicion")
    private Integer posicion;

    @OneToMany(mappedBy = "duenio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EscrituraEntity> escrituras;

    @OneToMany(mappedBy = "duenio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServicioEntity> servicios;

    // Mazo del que proviene la carta para salir de la comisaria, o null si no la tiene
    @Column(name = "carta_salida")
    @Enumerated(EnumType.STRING)
    private TipoCarta cartaSalida;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "id_partida", referencedColumnName = "id")
    private PartidaEntity partida;

}
