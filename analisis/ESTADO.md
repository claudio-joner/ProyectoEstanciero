# Estado del proyecto y problemas encontrados

Los hallazgos salen de leer el código, sin ejecutarlo. Las rutas cortas parten de `src/main/java/com/example/demo/`.

> **Situación actual:** B1 a B5, G1 a G19 y G21 tienen su corrección escrita, y el proyecto compila, inicia con PostgreSQL y pasa 133 pruebas. Falta jugar una partida completa y ejecutar `DemoApplicationTests`. Las descripciones y los números de línea de abajo corresponden al código original. G20 sigue pendiente. El avance está en [TAREAS.md](TAREAS.md).

## B: compilación y arranque

| Código | Problema | Dónde | Certeza |
|---|---|---|---|
| B1 | `application.properties` tiene bytes que no son UTF-8. Spring Boot hace que Maven procese ese archivo como UTF-8, por lo que se espera el error `MalformedInputException: Input length = 1` | `src/main/resources/application.properties:2` | Bytes confirmados; falta ver el error |
| B2 | Requiere SQL Server en `localhost:1433`, con la base `estanciero` y el usuario `mv`. No hay script que los cree | `application.properties:37` | Alta |
| B3 | Hay dos clases con `@SpringBootApplication` y `main`. El plugin de Spring Boot no puede elegir una al ejecutar o empaquetar | `DemoApplication.java:12`, `Menu/MenuStart.java:11` | Alta |
| B4 | Por la misma razón, la prueba `contextLoads` falla al encontrar dos configuraciones | `DemoApplicationTests.java:6` | Alta |
| B5 | `Model/Perfil.java` declara `package Model;`, que no coincide con su carpeta, y nadie lo usa. Puede romper la compilación con Maven | `Model/Perfil.java:1` | A confirmar |

## G: reglas del juego

### Graves

**G1. Se usan tableros distintos.**
`Partida` conserva el tablero creado al inicio (`Partida.java:18`). Al guardar se crean jugadores nuevos, y `loadPartida` los copia sin el tablero (`Partida.java:44`). Los casilleros siguen apuntando a los jugadores viejos. Consecuencias:
- El inquilino paga, pero el dueño actual no cobra.
- El dueño paga alquiler al caer en su propia propiedad.
- Al cargar una partida, el tablero no refleja los dueños guardados y esas propiedades se pueden volver a comprar.
- Una partida nueva en la misma sesión hereda los dueños de la anterior.

**G2. El modo bancarrota no termina bien.** (`Partida.java:83`, `Menu/MenuStart.java:33`)
- El contador solo suma a quienes quiebran en esa misma llamada. Si quiebran en turnos distintos, nunca se declara un ganador.
- `estaTerminada` se llama dos veces por turno. Si la primera declara un ganador, la segunda devuelve `false` y el juego sigue. Al no quedar jugadores `VIVO`, `getNextJugador` se llama a sí mismo sin fin y termina en `StackOverflowError`.

**G3. Las mejoras del jugador son gratis.** `construirMejoras` nunca descuenta dinero y permite elegir una escritura sin tener la provincia completa (`Model/Jugador.java:297`).

**G4. Hipotecar no da dinero.** `valorHipoteca` siempre vale 0 (`Model/Escritura.java:63`). Además, se puede hipotecar dos veces la misma escritura, no se puede levantar la hipoteca y el programa falla si el jugador no tiene escrituras (`Model/Jugador.java:359`).

**G5. Se puede comprar sin saldo.** `Comprar` no controla la cuenta del jugador humano (`Model/Jugador.java:142`). El bot equilibrado tampoco la controla al comprar algunos servicios (`Model/Perfil/PerfilEquilibrado.java:152` y `:177`).

### Importantes

| Código | Problema | Dónde |
|---|---|---|
| G6 | Los mazos nunca se mezclan: se mezcla una lista que contiene un solo mazo, no sus cartas | `Model/Tablero.java:42` |
| G7 | Las cartas "Siga hasta..." no pagan los $5000 por pasar por la salida, porque la posición se cambia antes de compararla | `Model/Tarjeta.java:31` |
| G8 | La carta "Marche preso" mueve al jugador, pero no lo retiene. El casillero sí lo hace | `Model/Tarjeta.java:101` |
| G9 | La carta para salir de la comisaría vuelve al mazo aunque el jugador la conserve, porque se compara `salirComisaria` con `SalirComisaria`. Tampoco se guarda en la base, y se pierde al terminar el turno | `Model/CasilleroEspecial.java:54` |
| G10 | Los bots nunca construyen: nadie llama a `construirMejora` fuera de las pruebas | `Model/Perfil/Perfil.java:13` |
| G11 | Bots y partida usan bancos distintos. Además, `loadPartida` copia dos veces las propiedades y omite las estancias | `Model/Partida.java:53` |
| G12 | Los contadores de los perfiles vuelven a cero en cada guardado. Las reglas "1 de cada 3" y "1 de cada 5" no se cumplen | `Model/Jugador.java:93` |
| G13 | Quien saca doble y cae en "Marche preso" o "Descanso" vuelve a tirar | `Model/Tablero.java:139` |
| G14 | Una escritura hipotecada sigue cobrando alquiler | `Model/Escritura.java:202` |

### Menores

| Código | Problema | Dónde |
|---|---|---|
| G15 | Con 10 o más elementos, los menús de venta y de carga no aceptan todas las opciones: `[0-10]` solo reconoce 0 y 1 | `Model/Jugador.java:232` y `:272`, `Menu/MenuMetodos.java:754` |
| G16 | Escribir letras o un número fuera de rango al construir o hipotecar corta el programa | `Model/Jugador.java:317` y `:375` |
| G17 | En modo monto máximo nadie queda en bancarrota, aunque tenga saldo negativo | `Model/Partida.java:124` |
| G18 | Si una carta mueve al jugador, no se ejecuta la acción del casillero de llegada | `Model/Tablero.java:96` |
| G19 | Vender una propiedad con mejoras no paga las chacras ni las estancias, y tampoco las devuelve al banco | `Model/Jugador.java:204` |

### Encontrados durante las correcciones

| Código | Problema | Dónde |
|---|---|---|
| G20 | El bot agresivo nunca compra fuera de sus provincias: el contador de propiedades vendidas a otros solo se revisa al caer en una sin dueño, así que siempre vale 0 | `Model/Perfil/PerfilAgresivo.java`, `comprobarEscrituraPreferidaDuenio` |
| G21 | Las propiedades de un jugador en quiebra seguían a su nombre y cobraban alquiler. Ahora vuelven al banco | `Model/Partida.java`, `estaTerminada` |

También se corrigió el porcentaje de propiedades vendidas del bot equilibrado: usaba las que le quedaban al banco. Eso cambió un valor de su prueba, que daba por buena la cuenta invertida.

### A confirmar al ejecutar

- Cada guardado podría crear una fila nueva en la tabla `banco`, porque `loadPartida` no copia su `id`.
- `@Data` genera `hashCode` y `toString` circulares entre `Jugador` y `Escritura`. Usarlos con propiedades compradas provoca `StackOverflowError`.

## Pruebas

- Hay 99 métodos de prueba en 15 clases.
- Las 8 pruebas de `CasilleroEspecialTest` usan JUnit 4 y no se ejecutan, porque falta el motor `junit-vintage`.
- No hay pruebas del guardado y la carga, del fin de partida, de `Servicio`, del menú ni del turno completo. Ahí está la mayoría de los errores graves.

## Repositorio

- `README.md` conserva marcas de un conflicto de Git sin resolver (líneas 42 a 51).
- La carpeta `Model/` de la raíz es código viejo.
- `docs/PruebaBorrar.md` parece un borrador olvidado.
- Hay usuarios y contraseñas de cuatro integrantes en `application.properties`. También quedaron en el historial de Git.
