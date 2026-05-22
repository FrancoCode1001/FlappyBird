package com.graphics;

import org.lwjgl.glfw.GLFW;

public class InputManager {

    private final long window;

    // Edge-detection: estado del frame anterior por cada tecla
    private boolean prevSpace;
    private boolean prevP;
    private boolean prevE; // jugador 3
    private boolean prevR;

    public InputManager(long window) {
        this.window = window;
    }

    /** Jugador 1: SPACE acaba de ser presionado. */
    public boolean isSpaceJustPressed() {
        boolean ahora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
        boolean pressed = ahora && !prevSpace;
        prevSpace = ahora;
        return pressed;
    }

    /** Jugador 2: P acaba de ser presionado. */
    public boolean isPJustPressed() {
        boolean ahora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_P) == GLFW.GLFW_PRESS;
        boolean pressed = ahora && !prevP;
        prevP = ahora;
        return pressed;
    }

    /** Jugador 3: E acaba de ser presionado. */
    public boolean isEJustPressed() {
        boolean ahora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_E) == GLFW.GLFW_PRESS;
        boolean pressed = ahora && !prevE;
        prevE = ahora;
        return pressed;
    }

    /** R para reiniciar en game over. */
    public boolean isRJustPressed() {
        boolean ahora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_R) == GLFW.GLFW_PRESS;
        boolean pressed = ahora && !prevR;
        prevR = ahora;
        return pressed;
    }

    public boolean isEscapePressed() {
        return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS;
    }
}