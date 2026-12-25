package com.example.demo.Model;

import com.example.demo.Menu.MenuHelpers.LetterByLetterPrinter;

import java.util.List;

public abstract class Tarjeta {
    abstract List<Carta> GenerarMazo();


    public void Avanzar(Carta carta, Jugador jugador)
    {
        int cantAvance = 0;
        cantAvance = carta.getCantidad();
        jugador.setPosicion(jugador.getPosicion()+cantAvance);

        System.out.println(carta.getAccion());
    }
    public void Retroceder(Carta carta, Jugador jugador)
    {
        int cantRetr = 0;
        cantRetr = carta.getCantidad();
        jugador.setPosicion(jugador.getPosicion()-cantRetr);

        System.out.println(carta.getAccion());
    }
    public void AvanzarCasillero(Carta carta, Jugador jugador)
    {
        int posicion = 0;
        posicion = carta.getCantidad();

        //Si el destino esta detras del jugador, tiene q dar toda la vuelta, osea, paso por la salida (+5000).
        // Cuando el destino es la propia Salida (0) no se paga aca: lo paga la accion de ese casillero.
        if (posicion != 0 && posicion < jugador.getPosicion()){
            jugador.pasarXSalida();
        }
        jugador.setPosicion(posicion);

        System.out.println(carta.getAccion());
    }
    public void RetrocederCasillero(Carta carta, Jugador jugador)
    {
        int posicion = 0;
        posicion = carta.getCantidad();
        jugador.setPosicion(posicion);

        System.out.println(carta.getAccion());
    }
    public void Cobrar(Carta carta, Jugador jugador)
    {
        int cantCobrar = 0;
        cantCobrar = carta.getCantidad();
        jugador.setCuenta(jugador.getCuenta()+cantCobrar);
        System.out.println(carta.getAccion());

    }
    public void Pagar(Carta carta, Jugador jugador)
    {
        int cantPagar = 0;
        cantPagar = carta.getCantidad();
        jugador.setCuenta(jugador.getCuenta()-cantPagar);

        System.out.println(carta.getAccion());
    }

    //ver carta12 y carta14 de Suerte para entender pq es asi este metodo
    public void PagarEnElMomento(Carta carta, Jugador jugador){
        int cantPagar = 0;

        int acumChacras = 0;
        int acumEstancias = 0;
        int costoXChacra = carta.getCantidad();

        for (Escritura e : jugador.getEscrituras()){
            acumChacras += e.getCantChacras();
            acumEstancias += e.getCantEstancias();
        };

        cantPagar = acumChacras * costoXChacra + acumEstancias * 3000;

        jugador.setCuenta(jugador.getCuenta()-cantPagar);

        System.out.println(carta.getAccion());
    }
    public void marcharPreso(Jugador jugador)
    {
        jugador.marchePreso(); //Lo lleva a la comisaria y lo retiene
        System.out.println("Marche Preso");
    }
    public void salirComisaria(Jugador jugador, Carta carta)
    {
        if(jugador.getSalirComisaria() == null)
        {
            jugador.setSalirComisaria(carta);
        }
        else LetterByLetterPrinter.println("Ya tiene la carta");

        LetterByLetterPrinter.println("Salir de comisaria mas tarde");
    }
}
