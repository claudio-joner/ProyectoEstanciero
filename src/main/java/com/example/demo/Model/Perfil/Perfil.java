package com.example.demo.Model.Perfil;

import com.example.demo.Model.Casillero;
import com.example.demo.Model.Escritura;
import com.example.demo.Model.Enums.Provincia;
import com.example.demo.Model.Jugador;

import java.util.List;

public interface Perfil {
    boolean esPreferida(Provincia provincia);
    void iniciarProvPreferidas();
    void construirMejora(Casillero casillero, Jugador jugador);
    <T extends Casillero> boolean comprarPropiedad(T casillero,Jugador jugador);
    <T extends Casillero> boolean comprarPorPreferenciaPropiedadV2(T casillero,Jugador jugador);
    <T extends Casillero> boolean comprarFueraDePreferenciaPropiedad(T casillero,Jugador jugador);
    void  contarEscriturasAdquiridasPorZona(Escritura escritura);

    /**
     * Regla propia de cada perfil para decidir si gasta en una mejora
     */
    boolean convieneConstruir(Escritura escritura);

    /**
     * Intenta una mejora en cada escritura del bot que tenga la provincia completa
     */
    default void construirMejoras(Jugador jugador){
        for (Escritura escritura : jugador.getEscrituras()){
            if (escritura.ProvinciaCompleta(escritura) && escritura.permiteMejoraPareja() && convieneConstruir(escritura)){
                construirMejora(escritura, jugador);
            }
        }
    }

    /**
     * Recalcula los contadores a partir de las propiedades del jugador.
     * Se usa en un perfil recien creado, al cargar una partida.
     */
    default void restaurarContadores(Jugador jugador){
        for (Escritura escritura : jugador.getEscrituras()){
            contarEscriturasAdquiridasPorZona(escritura);
        }
    }

}
