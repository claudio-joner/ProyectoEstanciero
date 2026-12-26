# Diagramas

Representan el código actual, incluidos sus defectos de diseño. Son imágenes SVG: se abren en cualquier navegador y se pueden ampliar sin perder calidad.

**Cómo leerlos**

- Triángulo con línea continua: herencia. Con línea punteada: implementación de una interfaz.
- Rombo lleno: composición. Rombo vacío: agregación.
- Flecha simple: asociación. Flecha punteada: dependencia.
- `+` público, `-` privado, `~` visible en el paquete.

Se omiten getters, setters, constructores, constantes de consola y métodos auxiliares. Las líneas entre `Escritura` o `Servicio` y `Jugador` son bidireccionales en el código: el jugador también guarda la lista de sus propiedades.

## 1. Núcleo del juego

![Núcleo del juego](diagramas/01-nucleo-del-juego.svg)

## 2. Perfiles de los bots

![Perfiles de los bots](diagramas/02-perfiles-strategy.svg)

## 3. Cartas de Suerte y Destino

![Cartas](diagramas/03-cartas.svg)

## 4. Servicio, repositorios y entidades

![Persistencia](diagramas/04-persistencia.svg)

## 5. Enumeraciones

![Enumeraciones](diagramas/05-enumeraciones.svg)

## 6. Arquitectura

La línea roja marca una dependencia a corregir: el modelo no debería conocer la consola.

![Arquitectura](diagramas/06-arquitectura.svg)

## Diferencias con el diagrama anterior

`image/Diagrama_De_Clases.png` quedó desactualizado:

- Muestra `Suerte` y `Destino` como casilleros. En el código heredan de `Tarjeta`.
- Muestra que `Jugadores` implementa `IPerfil`. En el código, `Jugador` tiene un `Perfil`.
- Ubica a los jugadores dentro de `Tablero`. Hoy pertenecen a `Partida`.
- No incluye `Tarjeta`, los servicios, los repositorios ni las entidades.
