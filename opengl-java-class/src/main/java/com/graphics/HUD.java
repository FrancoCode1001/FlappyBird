package com.graphics;

public class HUD {

    private static final float SCORE_Y = 0.82f;
    private static final float SCORE_ESCALA = 0.045f; // reducido para caber 3 puntajes

    // Paleta por jugador
    private static final float[] COL_J1_VIVO = { 0.98f, 0.82f, 0.12f };
    private static final float[] COL_J1_MUERTO = { 0.55f, 0.46f, 0.10f };
    private static final float[] COL_J2_VIVO = { 0.92f, 0.22f, 0.18f };
    private static final float[] COL_J2_MUERTO = { 0.50f, 0.12f, 0.10f };
    private static final float[] COL_J3_VIVO = { 0.20f, 0.55f, 0.95f }; // azul
    private static final float[] COL_J3_MUERTO = { 0.10f, 0.25f, 0.50f }; // azul oscuro
    private static final float[] COL_BLANCO = { 1.0f, 1.0f, 1.0f };
    private static final float[] COL_OSCURO = { 0.12f, 0.14f, 0.18f };
    private static final float[] COL_DORADO = { 1.00f, 0.84f, 0.00f }; // para el ganador

    public void render(Renderer r,
            int puntaje1, int puntaje2, int puntaje3,
            boolean vivo1, boolean vivo2, boolean vivo3,
            int nivel, boolean gameOver, boolean started,
            int ganador) {

        if (!started) {
            dibujarPantallaInicio(r);
            return;
        }

        // ── Puntajes de los tres jugadores ───────────────────────────────────
        float[] c1 = vivo1 ? COL_J1_VIVO : COL_J1_MUERTO;
        float[] c2 = vivo2 ? COL_J2_VIVO : COL_J2_MUERTO;
        float[] c3 = vivo3 ? COL_J3_VIVO : COL_J3_MUERTO;

        dibujarNumero(r, puntaje1, -0.42f, SCORE_Y, SCORE_ESCALA, c1);
        dibujarNumero(r, puntaje2, 0.00f, SCORE_Y, SCORE_ESCALA, c2);
        dibujarNumero(r, puntaje3, 0.42f, SCORE_Y, SCORE_ESCALA, c3);

        // Separadores entre puntajes
        r.dibujarRect(-0.21f, SCORE_Y, 0.006f, SCORE_ESCALA * 2.2f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);
        r.dibujarRect(0.21f, SCORE_Y, 0.006f, SCORE_ESCALA * 2.2f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);

        dibujarIndicadorNivel(r, nivel);

        if (gameOver) {
            dibujarGameOver(r, puntaje1, puntaje2, puntaje3, ganador);
        }
    }

    // ── Número con dígitos de 7 segmentos ────────────────────────────────────
    private void dibujarNumero(Renderer r, int numero, float cx, float cy,
            float esc, float[] color) {
        numero = Math.min(numero, 99);
        String s = String.valueOf(numero);
        float digitAncho = esc * 1.1f;
        float gap = esc * 0.85f;
        float totalAncho = s.length() * digitAncho + (s.length() - 1) * gap;
        float startX = cx - totalAncho * 0.5f + digitAncho * 0.5f;
        for (int i = 0; i < s.length(); i++) {
            int digito = s.charAt(i) - '0';
            float dx = startX + i * (digitAncho + gap);
            dibujarDigito(r, digito, dx, cy, esc, color);
        }
    }

    private static final boolean[][] SEGMENTOS = {
            { true, false, true, true, true, true, true }, // 0
            { false, false, false, false, true, false, true }, // 1
            { true, true, true, false, true, true, false }, // 2
            { true, true, true, false, true, false, true }, // 3
            { false, true, false, true, true, false, true }, // 4
            { true, true, true, true, false, false, true }, // 5
            { true, true, true, true, false, true, true }, // 6
            { true, false, false, false, true, false, true }, // 7
            { true, true, true, true, true, true, true }, // 8
            { true, true, true, true, true, false, true }, // 9
    };

    private void dibujarDigito(Renderer r, int d, float cx, float cy, float esc, float[] col) {
        boolean[] seg = SEGMENTOS[d];
        float sw = esc * 1.60f;
        float sh = esc * 0.52f;
        float sv = esc * 1.60f;
        float ox = sw * 0.5f - sh * 0.5f;
        float oy = sv * 0.5f + sh * 0.5f;
        float rr = col[0], g = col[1], b = col[2];
        if (seg[0])
            r.dibujarRect(cx, cy + oy, sw, sh, rr, g, b);
        if (seg[1])
            r.dibujarRect(cx, cy, sw, sh, rr, g, b);
        if (seg[2])
            r.dibujarRect(cx, cy - oy, sw, sh, rr, g, b);
        if (seg[3])
            r.dibujarRect(cx - ox, cy + oy * 0.5f, sh, sv, rr, g, b);
        if (seg[4])
            r.dibujarRect(cx + ox, cy + oy * 0.5f, sh, sv, rr, g, b);
        if (seg[5])
            r.dibujarRect(cx - ox, cy - oy * 0.5f, sh, sv, rr, g, b);
        if (seg[6])
            r.dibujarRect(cx + ox, cy - oy * 0.5f, sh, sv, rr, g, b);
    }

    // ── Indicador de nivel ────────────────────────────────────────────────────
    private void dibujarIndicadorNivel(Renderer r, int nivel) {
        int maxNivel = 10;
        float startX = -0.14f;
        float y = 0.700f;
        float radio = 0.010f;
        float sep = 0.030f;
        dibujarTexto7Seg(r, "LEVEL " + nivel, -0.14f, 0.63f, 0.020f, COL_BLANCO);
        for (int i = 0; i < maxNivel; i++) {
            float px = startX + i * sep;
            if (i < nivel) {
                float t = (float) i / (maxNivel - 1);
                float rC = Math.min(t * 2f, 1f);
                float gC = Math.min((1f - t) * 2f, 1f);
                r.dibujarCirculo(px, y, radio * 2f, radio * 2f, rC, gC, 0.10f);
            } else {
                r.dibujarCirculo(px, y, radio * 2f, radio * 2f, 0.40f, 0.42f, 0.45f);
            }
        }
    }

    // ── Pantalla de inicio ────────────────────────────────────────────────────
    private void dibujarPantallaInicio(Renderer r) {
        r.dibujarRect(0f, 0f, 1.58f, 0.72f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);
        r.dibujarRect(0f, 0f, 1.52f, 0.67f, 0f, 0.6f, 0f);

        // Divisores entre los 3 jugadores
        r.dibujarRect(-0.28f, 0f, 0.012f, 0.67f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);
        r.dibujarRect(0.28f, 0f, 0.012f, 0.67f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);

        // Barras de título
        r.dibujarRect(-0.56f, 0.24f, 0.44f, 0.09f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);
        r.dibujarRect(0.00f, 0.24f, 0.44f, 0.09f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);
        r.dibujarRect(0.56f, 0.24f, 0.44f, 0.09f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);

        dibujarTexto7Seg(r, "P1", -0.64f, 0.24f, 0.022f, COL_J1_VIVO);
        dibujarTexto7Seg(r, "P2", -0.08f, 0.24f, 0.022f, COL_J2_VIVO);
        dibujarTexto7Seg(r, "P3", 0.48f, 0.24f, 0.022f, COL_J3_VIVO);

        // Pájaros decorativos
        dibujarPajaro(r, -0.56f, 0.08f, COL_J1_VIVO);
        dibujarPajaro(r, 0.00f, 0.08f, COL_J2_VIVO);
        dibujarPajaro(r, 0.56f, 0.08f, COL_J3_VIVO);

        // Flechas
        dibujarFlechaArriba(r, -0.56f, -0.06f, COL_J1_VIVO);
        dibujarFlechaArriba(r, 0.00f, -0.06f, COL_J2_VIVO);
        dibujarFlechaArriba(r, 0.56f, -0.06f, COL_J3_VIVO);

        // Teclas
        dibujarTecla(r, -0.56f, -0.18f, 0.30f, "SPACE", COL_BLANCO);
        dibujarTecla(r, 0.00f, -0.18f, 0.16f, "P", COL_BLANCO);
        dibujarTecla(r, 0.56f, -0.18f, 0.16f, "E", COL_BLANCO);

        // Botón PLAY
        r.dibujarRect(0f, -0.50f, 0.70f, 0.125f, 0.08f, 0.20f, 0.45f);
        r.dibujarRect(0f, -0.50f, 0.66f, 0.100f, 0.19f, 0.50f, 0.82f);
        dibujarTexto7Seg(r, "PLAY", -0.12f, -0.50f, 0.030f, COL_BLANCO);
    }

    // ── Pantalla de Game Over con ganador ─────────────────────────────────────
    private void dibujarGameOver(Renderer r, int puntaje1, int puntaje2,
            int puntaje3, int ganador) {

        // Fondo oscuro
        r.dibujarRect(0f, 0f, 2.0f, 0.78f, COL_OSCURO[0], COL_OSCURO[1], COL_OSCURO[2]);

        // Banner superior: GAME OVER o YOU WIN según si hubo victoria por puntos
        r.dibujarRect(0f, 0.36f, 0.90f, 0.12f, 0.55f, 0.12f, 0.10f);
        r.dibujarRect(0f, 0.36f, 0.85f, 0.10f, 0.90f, 0.25f, 0.22f);
        dibujarTexto7Seg(r, "GAME OVER", -0.30f, 0.36f, 0.030f, COL_BLANCO);

        // Panel de resultados
        r.dibujarRect(0f, 0.02f, 1.10f, 0.48f, 0.55f, 0.45f, 0.25f);
        r.dibujarRect(0f, 0.02f, 1.04f, 0.43f, 0.95f, 0.90f, 0.65f);

        // Divisores entre jugadores
        r.dibujarRect(-0.22f, 0.02f, 0.007f, 0.38f, 0.45f, 0.40f, 0.30f);
        r.dibujarRect(0.22f, 0.02f, 0.007f, 0.38f, 0.45f, 0.40f, 0.30f);

        // Nombres de jugadores
        dibujarTexto7Seg(r, "P1", -0.38f, 0.17f, 0.025f, COL_J1_VIVO);
        dibujarTexto7Seg(r, "P2", 0.00f, 0.17f, 0.025f, COL_J2_VIVO);
        dibujarTexto7Seg(r, "P3", 0.30f, 0.17f, 0.025f, COL_J3_VIVO);

        // Etiquetas SCORE
        dibujarTexto7Seg(r, "SCORE", -0.44f, 0.09f, 0.018f, COL_OSCURO);
        dibujarTexto7Seg(r, "SCORE", -0.08f, 0.09f, 0.018f, COL_OSCURO);
        dibujarTexto7Seg(r, "SCORE", 0.24f, 0.09f, 0.018f, COL_OSCURO);

        // Puntajes finales — resalta al ganador en dorado
        float[] col1 = (ganador == 1) ? COL_DORADO : COL_J1_VIVO;
        float[] col2 = (ganador == 2) ? COL_DORADO : COL_J2_VIVO;
        float[] col3 = (ganador == 3) ? COL_DORADO : COL_J3_VIVO;
        dibujarNumero(r, puntaje1, -0.36f, -0.02f, SCORE_ESCALA * 0.9f, col1);
        dibujarNumero(r, puntaje2, 0.00f, -0.02f, SCORE_ESCALA * 0.9f, col2);
        dibujarNumero(r, puntaje3, 0.36f, -0.02f, SCORE_ESCALA * 0.9f, col3);

        // Mensaje del ganador
        if (ganador > 0) {
            String msg = "PLAYER " + ganador + " WINS";
            float[] colGanador = (ganador == 1) ? COL_J1_VIVO : (ganador == 2) ? COL_J2_VIVO : COL_J3_VIVO;
            r.dibujarRect(0f, -0.22f, 0.85f, 0.09f, 0f, 0f, 0f);
            dibujarTexto7Seg(r, msg, -0.30f, -0.22f, 0.026f, colGanador);
        } else {
            // Empate
            r.dibujarRect(0f, -0.22f, 0.50f, 0.09f, 0f, 0f, 0f);
            dibujarTexto7Seg(r, "EMPATE", -0.18f, -0.22f, 0.026f, COL_BLANCO);
        }

        // Botón PLAY (reiniciar)
        r.dibujarRect(0f, -0.38f, 0.50f, 0.12f, 0.10f, 0.25f, 0.10f);
        r.dibujarRect(0f, -0.38f, 0.46f, 0.10f, 0.20f, 0.60f, 0.20f);
        r.dibujarRect(0f, -0.38f, 0.40f, 0.08f, 0.40f, 0.85f, 0.40f);
        dibujarTexto7Seg(r, "PLAY", -0.10f, -0.38f, 0.028f, COL_BLANCO);
    }

    // ── Texto 7 segmentos ─────────────────────────────────────────────────────
    private void dibujarTexto7Seg(Renderer r, String texto, float startX,
            float cy, float esc, float[] color) {
        float ancho = esc * 1.2f;
        float gap = esc * 0.8f;
        float x = startX;
        for (char c : texto.toUpperCase().toCharArray()) {
            int idx = charIndex(c);
            if (idx >= 0)
                dibujarDigitoLetra(r, idx, x + ancho * 0.5f, cy, esc, color);
            x += ancho + gap;
        }
    }

    private int charIndex(char c) {
        if (c >= '0' && c <= '9')
            return c - '0';
        if (c >= 'A' && c <= 'Z')
            return 10 + (c - 'A');
        return -1;
    }

    private static final boolean[][] LETRAS_SEG = {
            { true, false, true, true, true, true, true }, // 0
            { false, false, false, true, false, true, false }, // 1
            { true, true, true, false, true, true, false }, // 2
            { true, true, true, false, true, false, true }, // 3
            { false, true, false, true, true, false, true }, // 4
            { true, true, true, true, false, false, true }, // 5
            { true, true, true, true, false, true, true }, // 6
            { true, false, false, false, true, false, true }, // 7
            { true, true, true, true, true, true, true }, // 8
            { true, true, true, true, true, false, true }, // 9
            { true, true, false, true, true, true, true }, // A
            { true, true, true, true, false, true, true }, // B
            { true, false, true, true, false, true, false }, // C
            { false, true, true, false, true, true, true }, // D
            { true, true, true, true, false, true, false }, // E
            { true, true, false, true, false, true, false }, // F
            { true, false, true, true, false, true, true }, // G
            { false, true, false, true, true, true, true }, // H
            { false, false, false, true, false, true, false }, // I
            { false, false, true, false, true, true, true }, // J
            { false, true, false, true, false, true, false }, // K
            { false, false, true, true, false, true, false }, // L
            { true, false, false, true, true, true, true }, // M
            { false, true, false, true, true, true, true }, // N
            { true, false, true, true, true, true, true }, // O
            { true, true, false, true, true, true, false }, // P
            { true, true, false, true, true, false, true }, // Q
            { true, true, false, true, true, true, true }, // R
            { true, true, true, true, false, false, true }, // S
            { true, false, false, false, false, true, false }, // T
            { false, false, true, true, true, true, true }, // U
            { false, false, true, true, true, true, true }, // V
            { false, false, true, true, true, true, true }, // W
            { false, true, false, true, true, true, true }, // X
            { false, true, true, true, true, false, true }, // Y
            { true, true, true, false, true, true, false }, // Z
    };

    private void dibujarDigitoLetra(Renderer r, int idx, float cx, float cy,
            float esc, float[] col) {
        if (idx < 0 || idx >= LETRAS_SEG.length)
            return;
        boolean[] seg = LETRAS_SEG[idx];
        float sw = esc * 1.50f, sh = esc * 0.50f, sv = esc * 1.50f;
        float ox = sw * 0.5f - sh * 0.5f, oy = sv * 0.5f + sh * 0.5f;
        float rc = col[0], g = col[1], b = col[2];
        if (seg[0])
            r.dibujarRect(cx, cy + oy, sw, sh, rc, g, b);
        if (seg[1])
            r.dibujarRect(cx, cy, sw, sh, rc, g, b);
        if (seg[2])
            r.dibujarRect(cx, cy - oy, sw, sh, rc, g, b);
        if (seg[3])
            r.dibujarRect(cx - ox, cy + oy * 0.5f, sh, sv, rc, g, b);
        if (seg[4])
            r.dibujarRect(cx + ox, cy + oy * 0.5f, sh, sv, rc, g, b);
        if (seg[5])
            r.dibujarRect(cx - ox, cy - oy * 0.5f, sh, sv, rc, g, b);
        if (seg[6])
            r.dibujarRect(cx + ox, cy - oy * 0.5f, sh, sv, rc, g, b);
    }

    // ── Helpers decorativos
    private void dibujarPajaro(Renderer r, float cx, float cy, float[] col) {
        r.dibujarRect(cx, cy, 0.11f, 0.080f, col[0], col[1], col[2]);
    }

    private void dibujarFlechaArriba(Renderer r, float cx, float cy, float[] col) {
        float rc = col[0], g = col[1], b = col[2];
        r.dibujarRect(cx, cy + 0.045f, 0.018f, 0.018f, rc, g, b);
        r.dibujarRect(cx, cy + 0.025f, 0.040f, 0.018f, rc, g, b);
        r.dibujarRect(cx, cy + 0.005f, 0.062f, 0.018f, rc, g, b);
    }

    private void dibujarTecla(Renderer r, float cx, float cy, float ancho,
            String etiqueta, float[] col) {
        r.dibujarRect(cx, cy, ancho + 0.04f, 0.083f,
                col[0] * 0.25f, col[1] * 0.25f, 0f);
        r.dibujarRect(cx, cy, ancho + 0.02f, 0.068f, 0.29f, 0.49f, 0.19f);
        float charW = 0.016f, gap = 0.008f;
        float total = etiqueta.length() * (charW + gap) - gap;
        dibujarTexto7Seg(r, etiqueta, cx - total * 0.5f, cy, charW, col);
    }
}