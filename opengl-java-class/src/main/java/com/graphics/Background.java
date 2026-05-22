package com.graphics; // Define el paquete donde se encuentra la clase

/**
 * Fondo estilo Flappy Bird original:
 * - Cielo en capas (el glClearColor ya pone el azul base)
 * - Ciudad/edificios al fondo (siluetas grises)
 * - Nubes redondeadas blancas
 * - Suelo: banda de tierra marrón oscura + banda de césped verde
 * con "dientes" (triángulos) para simular el borde dentado del original
 */
public class Background { // Clase que gestiona el renderizado del fondo del juego

    // ── Suelo ────────────────────────────────────────────────────────────────
    // El suelo ocupa desde Y = -0.78 hacia abajo
    private static final float CESPED_Y = -0.750f; // Coordenada Y donde empieza la franja verde del césped
    private static final float CESPED_ALTO = 0.030f; // Altura de la franja verde del césped

    // ── Edificios (silueta fija, no se mueven) ───────────────────────────────
    // Cada edificio se define con: {centroX, centroY, ancho, alto}
    private static final float[][] EDIFICIOS = {
            { -0.95f, -0.60f, 0.18f, 0.40f }, // Edificio 1: extremo izquierdo, mediano
            { -0.80f, -0.55f, 0.22f, 0.55f }, // Edificio 2: ancho y alto
            { -0.60f, -0.62f, 0.16f, 0.30f }, // Edificio 3: pequeño y bajo
            { -0.42f, -0.58f, 0.20f, 0.50f }, // Edificio 4: mediano
            { -0.25f, -0.66f, 0.14f, 0.22f }, // Edificio 5: el más pequeño
            { -0.05f, -0.60f, 0.24f, 0.60f }, // Edificio 6: el más alto (edificio grande)
            { 0.15f, -0.63f, 0.18f, 0.35f }, // Edificio 7: mediano-bajo
            { 0.35f, -0.55f, 0.22f, 0.55f }, // Edificio 8: ancho y alto (simétrico al 2)
            { 0.55f, -0.66f, 0.16f, 0.25f }, // Edificio 9: pequeño
            { 0.70f, -0.58f, 0.20f, 0.48f }, // Edificio 10: mediano
            { 0.88f, -0.62f, 0.18f, 0.38f }, // Edificio 11: mediano-bajo
            { 0.90f, -0.62f, 0.25f, 0.45f } // Edificio 12: extremo derecho, solapado con el 11
    };

    // ── Nubes ────────────────────────────────────────────────────────────────
    // Cada nube se define con: {centroX, centroY, escala}
    private static final float[][] NUBES = {
            { -0.70f, -0.08f, 0.20f }, // Nube 1: izquierda, tamaño mediano
            { -0.20f, -0.10f, 0.16f }, // Nube 2: centro-izquierda, pequeña
            { 0.30f, -0.15f, 0.24f }, // Nube 3: centro-derecha, la más grande
            { 0.78f, -0.12f, 0.18f } // Nube 4: derecha, tamaño mediano
    };

    public void render(Renderer r) { // Método principal que dibuja todos los elementos del fondo
        dibujarEdificios(r); // 1º dibuja los edificios (capa más lejana)
        dibujarNubes(r); // 2º dibuja las nubes encima de los edificios
        dibujarSuelo(r); // 3º dibuja el suelo encima de todo
    }

    // ── Edificios: silueta gris oscura en el fondo ───────────────────────────
    private void dibujarEdificios(Renderer r) {
        for (float[] e : EDIFICIOS) { // Itera sobre cada edificio definido en el array

            float x = e[0]; // Centro X del edificio
            float y = e[1]; // Centro Y del edificio
            float w = e[2]; // Ancho del edificio
            float h = e[3]; // Alto del edificio

            // ── BORDE NEGRO ── Dibuja un rectángulo negro ligeramente más grande para
            // simular borde
            r.dibujarRect(x, y, w + 0.02f, h + 0.02f, 0f, 0f, 0f);

            // ── CUERPO ── Dibuja el rectángulo principal del edificio en gris azulado
            r.dibujarRect(x, y, w, h, 0.55f, 0.62f, 0.65f);

            boolean esGrande = h > 0.45f; // Considera edificio grande si su alto supera 0.45 unidades

            float[] filasY; // Array con las posiciones Y de cada fila de ventanas

            if (esGrande) {
                // Edificio grande: 3 filas de ventanas distribuidas verticalmente
                filasY = new float[] {
                        y + h * 0.30f, // Fila superior
                        y + h * 0.10f, // Fila media
                        y - h * 0.10f // Fila inferior
                };
            } else {
                // Edificio normal: 2 filas de ventanas
                filasY = new float[] {
                        y + h * 0.25f, // Fila superior
                        y + h * 0.05f // Fila inferior
                };
            }

            for (float ventY : filasY) { // Itera sobre cada fila de ventanas
                for (int col = 0; col < 2; col++) { // Dibuja 2 ventanas por fila (columna 0 y 1)

                    float vx = x - w * 0.22f + col * w * 0.45f; // Calcula la posición X de cada ventana con separación
                                                                // proporcional al ancho

                    r.dibujarRect(vx, ventY, w * 0.20f, h * 0.14f, 0f, 0f, 0f); // Borde negro de la ventana
                                                                                // (ligeramente más grande)
                    r.dibujarRect(vx, ventY, w * 0.16f, h * 0.10f, 0.95f, 0.90f, 0.55f); // Interior de la ventana en
                                                                                         // color amarillo cálido (luz
                                                                                         // encendida)
                }
            }
        }
    }

    // ── Nubes: tres círculos superpuestos, estilo original 
    private void dibujarNubes(Renderer r) {
        for (float[] n : NUBES) { // Itera sobre cada nube definida
            float cx = n[0], cy = n[1], s = n[2]; // Extrae centro X, centro Y y escala de la nube

            r.dibujarCirculo(cx, cy, s * 1.10f, s * 0.70f, 1f, 1f, 1f); // Círculo central grande (más ancho y alto)
            r.dibujarCirculo(cx - s * 0.48f, cy - s * 0.08f, s * 0.80f, s * 0.55f, 1f, 1f, 1f); // Círculo izquierdo:
                                                                                                // más pequeño y
                                                                                                // desplazado hacia
                                                                                                // abajo
            r.dibujarCirculo(cx + s * 0.48f, cy - s * 0.08f, s * 0.80f, s * 0.55f, 1f, 1f, 1f); // Círculo derecho:
                                                                                                // simétrico al
                                                                                                // izquierdo
        }
    }

    // ── Suelo ────────────────────────────────────────────────────────────────
    private void dibujarSuelo(Renderer r) {

        r.dibujarRect(0f, -0.93f, 2.0f, 0.25f, 0.78f, 0.76f, 0.52f); // Tierra: rectángulo grande en tono arena/beige
                                                                     // que forma la base del suelo

        r.dibujarRect(0f, -0.82f, 2.0f, 0.015f, 0.65f, 0.55f, 0.20f); // Línea oscura marrón: borde superior de la
                                                                      // tierra para darle profundidad
        r.dibujarRect(0f, -0.765f, 2.0f, 0.015f, 0f, 0f, 0f); // Línea negra fina: separador entre la tierra y el césped

        float cespedY = -0.79f; // Coordenada Y del centro del césped
        float cespedAlto = 0.05f; // Altura de la banda de césped

        r.dibujarRect(0f, cespedY, 2.0f, cespedAlto, 0.45f, 0.80f, 0.20f); // Banda base del césped en verde uniforme

        int numFranjas = 35; // Número de franjas diagonales que se dibujan sobre el césped
        float ancho = 2.0f / numFranjas; // Ancho de cada franja (cubre toda la pantalla dividida equitativamente)

        for (int i = 0; i < numFranjas; i++) { // Itera sobre cada franja diagonal

            float x = -1.0f + i * ancho; // Calcula la posición X de inicio de cada franja

            if (i % 2 == 0) { // Solo dibuja en posiciones pares para crear el efecto alternado
                r.dibujarTriangulo(x, cespedY, ancho, cespedAlto,
                        0.35f, 0.70f, 0.18f); // Triángulo verde más oscuro: simula el borde dentado del césped original
            }
        }
    }

    /** Tope del suelo: las colisiones de los pájaros se detienen aquí. */
    public static float getSueloTop() {
        // Calcula el límite superior del suelo sumando la posición Y del césped
        // más la mitad de su alto, y restando un pequeño margen de ajuste
        return CESPED_Y + CESPED_ALTO * 0.5f - 0.1f; // ≈ -0.62f → límite de colisión con el suelo
    }
}