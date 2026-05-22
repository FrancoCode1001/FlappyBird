package com.graphics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Pipe {

    static final float TUBERIA_ANCHO = 0.18f;
    static final float GAP_ALTO = 0.48f;

    private static final float CAPERUZA_ANCHO = TUBERIA_ANCHO * 1.35f;
    private static final float CAPERUZA_ALTO = 0.045f;

    private static final float VEL_BASE = 0.62f;
    private static final float VEL_MAX = 1.40f;
    private static final float TIEMPO_BASE = 1.50f;
    private static final float TIEMPO_MIN = 0.85f;
    private static final float GAP_MIN_CENTRO = -0.35f;
    private static final float GAP_MAX_CENTRO = 0.35f;
    private static final float BORDE_GROSOR = 0.015f;
    private static final int PUNTOS_POR_NIVEL = 5;

    private final List<Tuberia> tuberias = new ArrayList<>();
    private final Random random = new Random();

    private float timerSpawn = 0f;
    private int nivelActual = 0;
    private float velocidadActual = VEL_BASE;
    private float tiempoEntreActual = TIEMPO_BASE;

    public void reset() {
        tuberias.clear();
        timerSpawn = 0f;
        nivelActual = 0;
        velocidadActual = VEL_BASE;
        tiempoEntreActual = TIEMPO_BASE;
    }

    /**
     * Versión actualizada: acepta los tres pájaros.
     */
    public int actualizar(float dt, Bird bird1, Bird bird2, Bird bird3, int puntajeMax, SoundManager sound) {
        // Recalcular dificultad
        int nuevoNivel = puntajeMax / PUNTOS_POR_NIVEL;
        if (nuevoNivel != nivelActual) {
            nivelActual = nuevoNivel;
            velocidadActual = Math.min(VEL_BASE * (float) Math.pow(1.08, nivelActual), VEL_MAX);
            tiempoEntreActual = Math.max(TIEMPO_BASE * (float) Math.pow(0.94, nivelActual), TIEMPO_MIN);
        }

        timerSpawn += dt;
        if (timerSpawn >= tiempoEntreActual) {
            timerSpawn = 0f;
            spawnTuberia();
        }

        int puntosNuevos = 0;
        Iterator<Tuberia> it = tuberias.iterator();
        while (it.hasNext()) {
            Tuberia t = it.next();
            t.x -= velocidadActual * dt;

            // Punto al cruzar la tubería
            if (t.x + (TUBERIA_ANCHO * 0.5f) < Bird.BIRD_X && !t.puntuada) {
                t.puntuada = true;
                puntosNuevos++;
            }

            // Colisiones con los tres pájaros
            if (bird1.isVivo() && colisiona(t, bird1)) {
                bird1.morir();
                sound.playHit();
            }
            if (bird2.isVivo() && colisiona(t, bird2)) {
                bird2.morir();
                sound.playHit();
            }
            if (bird3.isVivo() && colisiona(t, bird3)) {
                bird3.morir();
                sound.playHit();
            }

            if (t.x + (TUBERIA_ANCHO * 0.5f) < -1.3f)
                it.remove();
        }
        return puntosNuevos;
    }

    private void spawnTuberia() {
        float gapCentro = GAP_MIN_CENTRO + random.nextFloat() * (GAP_MAX_CENTRO - GAP_MIN_CENTRO);
        tuberias.add(new Tuberia(1.2f, gapCentro));
    }

    private boolean colisiona(Tuberia t, Bird bird) {
        float pipeLeft = t.x - (TUBERIA_ANCHO * 0.5f);
        float pipeRight = t.x + (TUBERIA_ANCHO * 0.5f);
        if (!(bird.getRight() > pipeLeft && bird.getLeft() < pipeRight))
            return false;
        float gapTop = t.gapCentroY + (GAP_ALTO * 0.5f);
        float gapBottom = t.gapCentroY - (GAP_ALTO * 0.5f);
        return bird.getTop() > gapTop || bird.getBottom() < gapBottom;
    }

    public void render(Renderer r) {
        float[] cuerpo = { 0.14f, 0.68f, 0.18f };
        float[] borde = { 0.10f, 0.30f, 0.10f };
        float[] caperuza = { 0.18f, 0.78f, 0.22f };
        float[] capBorde = { 0.10f, 0.30f, 0.10f };

        for (Tuberia t : tuberias) {
            float gapTop = t.gapCentroY + (GAP_ALTO * 0.5f);
            float gapBottom = t.gapCentroY - (GAP_ALTO * 0.5f);

            // ── Tubería superior ─────────────────────────────────────────────
            float altoSup = 1.0f - gapTop;
            if (altoSup > 0f) {
                float yCentroSup = gapTop + (altoSup * 0.5f);
                r.dibujarRect(t.x - TUBERIA_ANCHO * 0.01f, yCentroSup, TUBERIA_ANCHO * 0.08f, altoSup, borde[0],
                        borde[1], borde[2]);
                r.dibujarRect(t.x + TUBERIA_ANCHO * 0.42f, yCentroSup, TUBERIA_ANCHO * 0.08f, altoSup, borde[0],
                        borde[1], borde[2]);
                r.dibujarRect(t.x, yCentroSup, TUBERIA_ANCHO + BORDE_GROSOR, altoSup + BORDE_GROSOR, borde[0], borde[1],
                        borde[2]);
                r.dibujarRect(t.x, yCentroSup, TUBERIA_ANCHO, altoSup, cuerpo[0], cuerpo[1], cuerpo[2]);
                float capY = gapTop + CAPERUZA_ALTO * 0.5f;
                r.dibujarRect(t.x, capY + CAPERUZA_ALTO * 0.08f, CAPERUZA_ANCHO, CAPERUZA_ALTO * 1.10f, capBorde[0],
                        capBorde[1], capBorde[2]);
                r.dibujarRect(t.x, capY, CAPERUZA_ANCHO, CAPERUZA_ALTO, caperuza[0], caperuza[1], caperuza[2]);
                r.dibujarRect(t.x, capY, CAPERUZA_ANCHO + BORDE_GROSOR, CAPERUZA_ALTO + BORDE_GROSOR, capBorde[0],
                        capBorde[1], capBorde[2]);
                r.dibujarRect(t.x, capY, CAPERUZA_ANCHO, CAPERUZA_ALTO, caperuza[0], caperuza[1], caperuza[2]);
            }

            // ── Tubería inferior ─────────────────────────────────────────────
            float sueloTop = -0.757f;
            float altoInf = gapBottom - sueloTop;
            if (altoInf > 0f) {
                float yCentroInf = sueloTop + (altoInf * 0.5f);
                r.dibujarRect(t.x - TUBERIA_ANCHO * 0.01f, yCentroInf, TUBERIA_ANCHO * 0.08f, altoInf, borde[0],
                        borde[1], borde[2]);
                r.dibujarRect(t.x + TUBERIA_ANCHO * 0.42f, yCentroInf, TUBERIA_ANCHO * 0.08f, altoInf, borde[0],
                        borde[1], borde[2]);
                r.dibujarRect(t.x, yCentroInf, TUBERIA_ANCHO + BORDE_GROSOR, altoInf + BORDE_GROSOR, borde[0], borde[1],
                        borde[2]);
                r.dibujarRect(t.x, yCentroInf, TUBERIA_ANCHO, altoInf, cuerpo[0], cuerpo[1], cuerpo[2]);
                float capY = gapBottom - CAPERUZA_ALTO * 0.5f;
                r.dibujarRect(t.x, capY - CAPERUZA_ALTO * 0.08f, CAPERUZA_ANCHO, CAPERUZA_ALTO * 1.10f, capBorde[0],
                        capBorde[1], capBorde[2]);
                r.dibujarRect(t.x, capY, CAPERUZA_ANCHO + BORDE_GROSOR, CAPERUZA_ALTO + BORDE_GROSOR, capBorde[0],
                        capBorde[1], capBorde[2]);
                r.dibujarRect(t.x, capY, CAPERUZA_ANCHO, CAPERUZA_ALTO, caperuza[0], caperuza[1], caperuza[2]);
            }
        }
    }

    public int getNivel() {
        return nivelActual;
    }

    public float getVelocidadActual() {
        return velocidadActual;
    }

    public class Tuberia {
        float x;
        float gapCentroY;
        boolean puntuada;

        Tuberia(float x, float gapCentroY) {
            this.x = x;
            this.gapCentroY = gapCentroY;
        }
    }
}