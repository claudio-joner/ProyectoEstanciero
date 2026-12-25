package com.example.demo.Model;

import com.example.demo.Model.Enums.EstadoJugador;
import com.example.demo.Model.Enums.EstadoPartida;
import com.example.demo.Model.Enums.Peon;
import com.example.demo.Model.Enums.PerfilEnum;
import com.example.demo.Model.Enums.TipoCarta;
import com.example.demo.Model.Enums.TipoPartida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas de las reglas corregidas. Los codigos G se explican en analisis/ESTADO.md
 */
class ReglasDelJuegoTest {

    private Partida partida;
    private Tablero tablero;
    private Banco banco;
    private Jugador humano;
    private Jugador bot;

    @BeforeEach
    void setUp() {
        partida = new Partida();
        partida.reiniciarDatos();
        tablero = partida.getTable();
        banco = partida.getBanco();
        humano = new Jugador("Test");
        bot = new Jugador(35000, Peon.AZUL, 0, PerfilEnum.AGRESIVO, "bot");
    }

    private Escritura escritura(int posicion) {
        return (Escritura) tablero.getCasilleros().stream()
                .filter(c -> c.getPosicion() == posicion).findFirst().orElseThrow();
    }

    private Escritura asignar(int posicion, Jugador duenio) {
        Escritura escritura = escritura(posicion);
        escritura.setDuenio(duenio);
        duenio.getEscrituras().add(escritura);
        return escritura;
    }

    private void responder(Jugador jugador, String... respuestas) {
        jugador.setSc(new Scanner(String.join("\n", respuestas)));
    }

    // G1 y G11
    @Test
    void reiniciarDatosUsaTableroYBancoNuevos() {
        asignar(1, humano);

        partida.reiniciarDatos();

        assertNotSame(tablero, partida.getTable());
        assertSame(Tablero.getTableroInstance(), partida.getTable());
        assertSame(Banco.getBancoInstance(), partida.getBanco());
    }

    // G2
    @Test
    void ganaElUltimoAunqueLasQuiebrasSeanEnTurnosDistintos() {
        Jugador otroBot = new Jugador(35000, Peon.VERDE, 0, PerfilEnum.CONSERVADOR, "otro");
        partida.setTipoPartida(TipoPartida.BANCARROTA);
        partida.getJugador().addAll(List.of(humano, bot, otroBot));

        bot.setCuenta(-1);
        assertFalse(partida.estaTerminada(partida.getJugador()));
        assertEquals(EstadoJugador.QUIEBRA, bot.getEstado());

        otroBot.setCuenta(-1);
        assertTrue(partida.estaTerminada(partida.getJugador()));
        assertEquals(EstadoJugador.GANADOR, humano.getEstado());
        assertEquals(EstadoPartida.FINALIZADO, partida.getEstadoPartida());
        assertNotNull(partida.getFechaFinalizacion());
    }

    // G2
    @Test
    void siguienteJugadorSaltaLosQueQuebraron() {
        partida.getJugador().addAll(List.of(bot, humano));
        bot.setEstado(EstadoJugador.QUIEBRA);

        assertSame(humano, partida.getNextJugador());

        humano.setEstado(EstadoJugador.QUIEBRA);
        assertThrows(IllegalStateException.class, () -> partida.getNextJugador());
    }

    // G17
    @Test
    void enMontoMaximoTambienHayQuiebra() {
        Jugador otroBot = new Jugador(35000, Peon.VERDE, 0, PerfilEnum.CONSERVADOR, "otro");
        partida.setTipoPartida(TipoPartida.MONTOMAX);
        partida.setMontoVictoria(100000);
        partida.getJugador().addAll(List.of(humano, bot, otroBot));
        bot.setCuenta(-1);

        assertFalse(partida.estaTerminada(partida.getJugador()));
        assertEquals(EstadoJugador.QUIEBRA, bot.getEstado());

        otroBot.setCuenta(100000);
        assertTrue(partida.estaTerminada(partida.getJugador()));
        assertEquals(EstadoJugador.GANADOR, otroBot.getEstado());
    }

    @Test
    void noQuiebraSiPuedeCubrirLaDeudaVendiendo() {
        Escritura formosa = asignar(1, bot); // vale 1000
        bot.setCuenta(-900);
        assertFalse(bot.estaEnQuiebra());

        // Hipotecar no cambia lo que puede cubrir
        bot.setCuenta(bot.getCuenta() + formosa.getValorHipoteca());
        formosa.setEstadoHipoteca(true);
        assertFalse(bot.estaEnQuiebra());

        bot.setCuenta(-501);
        assertTrue(bot.estaEnQuiebra());
    }

    // G3
    @Test
    void mejorarCuestaDinero() {
        Escritura rioNegroSur = asignar(5, humano);
        asignar(6, humano);
        responder(humano, "0");

        humano.construirMejoras(banco);

        assertEquals(1, rioNegroSur.getCantChacras());
        assertEquals(34000, humano.getCuenta());
        assertEquals(31, banco.getCantidadChacras());
    }

    // G3
    @Test
    void laEstanciaSeCobraYDevuelveLasChacras() {
        Escritura rioNegroSur = asignar(5, humano);
        asignar(6, humano).setCantChacras(4);
        rioNegroSur.setCantChacras(4);
        banco.setCantidadChacras(24);
        responder(humano, "0");

        humano.construirMejoras(banco);

        assertEquals(1, rioNegroSur.getCantEstancias());
        assertEquals(0, rioNegroSur.getCantChacras());
        assertEquals(34000, humano.getCuenta());
        assertEquals(28, banco.getCantidadChacras());
        assertEquals(11, banco.getCantidadEstancias());
    }

    // G3
    @Test
    void noSeMejoraSinProvinciaCompletaNiSinSaldo() {
        Escritura rioNegroSur = asignar(5, humano);
        humano.construirMejoras(banco);
        assertEquals(0, rioNegroSur.getCantChacras());

        asignar(6, humano);
        humano.setCuenta(999);
        responder(humano, "0");
        humano.construirMejoras(banco);
        assertEquals(0, rioNegroSur.getCantChacras());
        assertEquals(999, humano.getCuenta());
    }

    // G16
    @Test
    void opcionesInvalidasSeVuelvenAPedir() {
        Escritura rioNegroSur = asignar(5, humano);
        asignar(6, humano);
        responder(humano, "abc", "9", "-1", "0");

        humano.construirMejoras(banco);

        assertEquals(1, rioNegroSur.getCantChacras());
    }

    // G4
    @Test
    void hipotecarPagaLaMitadYUnaSolaVez() {
        Escritura formosa = asignar(1, humano);
        responder(humano, "y", "0");

        assertTrue(humano.hipotecar());
        assertEquals(35450, humano.getCuenta()); // 500 menos el 10% de interes
        assertTrue(formosa.isEstadoHipoteca());

        assertFalse(humano.hipotecar());
        assertEquals(35450, humano.getCuenta());
    }

    @Test
    void levantarHipotecaCuestaElValorMasElDiezPorCiento() {
        Escritura formosa = asignar(1, humano);
        formosa.setEstadoHipoteca(true);
        responder(humano, "0", "0");

        assertTrue(humano.levantarHipoteca());
        assertEquals(34450, humano.getCuenta());
        assertFalse(formosa.isEstadoHipoteca());

        formosa.setEstadoHipoteca(true);
        humano.setCuenta(549);
        assertFalse(humano.levantarHipoteca());
        assertTrue(formosa.isEstadoHipoteca());
    }

    @Test
    void lasMejorasDebenSerParejas() {
        Escritura sur = asignar(5, humano);
        Escritura norte = asignar(6, humano);
        sur.setCantChacras(1);

        assertFalse(sur.permiteMejoraPareja());
        assertTrue(norte.permiteMejoraPareja());

        norte.setCantChacras(1);
        assertTrue(sur.permiteMejoraPareja());
    }

    @Test
    void elDuenioPresoNoCobraAlquilerPeroElDeVisitaSi() {
        Escritura formosa = asignar(1, humano);
        humano.marchePreso();
        assertEquals(0, formosa.CobrarAlquiler(bot));
        assertEquals(35000, bot.getCuenta());

        humano.setTurnoRetenido(0);
        assertEquals(40, formosa.CobrarAlquiler(bot));
        assertEquals(34960, bot.getCuenta());
    }

    @Test
    void lasPropiedadesDeQuienQuiebraVuelvenAlBanco() {
        Jugador otroBot = new Jugador(35000, Peon.VERDE, 0, PerfilEnum.CONSERVADOR, "otro");
        partida.setTipoPartida(TipoPartida.BANCARROTA);
        partida.getJugador().addAll(List.of(humano, bot, otroBot));
        Escritura formosa = asignar(1, bot);
        formosa.setCantChacras(1);
        banco.setCantidadChacras(31);
        banco.setCantidadPropiedades(28);
        bot.setCuenta(-5000);

        assertFalse(partida.estaTerminada(partida.getJugador()));

        assertNull(formosa.getDuenio());
        assertTrue(bot.getEscrituras().isEmpty());
        assertEquals(32, banco.getCantidadChacras());
        assertEquals(29, banco.getCantidadPropiedades());
    }

    @Test
    void ganaQuienTieneTodasLasPropiedades() {
        partida.setTipoPartida(TipoPartida.BANCARROTA);
        partida.getJugador().addAll(List.of(humano, bot));
        for (Casillero casillero : tablero.getCasilleros()) {
            if (casillero instanceof Escritura escritura) bot.getEscrituras().add(escritura);
            if (casillero instanceof Servicio servicio) bot.getServicios().add(servicio);
        }

        assertTrue(partida.estaTerminada(partida.getJugador()));
        assertEquals(EstadoJugador.GANADOR, bot.getEstado());
    }

    // G5
    @Test
    void noSePuedeComprarSinSaldo() {
        humano.setPosicion(1);
        humano.setCuenta(999);

        assertFalse(humano.Comprar(escritura(1), banco));

        assertNull(escritura(1).getDuenio());
        assertEquals(999, humano.getCuenta());
    }

    // G19
    @Test
    void venderPagaLasMejorasYLasDevuelveAlBanco() {
        Escritura rioNegroSur = asignar(5, humano); // vale 2000, cada chacra 1000
        rioNegroSur.setCantChacras(2);
        banco.setCantidadChacras(30);
        responder(humano, "e", "0");

        assertTrue(humano.Vender(tablero.getCasilleros(), banco));

        assertEquals(38000, humano.getCuenta()); // 2000 de la escritura y la mitad de las chacras
        assertEquals(32, banco.getCantidadChacras());
        assertEquals(0, rioNegroSur.getCantChacras());
        assertNull(rioNegroSur.getDuenio());
        assertTrue(humano.getEscrituras().isEmpty());
    }

    @Test
    void venderHipotecadaDescuentaLaHipoteca() {
        Escritura formosa = asignar(1, humano);
        formosa.setEstadoHipoteca(true);
        responder(humano, "e", "0");

        assertTrue(humano.Vender(tablero.getCasilleros(), banco));

        assertEquals(35500, humano.getCuenta());
        assertFalse(formosa.isEstadoHipoteca());
    }

    // G15
    @Test
    void sePuedeElegirUnaOpcionDeDosDigitos() {
        for (int posicion : new int[]{1, 2, 3, 5, 6, 9, 11, 13, 17, 19, 20}) {
            asignar(posicion, humano);
        }
        responder(humano, "e", "10");

        assertTrue(humano.Vender(tablero.getCasilleros(), banco));

        assertEquals(10, humano.getEscrituras().size());
        assertNull(escritura(20).getDuenio());
    }

    // G14
    @Test
    void laEscrituraHipotecadaNoCobraAlquiler() {
        Escritura formosa = asignar(1, humano);
        formosa.setEstadoHipoteca(true);

        assertEquals(0, formosa.CobrarAlquiler(bot));
        assertEquals(35000, bot.getCuenta());
        assertEquals(35000, humano.getCuenta());
    }

    // G6
    @Test
    void losMazosSeMezclan() {
        List<String> original = new Destino().GenerarMazo().stream().map(Carta::getAccion).toList();
        List<String> mezclado = tablero.getListaDestino().stream().map(Carta::getAccion).toList();

        assertEquals(original.size(), mezclado.size());
        assertNotEquals(original, mezclado);
    }

    // G7
    @Test
    void laCartaPagaSiPasaPorLaSalida() {
        Carta bodega = new Carta(TipoCarta.SUERTE, "Paseo hasta la Bodega", 16, "AvanzarCasillero");

        humano.setPosicion(36);
        new Suerte().AvanzarCasillero(bodega, humano);
        assertEquals(40000, humano.getCuenta());

        humano.setPosicion(15);
        new Suerte().AvanzarCasillero(bodega, humano);
        assertEquals(40000, humano.getCuenta());
    }

    // G7 y G18: la salida se cobra una sola vez
    @Test
    void laCartaHastaLaSalidaPagaUnaSolaVez() {
        tablero.getListaSuerte().push(new Carta(TipoCarta.SUERTE, "Siga hasta la salida", 0, "AvanzarCasillero"));
        humano.setPosicion(36);

        tablero.resolverCasillero(humano, banco);

        assertEquals(0, humano.getPosicion());
        assertEquals(40000, humano.getCuenta());
    }

    // G18
    @Test
    void seResuelveElCasilleroAlQueLlevaLaCarta() {
        asignar(33, bot); // Cordoba Centro, alquiler 450
        tablero.getListaSuerte().push(new Carta(TipoCarta.SUERTE, "Vuelva tres pasos", 3, "Retroceder"));
        humano.setPosicion(36);

        tablero.resolverCasillero(humano, banco);

        assertEquals(33, humano.getPosicion());
        assertEquals(34550, humano.getCuenta());
        assertEquals(35450, bot.getCuenta());
    }

    // G8
    @Test
    void laCartaMarchePresoRetieneAlJugador() {
        new Destino().marcharPreso(humano);

        assertEquals(14, humano.getPosicion());
        assertEquals(4, humano.getTurnoRetenido());
    }

    // G13
    @Test
    void quienVaPresoConDobleNoVuelveATirar() {
        Dado dado = mock(Dado.class);
        when(dado.tirarDados()).thenReturn(8);
        when(dado.compararValores()).thenReturn(true);
        tablero.setDado(dado);
        humano.setPosicion(27); // 27 + 8 = 35, Marche Preso

        tablero.jugar(humano, banco);

        assertEquals(14, humano.getPosicion());
        assertEquals(4, humano.getTurnoRetenido());
        verify(dado, times(1)).tirarDados();
    }

    // G10
    @Test
    void elBotConstruyeConLaProvinciaCompleta() {
        Escritura sur = asignar(5, bot);
        Escritura norte = asignar(6, bot);

        bot.getPerfil().construirMejoras(bot);

        assertEquals(1, sur.getCantChacras());
        assertEquals(1, norte.getCantChacras());
        assertEquals(33000, bot.getCuenta());
        assertEquals(30, banco.getCantidadChacras());
    }

    // G10
    @Test
    void elBotConservadorNoConstruyeSiSuperaElTreintaPorCiento() {
        Jugador conservador = new Jugador(3000, Peon.VERDE, 0, PerfilEnum.CONSERVADOR, "conservador");
        Escritura sur = asignar(5, conservador);
        asignar(6, conservador);

        conservador.getPerfil().construirMejoras(conservador);

        assertEquals(0, sur.getCantChacras());
        assertEquals(3000, conservador.getCuenta());
    }

    // Antes provocaba StackOverflowError
    @Test
    void toStringYHashCodeTerminan() {
        asignar(1, humano);

        assertDoesNotThrow(() -> humano.toString());
        assertDoesNotThrow(() -> humano.hashCode());
    }
}
