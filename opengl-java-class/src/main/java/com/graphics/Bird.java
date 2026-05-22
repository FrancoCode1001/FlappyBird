package com.graphics;

public class Bird {

    static final float BIRD_X = -0.45f;
    static final float BIRD_ANCHO = 0.10f;
    static final float BIRD_ALTO = 0.10f;

    private static final float GRAVEDAD = -1.9f;
    private static final float IMPULSO_SALTO = 0.85f;
    private static final float VELOCIDAD_MAX_CAIDA = -1.8f;

    // 1 = amarillo, 2 = rojo, 3 = azul
    private final int jugador;

    float y;
    float velY;
    boolean vivo;

    private float tiempoAla = 0f;
    private static final float VEL_ALETEO = 15f;

    public Bird(int jugador) {
        this.jugador = jugador;
        reset();
    }

    public void reset() {
        // Cada jugador empieza en una altura distinta para no solaparse
        if (jugador == 1)
            y = 0.20f;
        else if (jugador == 2)
            y = 0.00f;
        else
            y = -0.20f; // jugador 3 empieza más abajo
        velY = 0f;
        vivo = true;
        tiempoAla = 0f;
    }

    public void saltar() {
        if (vivo)
            velY = IMPULSO_SALTO;
    }

    public boolean actualizar(float dt) {
        if (!vivo)
            return false;

        velY += GRAVEDAD * dt;
        if (velY < VELOCIDAD_MAX_CAIDA)
            velY = VELOCIDAD_MAX_CAIDA;
        y += velY * dt;
        tiempoAla += dt;

        float sueloTop = Background.getSueloTop();
        if (y - (BIRD_ALTO * 0.5f) <= sueloTop) {
            y = sueloTop + BIRD_ALTO * 0.5f;
            return true;
        }
        return y + (BIRD_ALTO * 0.5f) >= 1.0f;
    }

    public void render(Renderer r) {

        // ── Paleta de colores por jugador ────────────────────────────────────
        float[] colCuerpo, colVientre, colAla, colPicArriba, colPicAbajo;

        if (jugador == 1) {
            // Pájaro amarillo clásico
            colCuerpo = new float[] { 0.98f, 0.82f, 0.12f };
            colVientre = new float[] { 0.99f, 0.93f, 0.55f };
            colAla = new float[] { 0.95f, 0.72f, 0.08f };
            colPicArriba = new float[] { 0.98f, 0.58f, 0.05f };
            colPicAbajo = new float[] { 0.95f, 0.45f, 0.03f };
        } else if (jugador == 2) {
            // Pájaro rojo
            colCuerpo = new float[] { 0.92f, 0.22f, 0.18f };
            colVientre = new float[] { 0.98f, 0.60f, 0.55f };
            colAla = new float[] { 0.78f, 0.12f, 0.10f };
            colPicArriba = new float[] { 0.98f, 0.58f, 0.05f };
            colPicAbajo = new float[] { 0.95f, 0.45f, 0.03f };
        } else {
            // Pájaro azul — jugador 3
            colCuerpo = new float[] { 0.20f, 0.55f, 0.95f };
            colVientre = new float[] { 0.65f, 0.85f, 1.00f };
            colAla = new float[] { 0.10f, 0.35f, 0.80f };
            colPicArriba = new float[] { 0.98f, 0.58f, 0.05f };
            colPicAbajo = new float[] { 0.95f, 0.45f, 0.03f };
        }

        float cx = BIRD_X;
        float cy = y;
        float incl = Math.max(-0.022f, Math.min(0.022f, velY * 0.016f));

        // 1. Cola
        r.dibujarTriangulo(cx - BIRD_ANCHO * 0.52f, cy - incl * 0.8f, -BIRD_ANCHO * 0.40f, BIRD_ALTO * 0.38f,
                colAla[0], colAla[1], colAla[2]);

        // 2. Cuerpo
        r.dibujarCirculo(cx, cy, BIRD_ANCHO * 1.10f, BIRD_ALTO * 1.05f, colCuerpo[0], colCuerpo[1], colCuerpo[2]);

        // 3. Vientre
        r.dibujarCirculo(cx + BIRD_ANCHO * 0.04f, cy - BIRD_ALTO * 0.12f,
                BIRD_ANCHO * 0.65f, BIRD_ALTO * 0.55f,
                colVientre[0], colVientre[1], colVientre[2]);

        // 4. Ala animada
        float alaOscila = (float) Math.sin(tiempoAla * VEL_ALETEO) * BIRD_ALTO * 0.10f;
        r.dibujarCirculo(cx - BIRD_ANCHO * 0.05f, cy + BIRD_ALTO * 0.08f + alaOscila,
                BIRD_ANCHO * 0.55f, BIRD_ALTO * 0.25f,
                colAla[0], colAla[1], colAla[2]);

        // 5. Pico
        float picX = cx + BIRD_ANCHO * 0.52f;
        float picAncX = BIRD_ANCHO * 0.38f;
        float picH = BIRD_ALTO * 0.18f;
        float aperturaY = BIRD_ALTO * 0.05f;
        r.dibujarRect(picX, cy + aperturaY + incl, picAncX, picH,
                colPicArriba[0], colPicArriba[1], colPicArriba[2]);
        r.dibujarRect(picX, cy - aperturaY + incl * 0.3f, picAncX, picH,
                colPicAbajo[0], colPicAbajo[1], colPicAbajo[2]);

        // 6. Ojo blanco
        float ojoX = cx + BIRD_ANCHO * 0.22f;
        float ojoY = cy + BIRD_ALTO * 0.22f + incl * 0.4f;
        r.dibujarCirculo(ojoX, ojoY, BIRD_ANCHO * 0.38f, BIRD_ALTO * 0.38f, 1f, 1f, 1f);

        // 7. Iris negro
        float irisX = ojoX + BIRD_ANCHO * 0.05f;
        r.dibujarCirculo(irisX, ojoY, BIRD_ANCHO * 0.20f, BIRD_ALTO * 0.20f,
                0.05f, 0.05f, 0.05f);

        // 8. Reflejo
        r.dibujarCirculo(irisX + BIRD_ANCHO * 0.05f, ojoY + BIRD_ALTO * 0.06f,
                BIRD_ANCHO * 0.07f, BIRD_ALTO * 0.07f, 1f, 1f, 1f);
    }

    // ── AABB 
    public float getLeft() {
        return BIRD_X - (BIRD_ANCHO * 0.5f);
    }

    public float getRight() {
        return BIRD_X + (BIRD_ANCHO * 0.5f);
    }

    public float getTop() {
        return y + (BIRD_ALTO * 0.5f);
    }

    public float getBottom() {
        return y - (BIRD_ALTO * 0.5f);
    }

    public boolean isVivo() {
        return vivo;
    }

    public void morir() {
        vivo = false;
    }
}