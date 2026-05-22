package com.graphics; // Define el paquete donde se encuentra la clase

import org.lwjgl.glfw.GLFW; // Importa GLFW para manejo de ventanas y entrada
import org.lwjgl.opengl.GL; // Importa OpenGL para capacidades gráficas

// Delta time (dt): Es el tiempo entre frames. Se usa para que el juego corra a la misma velocidad independientemente de los FPS.
// Double buffering (glfwSwapBuffers): Evita el parpadeo dibujando en un buffer oculto y luego mostrándolo.
// OpenGL 3.3 Core Profile: Es una versión moderna que elimina funciones obsoletas y es portable entre plataformas.

public class AppFlappyBird { // Clase principal de la aplicación Flappy Bird

    private static final int ANCHO = 900; // Ancho de la ventana en píxeles
    private static final int ALTO = 700; // Alto de la ventana en píxeles

    private long window; // Identificador (handle) de la ventana GLFW
    private Game game; // Instancia del juego principal

    public void run() { // Método principal que ejecuta toda la aplicación
        init(); // Inicializa GLFW y crea la ventana
        game = new Game(window); // Crea el juego pasándole el handle de la ventana
        game.resetGame(); // Resetea/inicializa el estado del juego
        loop(); // Entra al bucle principal del juego
        cleanup(); // Libera recursos al cerrar
    }

    private void init() { // Método que inicializa el contexto gráfico y la ventana
        if (!GLFW.glfwInit()) { // Intenta inicializar GLFW
            throw new IllegalStateException("No se pudo iniciar GLFW"); // Lanza error si falla
        }

        GLFW.glfwDefaultWindowHints(); // Restaura las hints de ventana a sus valores por defecto
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE); // La ventana empieza oculta hasta estar lista
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE); // Permite redimensionar la ventana
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3); // Requiere OpenGL versión mayor 3
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3); // Requiere OpenGL versión menor 3 (OpenGL 3.3)
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE); // Usa el perfil Core de OpenGL
                                                                                      // (sin funciones obsoletas)
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE); // Habilita compatibilidad futura
                                                                              // (obligatorio en macOS)

        window = GLFW.glfwCreateWindow(ANCHO, ALTO, "Flappy Bird OpenGL", 0, 0); // Crea la ventana con el tamaño y
                                                                                 // título definidos
        if (window == 0) { // Verifica si la creación de la ventana falló (retorna 0 si falla)
            throw new RuntimeException("No se pudo crear la ventana"); // Lanza error si no se pudo crear
        }

        GLFW.glfwMakeContextCurrent(window); // Vincula el contexto OpenGL a esta ventana en el hilo actual
        GLFW.glfwSwapInterval(1); // Activa V-Sync (sincroniza con la tasa de refresco del monitor)
        GLFW.glfwShowWindow(window); // Hace visible la ventana (antes estaba oculta)
        GL.createCapabilities(); // Inicializa las capacidades de OpenGL para LWJGL
    }

    private void loop() { // Bucle principal del juego (game loop)
        float ultimoTiempo = (float) GLFW.glfwGetTime(); // Guarda el tiempo actual al iniciar el bucle
        while (!GLFW.glfwWindowShouldClose(window)) { // Repite mientras la ventana no deba cerrarse
            float ahora = (float) GLFW.glfwGetTime(); // Obtiene el tiempo actual en segundos
            float dt = ahora - ultimoTiempo; // Calcula el delta time (tiempo entre frames)
            ultimoTiempo = ahora; // Actualiza el último tiempo registrado
            if (dt > 0.033f) // Limita el delta time máximo (~30 FPS mínimo)
                dt = 0.033f; // Evita saltos grandes si el juego se congela momentáneamente

            game.procesarInput(); // Procesa la entrada del usuario (teclado, ratón, etc.)
            game.actualizar(dt); // Actualiza la lógica del juego con el delta time
            game.render(); // Dibuja el estado actual del juego en pantalla

            GLFW.glfwSwapBuffers(window); // Intercambia el buffer trasero con el frontal (muestra el frame)
            GLFW.glfwPollEvents(); // Procesa los eventos pendientes del sistema operativo
        }
    }

    private void cleanup() { // Libera todos los recursos al cerrar la aplicación
        game.cleanup(); // Libera los recursos del juego (shaders, texturas, buffers, etc.)
        GLFW.glfwDestroyWindow(window); // Destruye la ventana y su contexto OpenGL
        GLFW.glfwTerminate(); // Finaliza GLFW y libera todos sus recursos internos
    }

    public static void main(String[] args) { // Punto de entrada de la aplicación
        new AppFlappyBird().run(); // Crea una instancia y ejecuta la aplicación
    }
}