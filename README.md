# **Universidad Tecnologica Nacional**
# **Facultad Regional Cordoba** 
# **Tecnicatura Universitaria En Programación**

----------

## **Laboratorio de Computación III**
## **Año: 2024 || Comision: 2W1 ||Alias:Robaquesos**
---------

### Trabajo Practico Integrador - Estanciero
### Grupo: G13 
### Integrantes:
*	405156 - Beltramo Emanuel
*	404947 - Gallo Mateo
*	405516 - Gonzalez Federico
*	113054 - Joner Claudio
*	405379 - Ramunda Maximo
*	405708 - Vazquez Martin

----------

### Enunciado
Desarrollar el juego "El Estanciero", una adaptación argentina del clásico juego de mesa "Monopoly", utilizando Java como lenguaje de programación.   
El programa parmitirá al usuario competir contra otros usuarios(automatas), configurando su dificultad y realizar las mismas acciones que el juego original, respetando las reglas.

### Objetivos
Aplicar conocimientos adquiridos en clases:  

*	Compresión y aplicación de conceptos de programación.
*	Implementación de patrones de diseño.
*	Gestión de memoria.
*	Modularidad y reutilización de código.
*	Manipulación de datos.
*	Gestionado de version de codigo fuente(git/github).
*	Pruebas unitarias.
*	Uso de herramientas Maven, JUnit, Mockito y JaCoCo.


----------
### Documentacion
* [Clases, atributos, metodos y responsabilidades](docs/Maquetado.md "Clases, atributos, metodos y responsabilidades")
* [Experiencia del usuario](docs/ExpUsr.md)
* [Clases Abstractas e Interfaces](docs/ClassInterface.md)
* [Patrones de Diseños](docs/Patterns.md)
* [Análisis, estado y plan de trabajo](analisis/RESUMEN.md)

----------
### Como ejecutar
Requiere JDK 17 o superior y PostgreSQL.

1. Crear la base de datos: `CREATE DATABASE estanciero;`
2. Definir la variable de entorno `DB_PASSWORD` con la clave de PostgreSQL. Si no se usa el usuario `postgres` o el puerto 5432, definir tambien `DB_USER` o `DB_URL`.
3. Ejecutar la clase `com.example.demo.Menu.MenuStart`.

El detalle para IntelliJ IDEA y para la terminal esta en [COMANDOS.md](analisis/COMANDOS.md).
