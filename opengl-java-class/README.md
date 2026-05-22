# Flappy Bird OpenGL

Juego Flappy Bird para dos jugadores desarrollado en Java con LWJGL (OpenGL 3.3).

## Integrantes

- Jhosmar Kevin Franco Alvis

---

## Controles

| Acción | Jugador 1 | Jugador 2 |
|---|---|---|
| Saltar | `SPACE` | `P` |
| Reiniciar (Game Over) | `SPACE` o `R` | `P` o `R` |
| Salir | `ESC` | `ESC` |

---

## Instrucciones de compilación y ejecución

### Requisitos

- Java 17 o superior
- Maven 3.8 o superior
- LWJGL 3 (incluido vía Maven)

### Compilar

```bash
mvn clean compile
```

### Ejecutar

```bash
mvn exec:java -Dexec.mainClass="com.graphics.AppFlappyBird"
```

> **Nota:** antes de ejecutar, asegúrate de actualizar las rutas de los archivos `.wav` dentro de `SoundManager.java` para que apunten a la carpeta `sound/` en tu máquina.

---

## Descripción de cambios respecto a la versión anterior

La versión original era un único archivo `AppFlappyBird.java` con toda la lógica concentrada (~350 líneas). La nueva versión refactoriza ese código en clases separadas con responsabilidades bien definidas:

| Clase | Responsabilidad |
|---|---|
| `AppFlappyBird` | Inicialización de GLFW/OpenGL y bucle principal |
| `Game` | Coordinador general: une física, input, render y sonido |
| `Bird` | Física, animación y renderizado de cada pájaro |
| `Pipe` | Generación, movimiento, colisiones y dificultad progresiva de tuberías |
| `Background` | Fondo estático: cielo, edificios, nubes y suelo dentado |
| `Renderer` | Pipeline OpenGL: shaders, VAOs/VBOs, y métodos de dibujo |
| `HUD` | Interfaz: puntajes en 7 segmentos, pantalla de inicio y Game Over |
| `InputManager` | Detección de teclas con control de flanco (evita pulsaciones repetidas) |
| `SoundManager` | Carga y reproducción de efectos de sonido WAV |

### Mejoras principales

- **Modo dos jugadores:** se añadió un segundo pájaro (rojo) controlado con `P`, con puntaje independiente.
- **Dificultad progresiva:** la velocidad y frecuencia de las tuberías aumentan cada 5 puntos usando curvas exponenciales.
- **Gráficos mejorados:** el pájaro pasó de un rectángulo amarillo a una figura compuesta (cuerpo, ala animada, pico, ojo con reflejo y cola). Las tuberías tienen caperuza y bordes. El fondo incluye edificios, nubes y suelo con césped dentado.
- **HUD completo:** puntajes renderizados con dígitos de 7 segmentos, indicador de nivel con degradado de color, pantalla de inicio y panel de Game Over.
- **Sonido:** se agregaron efectos de audio (salto, punto, golpe, reinicio) mediante la API `javax.sound.sampled`.
- **Detección de colisiones mejorada:** la versión anterior solo usaba AABB básico; ahora cada clase gestiona su propio hitbox con métodos `getLeft/Right/Top/Bottom`.
