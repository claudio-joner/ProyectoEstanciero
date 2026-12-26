# Resumen del proyecto

"El Estanciero" es un juego de mesa por consola: una persona juega contra 2, 3 o 4 bots, según la dificultad. Guarda la partida en una base de datos después de cada turno. El original usaba SQL Server; ahora está configurado para PostgreSQL.

## ¿Funciona?

**Todavía no está comprobado.** La versión original no funcionaba: no arrancaba en una PC limpia y las reglas fallaban (alquileres que no llegaban al dueño, partidas por bancarrota que no terminaban y mejoras gratis).

Las correcciones de los problemas B1 a B5 y G1 a G19 ya están escritas, con sus pruebas. El proyecto compila, inicia con PostgreSQL y pasa 133 pruebas. **Falta jugar una partida completa y ejecutar `DemoApplicationTests`.**

> **Alcance:** el análisis se hizo leyendo el código; las pruebas se ejecutaron después de las correcciones. Los pasos para comprobarlo están en [COMANDOS.md](COMANDOS.md) y el avance en [TAREAS.md](TAREAS.md).

## Estado por área en la versión original

| Área | Estado |
|---|---|
| Tablero, escrituras, servicios y cartas | Datos completos |
| Menú de consola | Completo, con validaciones débiles |
| Turnos, dados y cárcel | Implementado, con errores |
| Compra, venta y alquiler | Implementado, con errores graves |
| Mejoras e hipotecas | A medias |
| Bots | Compran, pero nunca construyen |
| Guardar y cargar partida | Implementado, pierde datos |
| Pruebas | 99 escritas; 8 no se ejecutan y 1 falla por configuración |
| Cobertura con JaCoCo | El README la menciona, pero no está configurada |

## Documentos

| Archivo | Contenido |
|---|---|
| [TECNOLOGIAS.md](TECNOLOGIAS.md) | Tecnologías, versiones y patrones |
| [ESTADO.md](ESTADO.md) | Problemas encontrados, con archivo y línea |
| [REGLAS.md](REGLAS.md) | Reglas del juego, su origen y las que faltan |
| [DIAGRAMAS.md](DIAGRAMAS.md) | Diagramas de clases y arquitectura |
| [MEJORAS.md](MEJORAS.md) | Mejoras de diseño y calidad |
| [PLAN_DE_TRABAJO.md](PLAN_DE_TRABAJO.md) | Etapas y criterios de cierre |
| [TAREAS.md](TAREAS.md) | Lista de tareas para marcar |
| [COMANDOS.md](COMANDOS.md) | Comandos para ejecutar a mano |
