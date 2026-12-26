package com.example.demo.Model;

import com.example.demo.Menu.MenuHelpers.LetterByLetterPrinter;
import com.example.demo.Model.Enums.EstadoJugador;
import com.example.demo.Model.Enums.EstadoPartida;
import com.example.demo.Model.Enums.TipoPartida;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Data
@Component
public class Partida {
    private long Id;
    private Tablero table = Tablero.getTableroInstance();
    private Banco banco = Banco.getBancoInstance();
    private ArrayList<Jugador> jugador;
    private Scanner scanner;
    private static final String YES_NO_REGEX = "[yYnN]";
    private static final int CANTIDAD_PROPIEDADES = 29; // 22 escrituras y 7 servicios
    private int montoVictoria;
    private EstadoPartida estadoPartida;
    private TipoPartida tipoPartida;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaFinalizacion;
    private Integer turno;
    String ANSI_RESET = "\u001B[0m";

    public Partida() {
        scanner = new Scanner(System.in);
        montoVictoria = 0;
        jugador = new ArrayList<>();
        fechaCreacion = LocalDateTime.now();
        estadoPartida = EstadoPartida.ENJUEGO;
        turno = 0;
    }

    /**
     * Carga los datos de una partida guardada
     * @param partida
     */
    public void loadPartida(Partida partida) {
        this.Id = partida.Id;
        this.jugador = partida.jugador;
        this.estadoPartida = partida.estadoPartida;
        this.tipoPartida = partida.tipoPartida;
        this.fechaCreacion = partida.fechaCreacion;
        this.fechaFinalizacion = partida.fechaFinalizacion;
        this.montoVictoria = partida.montoVictoria;
        this.turno = partida.turno;
        // Se toman los mismos objetos: los casilleros del tablero son las propiedades de los jugadores
        this.table = partida.table;
        this.banco = partida.banco;
    }
    public void reiniciarDatos(){
        table.reiniciarTablero();
        table = Tablero.getTableroInstance();
        banco.reiniciarBanco();
        banco = Banco.getBancoInstance();
        estadoPartida = EstadoPartida.ENJUEGO;
        tipoPartida = null;
        fechaCreacion = LocalDateTime.now();
        fechaFinalizacion = null;
        Id = 0;
        jugador.clear();
        montoVictoria = 0;
        turno = 0;
    }

    public Boolean quiereSeguirJugando() {
        Boolean answer = false;
        do {
            System.out.println("¿Quieres continuar la partida? (y/n)");
            String input = scanner.next();
            answer = getYesNoAnswer(input);
        } while (answer == null);
        if(!answer)
        {
            fechaFinalizacion = LocalDateTime.now();
        }
        return answer;
    }

    /**
     * Evalua las quiebras y si hay un ganador. Modifica el estado de los jugadores,
     * por lo que se debe llamar una sola vez por turno.
     * La quiebra se aplica en los dos modos de juego; en Monto Maximo tambien gana quien llega al monto.
     */
    public boolean estaTerminada(ArrayList<Jugador> jugadores) {
        ArrayList<Jugador> enJuego = new ArrayList<>();
        for (Jugador jugador : jugadores)
        {
            if(jugador.getEstado() != EstadoJugador.VIVO) continue;

            if(jugador.estaEnQuiebra())
            {
                jugador.setEstado(EstadoJugador.QUIEBRA);
                jugador.entregarPropiedades(banco);
                LetterByLetterPrinter.println("¡"+ jugador.getNombreWhitColor() + ANSI_RESET + " quedo en Bancarrota!");
                continue;
            }
            if(!jugador.getBot())
            {
                // Con saldo negativo puede hipotecar hasta cubrirlo o hasta que no quiera seguir
                while (jugador.getCuenta() < 0 && jugador.hipotecar());
            }
            enJuego.add(jugador);
        }

        if(enJuego.isEmpty())
        {
            finalizar();
            return true;
        }
        if(enJuego.size() == 1 && jugadores.size() > 1)
        {
            declararGanador(enJuego.get(0));
            return true;
        }
        // Terrateniente: gana quien es dueño de todas las propiedades
        for (Jugador jugador : enJuego)
        {
            if(jugador.getEscrituras().size() + jugador.getServicios().size() == CANTIDAD_PROPIEDADES)
            {
                declararGanador(jugador);
                return true;
            }
        }
        if(tipoPartida == TipoPartida.MONTOMAX)
        {
            for (Jugador jugador : enJuego)
            {
                if(jugador.calcularPatrimonio() >= montoVictoria)
                {
                    declararGanador(jugador);
                    return true;
                }
            }
        }
        return false;
    }

    private void declararGanador(Jugador jugador) {
        jugador.setEstado(EstadoJugador.GANADOR);
        LetterByLetterPrinter.println("¡Felicidades " + jugador.getNombreWhitColor() + ANSI_RESET + " sos el ganador!");
        finalizar();
    }

    private void finalizar() {
        fechaFinalizacion = LocalDateTime.now();
        estadoPartida = EstadoPartida.FINALIZADO;
    }

    public Boolean quiereJugarNuevamente() {
       Boolean answer = false;
           do {
                System.out.println("¿Quieres volver a jugar? (y/n)");
                String input = scanner.next();
                answer = getYesNoAnswer(input);
            } while (answer == null);
           if(answer)
           {
               reiniciarDatos();
           }
           else System.out.println("¡Gracias por jugar!");
        return answer;
    }
    private static Boolean getYesNoAnswer(String input) {
        Pattern pattern = Pattern.compile(YES_NO_REGEX);
        if(pattern.matcher(input).matches()) {
            if (input.toLowerCase().equals("y")) {
                return true;
            } else return false;
        }
        System.out.println("Por favor ingrese y,Y or N,n");
        return null;
    }

    /**
     * Metodo que gestiona los turnos
     * @return Devuelve el siguiente jugador
     */
    public Jugador getNextJugador() {
        for (int i = 0; i < this.jugador.size(); i++) {
            Jugador jugador = this.jugador.get(this.turno);
            this.turno++;
            if (this.turno >= this.jugador.size()) this.turno = 0;
            if (jugador.getEstado() == EstadoJugador.VIVO) return jugador;
        }
        throw new IllegalStateException("No quedan jugadores en juego");
    }

    /**
     * Metodo que devuelve al ultimo jugador, se utiliza para imprimir informacion en pantalla
     * @return Devuelve el ultima jugador que jugo
     */
    public Jugador getPrevioJugador() {
        int previousIndex = this.turno - 1;
        if (previousIndex < 0) {
            previousIndex = this.jugador.size() - 1;
        }
        return this.jugador.get(previousIndex);
    }

}
