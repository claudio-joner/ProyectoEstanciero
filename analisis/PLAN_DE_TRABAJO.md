# Plan de trabajo

Primero lograr que arranque, después corregir las reglas y recién al final rediseñar. Cada etapa se cierra cuando cumple su criterio. El detalle para marcar está en [TAREAS.md](TAREAS.md).

| Etapa | Objetivo | Resuelve | Criterio de cierre |
|---|---|---|---|
| 0. Diagnóstico | Confirmar el análisis ejecutando | Dudas de B1 y B5 | Hay una salida real de compilación y pruebas |
| 1. Arranque | Compilar e iniciar en una PC limpia | B1 a B5 | Compila, las pruebas pasan y aparece el menú |
| 2. Partida coherente | Un solo tablero, un solo banco y guardado fiel | G1, G9, G11, G12 | Una partida guardada y cargada conserva dueños, saldos, mejoras y cartas |
| 3. Dinero y final | Corregir la economía y el cierre de partida | G2 a G5, G14, G17, G19 | Se completan una partida por monto y otra por bancarrota |
| 4. Reglas restantes | Cartas, dobles, bots y validaciones | G6 a G8, G10, G13, G15, G16, G18 | Cada código G tiene su prueba y pasa |
| 5. Calidad | Aplicar las mejoras de diseño | [MEJORAS.md](MEJORAS.md) | El modelo no depende de la consola y hay informe de cobertura |
| 6. Cierre | Limpiar el repositorio y la documentación | README, archivos viejos | Alguien nuevo lo ejecuta siguiendo el README |

## Forma de trabajo por tarea

1. Elegir una tarea de `TAREAS.md`.
2. Escribir una prueba que muestre el error.
3. Corregir con el menor cambio posible.
4. El usuario ejecuta las pruebas, o autoriza su ejecución.
5. Actualizar `TAREAS.md` y, si corresponde, los diagramas.
6. Proponer el commit y esperar la confirmación. El push lo hace siempre el usuario.

## Decisiones tomadas

- **Base de datos:** PostgreSQL, que el usuario ya tiene instalado. Reemplaza a SQL Server.

- **Reglas del juego:** las de Wikipedia, por indicación del usuario. El detalle y lo que falta está en [REGLAS.md](REGLAS.md).
- **Quiebra:** cuando el jugador no cubre su deuda ni vendiendo todo; vale en los dos modos de juego.
- **Mejoras de los bots:** como máximo una por escritura y por turno.

## Decisiones pendientes del usuario

| Decisión | Recomendación |
|---|---|
| ¿Se borran `Model/`, `docs/PruebaBorrar.md` y los otros archivos sin uso de la etapa 6? | Sí, siguen disponibles en el historial |

## Riesgos

- Las etapas 2 y 3 cambian código que las pruebas actuales casi no cubren. Hay que escribir las pruebas antes de corregir.
- Las partidas guardadas con la versión actual pueden tener saldos incorrectos. Conviene empezar con una base vacía.
