package com.example.demo.services.impl;

import com.example.demo.Entities.EscrituraEntity;
import com.example.demo.Entities.JugadorEntity;
import com.example.demo.Entities.PartidaEntity;
import com.example.demo.Entities.ServicioEntity;
import com.example.demo.Model.Casillero;
import com.example.demo.Model.Enums.Peon;
import com.example.demo.Model.Enums.PerfilEnum;
import com.example.demo.Model.Enums.TipoCarta;
import com.example.demo.Model.Enums.TipoPartida;
import com.example.demo.Model.Escritura;
import com.example.demo.Model.Jugador;
import com.example.demo.Model.Partida;
import com.example.demo.Model.Perfil.PerfilConservador;
import com.example.demo.Model.Servicio;
import com.example.demo.Repositories.EscrituraRepositoryJpa;
import com.example.demo.Repositories.JugadorRepositoryJpa;
import com.example.demo.Repositories.PartidaRepositoryJpa;
import com.example.demo.Repositories.ServicioRepositoryJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Guardado y carga de partidas con repositorios simulados (no necesita base de datos)
 */
class PartidaServiceImplTest {

    private PartidaServiceImpl service;
    private PartidaEntity guardada;
    private long proximoId;

    private Partida partida;
    private Jugador humano;
    private Jugador bot;

    @BeforeEach
    void setUp() {
        PartidaRepositoryJpa partidas = mock(PartidaRepositoryJpa.class);
        JugadorRepositoryJpa jugadores = mock(JugadorRepositoryJpa.class);
        EscrituraRepositoryJpa escrituras = mock(EscrituraRepositoryJpa.class);
        ServicioRepositoryJpa servicios = mock(ServicioRepositoryJpa.class);
        proximoId = 1;

        when(partidas.save(any(PartidaEntity.class))).thenAnswer(llamada -> {
            guardada = llamada.getArgument(0);
            asignarIds(guardada);
            return guardada;
        });
        when(partidas.findById(any())).thenAnswer(llamada -> Optional.of(guardada));
        when(jugadores.findByPartidaOrderByTurnoDescIdAsc(any()))
                .thenAnswer(llamada -> llamada.<PartidaEntity>getArgument(0).getJugador());
        when(escrituras.findByDuenio(any()))
                .thenAnswer(llamada -> llamada.<JugadorEntity>getArgument(0).getEscrituras());
        when(servicios.findByDuenio(any()))
                .thenAnswer(llamada -> llamada.<JugadorEntity>getArgument(0).getServicios());

        service = new PartidaServiceImpl(partidas, new ModelMapper(), jugadores, servicios, escrituras);

        partida = new Partida();
        partida.reiniciarDatos();
        partida.setTipoPartida(TipoPartida.BANCARROTA);
        humano = new Jugador("Test");
        humano.setTurno(9);
        bot = new Jugador(20000, Peon.AZUL, 3, PerfilEnum.CONSERVADOR, "bot");
        bot.setTurno(5);
        partida.getJugador().add(humano);
        partida.getJugador().add(bot);
    }

    // Simula los ids que genera la base
    private void asignarIds(PartidaEntity entity) {
        if (entity.getId() == null) entity.setId(proximoId++);
        if (entity.getBanco().getId() == null) entity.getBanco().setId(proximoId++);
        for (JugadorEntity jugador : entity.getJugador()) {
            if (jugador.getId() == null) jugador.setId(proximoId++);
            for (EscrituraEntity escritura : jugador.getEscrituras()) {
                if (escritura.getId() == null) escritura.setId(proximoId++);
            }
            for (ServicioEntity servicio : jugador.getServicios()) {
                if (servicio.getId() == null) servicio.setId(proximoId++);
            }
        }
    }

    private Casillero casillero(Partida partida, int posicion) {
        return partida.getTable().getCasilleros().stream()
                .filter(c -> c.getPosicion() == posicion).findFirst().orElseThrow();
    }

    private void repartirPropiedades() {
        Escritura rioNegro = (Escritura) casillero(partida, 5);
        rioNegro.setDuenio(humano);
        rioNegro.setCantChacras(2);
        humano.getEscrituras().add(rioNegro);
        Servicio ferrocarril = (Servicio) casillero(partida, 12);
        ferrocarril.setDuenio(bot);
        bot.getServicios().add(ferrocarril);
    }

    // G1 y G12: guardar no reemplaza los objetos de la partida en curso
    @Test
    void guardarConservaLaPartidaEnMemoria() {
        repartirPropiedades();
        Object perfil = bot.getPerfil();

        assertSame(partida, service.savePartida(partida));

        assertSame(humano, partida.getJugador().get(0));
        assertSame(humano, ((Escritura) casillero(partida, 5)).getDuenio());
        assertSame(perfil, bot.getPerfil());
        assertNotNull(humano.getId());
        assertNotNull(humano.getEscrituras().get(0).getId());
    }

    // Guardar dos veces debe actualizar las mismas filas, no crear otras
    @Test
    void guardarDosVecesUsaLosMismosIds() {
        repartirPropiedades();
        service.savePartida(partida);
        Long idPartida = guardada.getId();
        Long idBanco = guardada.getBanco().getId();
        Long idEscritura = guardada.getJugador().get(0).getEscrituras().get(0).getId();

        service.savePartida(partida);

        assertEquals(idPartida, guardada.getId());
        assertEquals(idBanco, guardada.getBanco().getId());
        assertEquals(idEscritura, guardada.getJugador().get(0).getEscrituras().get(0).getId());
    }

    // G1, G9, G11 y G12
    @Test
    void cargarRecuperaDueniosMejorasBancoCartaYContadores() {
        repartirPropiedades();
        partida.getBanco().setCantidadChacras(30);
        partida.getBanco().setCantidadEstancias(7);
        humano.setCuenta(1234);
        humano.setSalirComisaria(partida.getTable().retirarCartaSalida(TipoCarta.DESTINO));
        partida.setTurno(1);
        service.savePartida(partida);

        Partida cargada = new Partida();
        cargada.loadPartida(service.getPartidaById(1L));

        Jugador humanoCargado = cargada.getJugador().get(0);
        Jugador botCargado = cargada.getJugador().get(1);
        Escritura rioNegro = (Escritura) casillero(cargada, 5);

        assertEquals(1, cargada.getTurno());
        assertEquals(1234, humanoCargado.getCuenta());
        assertSame(humanoCargado, rioNegro.getDuenio());
        assertSame(rioNegro, humanoCargado.getEscrituras().get(0));
        assertEquals(2, rioNegro.getCantChacras());
        assertSame(botCargado, ((Servicio) casillero(cargada, 12)).getDuenio());
        assertEquals(30, cargada.getBanco().getCantidadChacras());
        assertEquals(7, cargada.getBanco().getCantidadEstancias());

        // La carta la tiene el jugador y ya no esta en el mazo
        assertNotNull(humanoCargado.getSalirComisaria());
        assertNull(cargada.getTable().retirarCartaSalida(TipoCarta.DESTINO));

        PerfilConservador perfil = (PerfilConservador) botCargado.getPerfil();
        assertEquals(1, perfil.getCantidadPropiedadesTotales());
        assertSame(cargada.getBanco(), perfil.getBanco());
    }
}
