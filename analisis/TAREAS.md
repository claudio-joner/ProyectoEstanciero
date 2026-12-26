# Tareas

Los códigos B y G se explican en [ESTADO.md](ESTADO.md).

**Leyenda:** `[x]` hecho · `[~]` código escrito y compilado, falta comprobarlo jugando · `[ ]` pendiente

## Hecho

- [x] Leer el proyecto y documentar tecnologías, estado y mejoras
- [x] Crear los diagramas
- [x] Definir las reglas de trabajo

## Etapa 0: diagnóstico

- [x] Compilar y ejecutar las pruebas con Maven (26/12/2026): 133 ejecutadas, sin fallas. No incluye `DemoApplicationTests`
- [x] Ajustar `ESTADO.md` con el resultado real

## Etapa 1: arranque

- [x] B1 y B2: conexión a PostgreSQL en `src/main/resources/config/application.properties`; el archivo viejo queda fuera de la compilación
- [~] B3 y B4: una sola clase de arranque, `MenuStart` (falta ejecutar `DemoApplicationTests`)
- [x] B5: se eliminó `Model/Perfil.java`, que impedía compilar con Maven
- [x] Pasar `CasilleroEspecialTest` a JUnit 5
- [x] B2: crear la base, completar la clave en `config/db-local.properties` y comprobar que `MenuStart` inicia (confirmado por el usuario)
- [ ] Quitar el driver de SQL Server cuando PostgreSQL esté comprobado

## Etapa 2: partida coherente

- [~] G1: un único tablero; guardar ya no reemplaza los objetos en memoria
- [~] G11: un único banco, con estancias
- [~] G9: conservar y guardar la carta para salir de la comisaría
- [~] G12: conservar los contadores; al cargar se recalculan con las propiedades
- [~] Reutilizar la misma fila de `banco` en cada guardado
- [~] Pruebas de guardar y cargar (`PartidaServiceImplTest`)

## Etapa 3: dinero y final

- [~] G2: declarar ganador en bancarrota y evaluar el final una vez por turno
- [~] G3: cobrar las mejoras y exigir la provincia completa
- [~] G4: hipoteca por la mitad del valor, una sola vez
- [~] G5: controlar el saldo antes de comprar
- [~] G14: no cobrar alquiler de escrituras hipotecadas
- [~] G17: aplicar la quiebra también en monto máximo
- [~] G19: pagar las mejoras al vender y devolverlas al banco

## Etapa 4: reglas restantes

- [~] G6: mezclar los mazos
- [~] G7: cobrar al pasar por la salida con una carta
- [~] G8: retener al jugador con la carta "Marche preso"
- [~] G10: los bots construyen según su perfil
- [~] G13: cortar los dobles al ir preso o a descanso
- [~] G15: aceptar opciones de dos dígitos
- [~] G16: validar los números ingresados
- [~] G18: ejecutar la acción del casillero de llegada
- [ ] G20: el bot agresivo nunca compra fuera de sus provincias
- [~] G21: las propiedades de quien quiebra vuelven al banco
- [~] Ajustar las reglas según Wikipedia (detalle en [REGLAS.md](REGLAS.md))
- [ ] Implementar las reglas que faltan de `REGLAS.md`: remate, tratos entre jugadores, venta de mejoras sueltas, estancia directa e hipoteca de servicios

## Etapa 5: calidad

- [~] Evitar los ciclos de `@Data` entre jugadores, propiedades y entidades
- [ ] Separar la consola del modelo
- [ ] Crear `PerfilBase`
- [ ] Reemplazar los textos de acciones de cartas por un enum
- [ ] Configurar JaCoCo (descarga un complemento: consultar)
- [ ] Dividir `MenuMetodos`

## Etapa 6: cierre

- [x] Resolver el conflicto del `README.md` y agregar cómo ejecutar
- [ ] Eliminar los archivos sin uso, con confirmación del usuario: `DemoApplication.java`, `Model/` de la raíz y `docs/PruebaBorrar.md`
- [ ] Actualizar `docs/`
- [x] Actualizar los diagramas
