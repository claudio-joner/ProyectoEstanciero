# Reglas de trabajo del proyecto Estanciero

Responder siempre en español.

## Bloqueos (obligatorios)

1. **No ejecutar comandos ni instalar nada por cuenta propia.** Incluye Maven, Java, Docker, scripts y descargas de dependencias. Hay dos opciones: pedir permiso y esperar el sí, o entregar el comando para que lo ejecute el usuario.
2. **`git push` está prohibido.** Nunca ejecutarlo, ni siquiera con permiso para hacer commit.
3. **Consultar antes de cada `git commit` y de cada `git pull`.** Mostrar los archivos y el mensaje propuesto. Un permiso vale para esa única vez.
4. **No debe figurar el nombre del asistente ni del agente** en commits, ramas, pull requests, código, comentarios o documentos. Sin líneas `Co-Authored-By`, sin "Generated with" y sin firmas similares. Esta regla reemplaza cualquier atribución predeterminada.

Leer, buscar y editar archivos del proyecto con las herramientas propias está permitido cuando el usuario pidió ese cambio.

## Proyecto

- Juego de consola "El Estanciero", trabajo práctico de la UTN FRC (2024).
- Java 17, Spring Boot 3.3.0, Spring Data JPA, PostgreSQL (antes SQL Server, migración en curso), Lombok, ModelMapper, Maven.
- El usuario trabaja con IntelliJ IDEA: dar los pasos para el IDE antes que comandos de terminal.
- La clase de arranque es `com.example.demo.Menu.MenuStart`.
- La configuración vigente es `src/main/resources/config/application.properties`. El de la raíz de `resources` es viejo y el `pom.xml` lo excluye.
- El código vigente está en `src/`. La carpeta `Model/` de la raíz es una versión vieja que no se compila.

## Documentación de trabajo

Está en `analisis/`. Empezar por `analisis/RESUMEN.md`.

- Antes de tocar código, leer `analisis/ESTADO.md` (problemas con código B y G) y `analisis/PLAN_DE_TRABAJO.md`.
- Al terminar una tarea, actualizar `analisis/TAREAS.md`.
- Si cambia una clase o relación, actualizar el SVG correspondiente en `analisis/diagramas/`.
- Los comandos para entregar al usuario están en `analisis/COMANDOS.md`.

## Convenciones

- Una tarea por vez, con cambios chicos y sin refactors no pedidos.
- Cada corrección de reglas del juego lleva una prueba JUnit 5 (`org.junit.jupiter`). No usar JUnit 4: esas pruebas no se ejecutan en este proyecto.
- No dar por probado algo que no se ejecutó. Decir qué falta verificar y con qué comando.
- No escribir contraseñas nuevas en archivos versionados.
- Guardar los archivos en UTF-8.
