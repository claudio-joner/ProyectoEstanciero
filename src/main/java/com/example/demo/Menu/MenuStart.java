package com.example.demo.Menu;

import com.example.demo.Model.Jugador;
import com.example.demo.Model.Partida;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.example.demo")
@EnableJpaRepositories(basePackages = "com.example.demo.Repositories")
@EntityScan(basePackages = "com.example.demo.Entities")
public class MenuStart {

    public static void main(String[] args) {

        ApplicationContext context = SpringApplication.run(MenuStart.class, args);
        MenuMetodos menuMetodos = context.getBean(MenuMetodos.class);
        Boolean jugarDenuevo = true;

        do {
            Partida partida = context.getBean(Partida.class); // Obtener la instancia administrada por Spring
            menuMetodos.setPartida(partida); // Establecer la partida en MenuMetodos
            menuMetodos.mostrarLogoEstanciero();
            menuMetodos.menuPrincipal();
            boolean seguirJugando = true;
            boolean terminada;

            do {
                Jugador jugador = menuMetodos.revisarTurno();
                menuMetodos.modoDeTurno(jugador);
                menuMetodos.mostrarTablero();
                // Se evalua una sola vez por turno: el metodo modifica el estado de los jugadores
                terminada = partida.estaTerminada(partida.getJugador());
                if (!terminada) {
                    seguirJugando = partida.quiereSeguirJugando();
                }
                menuMetodos.savePartida();
            } while (!terminada && seguirJugando);

            menuMetodos.mostrarResultados();
            jugarDenuevo = partida.quiereJugarNuevamente();
        } while (jugarDenuevo);


    }
}
