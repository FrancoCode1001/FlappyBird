package com.graphics;

import org.lwjgl.glfw.GLFW;

public class Game {

    private final long window;

    // ── Condición de victoria 
    private static final int PUNTOS_PARA_GANAR = 2; // cambiar aquí para ajustar el límite

    private final Renderer renderer;
    private final Bird bird1;
    private final Bird bird2;
    private final Bird bird3; // jugador 3 — pájaro azul
    private final Pipe pipe;
    private final InputManager input;
    private final Background background;
    private final HUD hud;
    private final SoundManager sound;

    // ── Estado
    private int puntaje1;
    private int puntaje2;
    private int puntaje3; // puntaje del jugador 3
    private boolean started;
    private boolean gameOver;
    private int ganador; // 0 = nadie aún, 1/2/3 = jugador ganador, -1 = empate

    public Game(long window) {
        this.window = window;
        this.renderer = new Renderer();
        this.bird1 = new Bird(1);
        this.bird2 = new Bird(2);
        this.bird3 = new Bird(3);
        this.pipe = new Pipe();
        this.input = new InputManager(window);
        this.background = new Background();
        this.hud = new HUD();
        this.sound = new SoundManager();
        sound.init();
    }

    public void resetGame() {
        bird1.reset();
        bird2.reset();
        bird3.reset();
        pipe.reset();
        puntaje1 = 0;
        puntaje2 = 0;
        puntaje3 = 0;
        started = false;
        gameOver = false;
        ganador = 0;
        actualizarTitulo();
    }

    public void procesarInput() {
        if (input.isEscapePressed()) {
            GLFW.glfwSetWindowShouldClose(window, true);
        }

        // ── Jugador 1: SPACE 
        if (input.isSpaceJustPressed()) {
            if (gameOver) {
                resetGame();
                started = true;
            }
            bird1.saltar();
            started = true;
            sound.playJump();
        }

        // ── Jugador 2: P
        if (input.isPJustPressed()) {
            if (gameOver) {
                resetGame();
                started = true;
            }
            bird2.saltar();
            started = true;
            sound.playJump();
        }

        // ── Jugador 3: E 
        if (input.isEJustPressed()) {
            if (gameOver) {
                resetGame();
                started = true;
            }
            bird3.saltar();
            started = true;
            sound.playJump();
        }

        // ── R: reiniciar en game over 
        if (input.isRJustPressed() && gameOver) {
            sound.playRes();
            resetGame();
        }
    }

    public void actualizar(float dt) {
        if (!started || gameOver)
            return;

        // ── Física de cada pájaro 
        if (bird1.isVivo() && bird1.actualizar(dt)) {
            bird1.morir();
            sound.playHit();
        }
        if (bird2.isVivo() && bird2.actualizar(dt)) {
            bird2.morir();
            sound.playHit();
        }
        if (bird3.isVivo() && bird3.actualizar(dt)) {
            bird3.morir();
            sound.playHit();
        }

        int puntajeMax = Math.max(puntaje1, Math.max(puntaje2, puntaje3));
        int puntosNuevos = pipe.actualizar(dt, bird1, bird2, bird3, puntajeMax, sound);

        if (puntosNuevos > 0) {
            sound.playPoint();
            if (bird1.isVivo())
                puntaje1 += puntosNuevos;
            if (bird2.isVivo())
                puntaje2 += puntosNuevos;
            if (bird3.isVivo())
                puntaje3 += puntosNuevos;
            actualizarTitulo();
        }

        // ── Comprobar condición de victoria por puntos 
        if (puntaje1 >= PUNTOS_PARA_GANAR ||
                puntaje2 >= PUNTOS_PARA_GANAR ||
                puntaje3 >= PUNTOS_PARA_GANAR) {
            ganador = determinarGanador();
            gameOver = true;
            actualizarTitulo();
            return;
        }

        // ── Game Over: todos muertos 
        if (!bird1.isVivo() && !bird2.isVivo() && !bird3.isVivo()) {
            ganador = determinarGanador();
            gameOver = true;
            actualizarTitulo();
        }
    }

    /** numero de jugador con más puntos, o -1 si hay empate. */
    private int determinarGanador() {
        int max = Math.max(puntaje1, Math.max(puntaje2, puntaje3));
        int count = 0;
        int winner = -1;
        if (puntaje1 == max) {
            count++;
            winner = 1;
        }
        if (puntaje2 == max) {
            count++;
            winner = 2;
        }
        if (puntaje3 == max) {
            count++;
            winner = 3;
        }
        return (count == 1) ? winner : -1; // -1 = empate
    }

    public void render() {
        renderer.beginFrame();

        background.render(renderer);
        pipe.render(renderer);

        if (bird1.isVivo())
            bird1.render(renderer);
        if (bird2.isVivo())
            bird2.render(renderer);
        if (bird3.isVivo())
            bird3.render(renderer);

        hud.render(renderer,
                puntaje1, puntaje2, puntaje3,
                bird1.isVivo(), bird2.isVivo(), bird3.isVivo(),
                pipe.getNivel(), gameOver, started, ganador);
    }

    public void cleanup() {
        renderer.cleanup();
    }

    private void actualizarTitulo() {
        if (!started) {
            GLFW.glfwSetWindowTitle(window,
                    "Flappy Bird | SPACE (J1) / P (J2) / E (J3) para empezar");
        } else {
            GLFW.glfwSetWindowTitle(window, "Flappy Bird");
        }
    }
}