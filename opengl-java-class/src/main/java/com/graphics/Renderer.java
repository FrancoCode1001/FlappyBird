package com.graphics; // Define el paquete donde se encuentra la clase

import java.nio.FloatBuffer; // Buffer de memoria nativa para pasar vértices a la GPU
import org.lwjgl.BufferUtils; // Utilidad de LWJGL para crear buffers compatibles con OpenGL
import org.lwjgl.opengl.GL11; // OpenGL 1.1: funciones base (clear, draw, tipos)
import org.lwjgl.opengl.GL15; // OpenGL 1.5: gestión de VBOs (Vertex Buffer Objects)
import org.lwjgl.opengl.GL20; // OpenGL 2.0: shaders y uniforms
import org.lwjgl.opengl.GL30; // OpenGL 3.0: gestión de VAOs (Vertex Array Objects)

public class Renderer { // Clase que encapsula todo el pipeline de renderizado OpenGL

    private int programa; // ID del programa de shaders compilado y enlazado en la GPU

    private int vaoQuad, vboQuad; // IDs del VAO y VBO del rectángulo base (2 triángulos)
    private int vaoTri, vboTri; // IDs del VAO y VBO del triángulo base (apunta a +X)
    private int vaoCir, vboCir; // IDs del VAO y VBO del círculo base (triangle fan)

    private static final int SEGMENTOS_CIRCULO = 32; // Número de segmentos del círculo: más = más suave

    private int uOffsetLocation; // Localización del uniform 'uOffset' en el shader (posición XY)
    private int uScaleLocation; // Localización del uniform 'uScale' en el shader (ancho/alto)
    private int uColorLocation; // Localización del uniform 'uColor' en el shader (RGB)

    public Renderer() { // Constructor: prepara todo el pipeline gráfico al iniciarse
        crearShaders(); // Compila y enlaza los shaders de vértice y fragmento
        crearQuadBase(); // Sube a la GPU la geometría base del rectángulo
        crearTrianguloBase(); // Sube a la GPU la geometría base del triángulo
        crearCirculoBase(); // Sube a la GPU la geometría base del círculo
    }

    // ── Shaders ──────────────────────────────────────────────────────────────
    private void crearShaders() {
        // Shader de vértice: transforma cada vértice aplicando escala y offset
        String vertexSrc = """
                #version 330 core
                layout (location = 0) in vec3 aPos;  // Posición del vértice en espacio local (-0.5 a 0.5)
                uniform vec2 uOffset;                 // Posición del centro del objeto en pantalla
                uniform vec2 uScale;                  // Tamaño del objeto (ancho, alto)
                void main() {
                    vec2 finalPos = aPos.xy * uScale + uOffset; // Escala el vértice y lo desplaza al centro
                    gl_Position = vec4(finalPos, aPos.z, 1.0);  // Emite la posición final en clip space
                }
                """;

        // Shader de fragmento: pinta cada píxel con el color uniforme recibido
        String fragmentSrc = """
                #version 330 core
                uniform vec3 uColor;    // Color RGB del objeto
                out vec4 fragColor;     // Color de salida del píxel (RGBA)
                void main() {
                    fragColor = vec4(uColor, 1.0); // Asigna el color con alpha = 1 (totalmente opaco)
                }
                """;

        int vs = GL20.glCreateShader(GL20.GL_VERTEX_SHADER); // Crea un objeto shader de tipo vértice en la GPU
        GL20.glShaderSource(vs, vertexSrc); // Asocia el código fuente al shader de vértice
        GL20.glCompileShader(vs); // Compila el shader de vértice en la GPU
        comprobarShader(vs, "Vertex"); // Verifica que la compilación fue exitosa

        int fs = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER); // Crea un objeto shader de tipo fragmento en la GPU
        GL20.glShaderSource(fs, fragmentSrc); // Asocia el código fuente GLSL al shader de fragmento
        GL20.glCompileShader(fs); // Compila el shader de fragmento en la GPU
        comprobarShader(fs, "Fragment"); // Verifica que la compilación fue exitosa

        programa = GL20.glCreateProgram(); // Crea el programa de shaders (contenedor que une vértice + fragmento)
        GL20.glAttachShader(programa, vs); // Adjunta el shader de vértice al programa
        GL20.glAttachShader(programa, fs); // Adjunta el shader de fragmento al programa
        GL20.glLinkProgram(programa); // Enlaza ambos shaders formando el pipeline completo

        // Verifica que el enlazado fue exitoso
        if (GL20.glGetProgrami(programa, GL20.GL_LINK_STATUS) == GL11.GL_FALSE)
            throw new RuntimeException("Error al enlazar programa: " + GL20.glGetProgramInfoLog(programa));

        // Obtiene las localizaciones de los uniforms para poder enviarles datos desde
        // Java
        uOffsetLocation = GL20.glGetUniformLocation(programa, "uOffset"); // Localiza 'uOffset' en el shader
        uScaleLocation = GL20.glGetUniformLocation(programa, "uScale"); // Localiza 'uScale' en el shader
        uColorLocation = GL20.glGetUniformLocation(programa, "uColor"); // Localiza 'uColor' en el shader

        // Si algún uniform devuelve -1, no fue encontrado (probablemente eliminado por
        // el compilador GLSL)
        if (uOffsetLocation == -1 || uScaleLocation == -1 || uColorLocation == -1)
            throw new RuntimeException("No se pudieron obtener uniforms del shader");

        GL20.glDeleteShader(vs); // Libera el shader de vértice de la GPU (ya está enlazado al programa)
        GL20.glDeleteShader(fs); // Libera el shader de fragmento de la GPU (ya está enlazado al programa)
    }

    private void comprobarShader(int shader, String tipo) {
        // Si la compilación falló (GL_FALSE), lanza excepción con el log de errores del
        // shader
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE)
            throw new RuntimeException(tipo + " shader: " + GL20.glGetShaderInfoLog(shader));
    }

    // ── Geometría base 
    private void crearQuadBase() {
        // Rectángulo unitario centrado en el origen, definido con 2 triángulos (6
        // vértices)
        // Cada vértice: (x, y, z) — z siempre 0 (2D)
        float[] v = {
                -0.5f, -0.5f, 0f, // Triángulo 1: vértice inferior-izquierdo
                0.5f, -0.5f, 0f, // Triángulo 1: vértice inferior-derecho
                0.5f, 0.5f, 0f, // Triángulo 1: vértice superior-derecho
                -0.5f, -0.5f, 0f, // Triángulo 2: vértice inferior-izquierdo (compartido)
                0.5f, 0.5f, 0f, // Triángulo 2: vértice superior-derecho (compartido)
                -0.5f, 0.5f, 0f // Triángulo 2: vértice superior-izquierdo
        };
        int[] ids = crearVAO(v); // Sube los vértices a la GPU y obtiene los IDs
        vaoQuad = ids[0]; // Guarda el ID del VAO del rectángulo
        vboQuad = ids[1]; // Guarda el ID del VBO del rectángulo
    }

    /**
     * Triángulo apuntando a +X (para pico). Espejado en X = apunta a -X (para
     * cola).
     */
    private void crearTrianguloBase() {
        // Triángulo isósceles centrado en el origen, la punta apunta a la derecha (+X)
        float[] v = {
                -0.5f, -0.5f, 0f, // Vértice inferior-izquierdo (base inferior)
                -0.5f, 0.5f, 0f, // Vértice superior-izquierdo (base superior)
                0.5f, 0.0f, 0f // Vértice derecho (punta)
        };
        int[] ids = crearVAO(v); // Sube los vértices a la GPU
        vaoTri = ids[0]; // Guarda el ID del VAO del triángulo
        vboTri = ids[1]; // Guarda el ID del VBO del triángulo
    }

    private void crearCirculoBase() {
        int total = SEGMENTOS_CIRCULO + 2; // Total de vértices: centro + (N segmentos + 1 para cerrar el abanico)
        float[] v = new float[total * 3]; // Cada vértice tiene 3 componentes (x, y, z)
        int i = 0;

        // Primer vértice: centro del círculo (origin del triangle fan)
        v[i++] = 0f;
        v[i++] = 0f;
        v[i++] = 0f;

        // Genera los vértices del perímetro distribuyendo ángulos uniformemente
        for (int s = 0; s <= SEGMENTOS_CIRCULO; s++) {
            double a = 2.0 * Math.PI * s / SEGMENTOS_CIRCULO; // Ángulo en radianes para este segmento
            v[i++] = (float) Math.cos(a) * 0.5f; // Coordenada X del perímetro (radio = 0.5)
            v[i++] = (float) Math.sin(a) * 0.5f; // Coordenada Y del perímetro (radio = 0.5)
            v[i++] = 0f; // Z siempre 0 (2D)
        }
        int[] ids = crearVAO(v); // Sube los vértices del círculo a la GPU
        vaoCir = ids[0]; // Guarda el ID del VAO del círculo
        vboCir = ids[1]; // Guarda el ID del VBO del círculo
    }

    private int[] crearVAO(float[] vertices) {
        int vao = GL30.glGenVertexArrays(); // Genera un VAO: objeto que recuerda cómo leer los datos del VBO
        GL30.glBindVertexArray(vao); // Activa el VAO para que las siguientes operaciones queden registradas en él

        int vbo = GL15.glGenBuffers(); // Genera un VBO: buffer de memoria en la GPU para los vértices
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo); // Activa el VBO como buffer de vértices activo

        FloatBuffer buf = BufferUtils.createFloatBuffer(vertices.length); // Crea un buffer nativo (fuera del heap de
                                                                          // Java)
        buf.put(vertices).flip(); // Copia los vértices al buffer nativo y lo prepara para lectura (flip invierte
                                  // posición/límite)

        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buf, GL15.GL_STATIC_DRAW); // Envía los datos a la GPU (STATIC_DRAW = no
                                                                           // cambian)

        // Indica al shader cómo interpretar los datos del VBO:
        // atributo 0, 3 componentes float, sin normalizar, stride = 3 floats, offset =
        // 0
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 3 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0); // Activa el atributo 0 (aPos) para que el shader lo pueda leer

        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0); // Desvincula el VBO (el VAO ya recordó la configuración)
        GL30.glBindVertexArray(0); // Desvincula el VAO para evitar modificaciones accidentales

        return new int[] { vao, vbo }; // Devuelve los IDs para que el llamador los guarde
    }

    // ── API pública ──────────────────────────────────────────────────────────

    public void beginFrame() {
        GL11.glClearColor(0.49f, 0.78f, 0.93f, 1.0f); // Establece el color de fondo: azul celeste del Flappy Bird
                                                      // original
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT); // Limpia el buffer de color con el color establecido
        GL20.glUseProgram(programa); // Activa el programa de shaders para el frame
    }

    /** Rectángulo centrado en (x, y). */
    public void dibujarRect(float x, float y, float ancho, float alto,
            float r, float g, float b) {
        setUniforms(x, y, ancho, alto, r, g, b); // Envía posición, tamaño y color al shader
        GL30.glBindVertexArray(vaoQuad); // Activa la geometría del rectángulo
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6); // Dibuja los 6 vértices (2 triángulos = 1 rectángulo)
    }

    /**
     * Triángulo. Si ancho > 0 apunta a la derecha (+X), si ancho < 0 apunta a la
     * izquierda.
     */
    public void dibujarTriangulo(float x, float y, float ancho, float alto,
            float r, float g, float b) {
        setUniforms(x, y, ancho, alto, r, g, b); // Envía posición, tamaño y color al shader
        GL30.glBindVertexArray(vaoTri); // Activa la geometría del triángulo
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3); // Dibuja los 3 vértices del triángulo
    }

    /** Círculo y elipse centrado en (x, y). */
    public void dibujarCirculo(float x, float y, float ancho, float alto, float r, float g, float b) {
        setUniforms(x, y, ancho, alto, r, g, b); // Envía posición, tamaño y color al shader
        GL30.glBindVertexArray(vaoCir); // Activa la geometría del círculo
        // TRIANGLE_FAN: conecta el centro con cada par de vértices adyacentes del perímetro
        GL11.glDrawArrays(GL11.GL_TRIANGLE_FAN, 0, SEGMENTOS_CIRCULO + 2); // Dibuja centro + N+1 vértices del perímetro
    }

    private void setUniforms(float x, float y, float ancho, float alto, float r, float g, float b) {
        GL20.glUseProgram(programa); // Asegura que el programa de shaders está activo
        GL20.glUniform2f(uOffsetLocation, x, y); // Envía la posición (x, y) al shader como uniform uOffset
        GL20.glUniform2f(uScaleLocation, ancho, alto); // Envía el tamaño (ancho, alto) al shader como uniform uScale
        GL20.glUniform3f(uColorLocation, r, g, b); // Envía el color RGB al shader como uniform uColor
    }

    public void cleanup() {
        GL30.glDeleteVertexArrays(vaoQuad); // Libera el VAO del rectángulo de la memoria de la GPU
        GL15.glDeleteBuffers(vboQuad); // Libera el VBO del rectángulo de la memoria de la GPU
        GL30.glDeleteVertexArrays(vaoTri); // Libera el VAO del triángulo de la memoria de la GPU
        GL15.glDeleteBuffers(vboTri); // Libera el VBO del triángulo de la memoria de la GPU
        GL30.glDeleteVertexArrays(vaoCir); // Libera el VAO del círculo de la memoria de la GPU
        GL15.glDeleteBuffers(vboCir); // Libera el VBO del círculo de la memoria de la GPU
        GL20.glDeleteProgram(programa); // Libera el programa de shaders de la memoria de la GPU
    }
}