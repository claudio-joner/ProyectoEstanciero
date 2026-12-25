# Agentes y skills recomendados

Son recomendaciones: **no se creó ninguno**. Un skill guarda instrucciones que se repiten. Un agente hace una tarea aparte y devuelve solo el resultado.

## Skills

| Nombre | Qué haría | Cuándo conviene |
|---|---|---|
| `corregir-regla` | Tomar un código G, escribir la prueba, corregir, dar el comando de prueba y actualizar `TAREAS.md` | Primero: se repite en unas 20 tareas |
| `proponer-commit` | Mostrar los archivos y el mensaje, sin atribuciones, y esperar confirmación | Con el primer commit |
| `actualizar-diagramas` | Comparar las clases con los SVG de `analisis/diagramas/` y corregirlos | Después de cambiar clases o relaciones |
| `verificar-proyecto` | Dar los comandos de `COMANDOS.md` e interpretar la salida que pegue el usuario | Al cerrar cada etapa |

**Recomendación:** empezar solo con `corregir-regla` y `proponer-commit`.

## Agentes

| Nombre | Qué haría | Permisos |
|---|---|---|
| `revisor-reglas` | Comparar un cambio con las reglas del juego y buscar casos sin probar | Solo lectura |

Uno alcanza. El proyecto es chico y los agentes consumen más, porque cada uno vuelve a leer el contexto.

## Refuerzo de los bloqueos

`CLAUDE.md` contiene instrucciones, pero no impide técnicamente una acción. Para reforzarlas se puede crear `.claude/settings.json`:

```json
{
  "permissions": {
    "deny": ["Bash(git push:*)", "PowerShell(git push:*)"],
    "ask": [
      "Bash(git commit:*)", "PowerShell(git commit:*)",
      "Bash(git pull:*)", "PowerShell(git pull:*)",
      "Bash(*mvnw*)", "PowerShell(*mvnw*)"
    ]
  }
}
```

Antes de usarlo hay que probar que las reglas se apliquen en la versión instalada.
