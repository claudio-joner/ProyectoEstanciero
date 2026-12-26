# Tecnologías usadas

## Stack

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje |
| Maven, con wrapper | 3.9.6 | Compilación y dependencias |
| Spring Boot | 3.3.0 | Arranque e inyección de dependencias |
| Spring Data JPA / Hibernate | La define Spring Boot | Persistencia |
| PostgreSQL (`postgresql`) | La define Spring Boot | Base de datos elegida; migración en curso |
| SQL Server (`mssql-jdbc`) | La define Spring Boot | Base de datos original; se quitará al terminar la migración |
| Lombok | La define Spring Boot | Getters, setters y constructores |
| ModelMapper | 3.1.1 | Listado de partidas guardadas; el guardado ya no lo usa |
| Jackson | La define Spring Boot | Hay un `ObjectMapper` configurado, pero nadie lo usa |
| JUnit 5 y Mockito | Las define Spring Boot | Pruebas |
| JUnit 4 | La define Spring Boot | Solo queda una importación en `DadoTest`; conviene quitarlo |

No hay interfaz gráfica ni API web. La salida es por consola con colores ANSI.

## Paquetes

Todos cuelgan de `com.example.demo`:

| Paquete | Contenido |
|---|---|
| `Menu` | Arranque, menús y dibujo del tablero |
| `Model` | Reglas del juego |
| `Model.Perfil` | Comportamiento de los bots |
| `Model.Enums` | 10 enumeraciones |
| `services` | Guardar y cargar partidas |
| `Repositories` | Acceso a datos |
| `Entities`, `dtos` | Tablas y objeto de listado |
| `config` | Configuración de ModelMapper y Jackson |

## Patrones de diseño

| Patrón | Dónde | Observación |
|---|---|---|
| Strategy | `Perfil` y sus tres implementaciones | Bien elegido, con mucho código repetido |
| Singleton | `Banco` y `Tablero` | `Partida` toma la instancia nueva al reiniciar; conviene reemplazarlo por objetos propios de la partida |
| Repository | `Repositories` | Correcto |
| Service Layer | `PartidaService` | Correcto |
| Template Method | `docs/Patterns.md` lo asigna a `Casillero` | No está: `Casillero` no define ningún algoritmo |

## En esta computadora

- JDK 21.0.10 en `C:\Program Files\Java`. Sirve para compilar código Java 17.
- PostgreSQL instalado, según indicó el usuario.
- Spring Boot 3.3.0 no está en el repositorio local de Maven, así que la primera compilación va a descargar dependencias.
