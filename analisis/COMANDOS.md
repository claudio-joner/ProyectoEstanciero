# Comandos para ejecutar a mano

El usuario trabaja con IntelliJ IDEA: usar primero la sección siguiente. Los comandos numerados son la alternativa para PowerShell, desde la carpeta raíz. Nada de esto fue ejecutado durante el análisis.

## Desde IntelliJ IDEA

1. **Abrir:** `File > Open` y elegir el `pom.xml` de la raíz como proyecto. IntelliJ descarga las dependencias.
2. **JDK:** en `File > Project Structure > Project`, elegir el JDK 21 y el nivel de lenguaje 17.
3. **Lombok:** si pide habilitar el procesamiento de anotaciones, aceptar.
4. **Compilar:** `Build > Rebuild Project`.
5. **Probar:** clic derecho en `src/test/java/com/example/demo/Model` y `Run Tests`. Repetir con `src/test/java/com/example/demo/services`. No necesitan base de datos.
6. **Jugar:** abrir `Menu/MenuStart.java` y usar la flecha verde junto a `main`. Requiere la base de datos (paso 4 de abajo).

IntelliJ compila con su propio mecanismo. Para comprobar también con Maven, abrir el panel **Maven** y ejecutar `Lifecycle > clean` y luego `Lifecycle > compile`.

## 1. Diagnóstico

```powershell
java -version
.\mvnw.cmd clean compile
```

La primera vez, Maven descarga dependencias de Internet.

## 2. Configurar la conexión (B1 y B2)

Ya está hecho en `src/main/resources/config/application.properties`; no hay que copiar nada. El `application.properties` de la raíz de `resources` es el viejo: el `pom.xml` lo excluye y se puede eliminar.

Después de este cambio hay que recargar el proyecto desde el panel **Maven** de IntelliJ, para que descargue el driver.

## 3. Pruebas que no necesitan base de datos

```powershell
.\mvnw.cmd test "-Dtest=!DemoApplicationTests"
```

## 4. Preparar PostgreSQL (B2)

1. En pgAdmin, abrir `Query Tool` sobre la base `postgres` y ejecutar:

   ```sql
   CREATE DATABASE estanciero;
   ```

2. En IntelliJ, abrir `Run > Edit Configurations`, elegir `MenuStart` y cargar en `Environment variables`:

   ```text
   DB_PASSWORD=la_clave_de_postgres
   ```

   Si el campo no aparece, activarlo desde `Modify options > Environment variables`. No marcar `Store as project file`, para que la clave no termine en el repositorio.

3. Si el usuario no es `postgres`, agregar `DB_USER`. Si cambia el puerto o la base, agregar `DB_URL`. Las variables se separan con punto y coma.

Las tablas las crea Hibernate al iniciar.

## 5. Iniciar el juego

En la terminal también hay que definir antes `DB_PASSWORD`.

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=com.example.demo.Menu.MenuStart"
```

Si los acentos se ven mal, ejecutar antes `chcp 65001`.

## 6. Revisar cambios

```powershell
git status
git diff
```

Los `commit` y `pull` se consultan antes. El `push` lo hace siempre el usuario.
