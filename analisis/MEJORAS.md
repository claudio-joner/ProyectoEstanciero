# Mejoras propuestas

Los errores están en [ESTADO.md](ESTADO.md). Acá van los cambios de diseño y calidad, por orden de conveniencia.

## Prioridad alta

1. **Una sola fuente de verdad para la partida.** Reemplazar los singletons de `Banco` y `Tablero` por objetos que pertenezcan a `Partida`. G1 y G11 ya se corrigieron conservando los singletons; esto evita que reaparezcan.
2. **Guardar sin reemplazar los objetos en memoria.** Escrito, falta probar.
3. **Migrar a PostgreSQL.** Escrito, falta probar.
4. **Credenciales fuera del repositorio.** La configuración nueva usa variables de entorno. Falta eliminar el `application.properties` viejo, que todavía contiene claves.

## Prioridad media

5. **Separar las reglas de la consola.** `Jugador`, `Tablero` y `Partida` leen el teclado e imprimen, y por eso cuesta probarlos. Conviene una interfaz de entrada y salida, con un único `Scanner`.
6. **Unificar el código de los perfiles.** `construirMejora` está copiado en las tres clases y `comprarPropiedad` es casi igual. Una clase abstracta `PerfilBase` los reúne, y ahí sí se aplicaría Template Method.
7. **Mover el comportamiento a cada casillero.** Un método `alCaer(...)` en `Casillero` evita los `instanceof` de `Tablero.avanzar`.
8. **Cartas con un enum en lugar de textos.** El campo `metodo` es un `String`, y un error de mayúsculas causó G9.
9. **Lombok con cuidado.** Cambiar `@Data` por `@Getter` y `@Setter` en clases con referencias circulares y en entidades JPA.
10. **Dados reemplazables en las pruebas.** Inyectar el generador aleatorio permite probar turnos completos.

## Prioridad baja

11. Dividir `MenuMetodos` (764 líneas) en menú, dibujo del tablero y resultados.
12. Usar `List.sort` en lugar de los dos métodos de ordenamiento burbuja.
13. Unificar nombres: paquetes en minúscula, `tipoEspecial` como `TipoEspecial`, y métodos como `Comprar` en minúscula inicial.
14. Cambiar `com.example.demo` por un paquete propio.
15. Quitar importaciones sin uso, código comentado y archivos viejos.
16. Configurar JaCoCo, que el README ya menciona.
17. Evaluar la actualización de Spring Boot cuando las pruebas pasen.

## Funciones nuevas posibles

- Levantar una hipoteca.
- Negociar propiedades entre jugadores.
- Preguntar si se quiere seguir solo en el turno humano; hoy se pregunta después de cada bot.
- Interfaz web o gráfica, una vez separada la consola del modelo.
