package com.graphics; // Define el paquete donde se encuentra la clase

import javax.sound.sampled.*; // Importa toda la API de audio de Java (AudioSystem, Clip, AudioInputStream, etc.)
import java.io.File; // Para referenciar archivos de audio en el sistema de archivos
import java.io.IOException; // Excepción para errores de lectura de archivo

public class SoundManager { // Clase que gestiona la carga y reproducción de todos los efectos de sonido del
                            // juego

    private Clip jumpClip; // Clip de audio para el sonido de salto del pájaro
    private Clip pointClip; // Clip de audio para el sonido al sumar un punto
    private Clip hitClip; // Clip de audio para el sonido de colisión/muerte
    private Clip resClip; // Clip de audio para el sonido de reinicio del juego

    public void init() { // Carga todos los archivos de audio en memoria al iniciar el juego
        jumpClip = loadClip("/Users/kevinfranco/Desktop/MAVEN/opengl-java-class/src/main/java/com/graphics/sound/jump.wav"); 
                // Carga el sonido de salto desde la ruta absoluta
        pointClip = loadClip("/Users/kevinfranco/Desktop/MAVEN/opengl-java-class/src/main/java/com/graphics/sound/score.wav"); 
        hitClip = loadClip("/Users/kevinfranco/Desktop/MAVEN/opengl-java-class/src/main/java/com/graphics/sound/hit.wav");
        resClip = loadClip("/Users/kevinfranco/Desktop/MAVEN/opengl-java-class/src/main/java/com/graphics/sound/swooshing.wav");
    }

    private Clip loadClip(String path) { // Carga un archivo .wav desde disco y lo prepara para reproducción inmediata
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path)); // Lee el archivo WAV y lo
                                                                                      // decodifica en un stream de
                                                                                      // audio
            Clip clip = AudioSystem.getClip(); // Obtiene una línea de audio (Clip) del sistema operativo
            clip.open(audio); // Carga todo el audio del stream en memoria (permite reproducción instantánea)
            return clip; // Devuelve el clip listo para reproducir
        } catch (UnsupportedAudioFileException e) { // El archivo no es un formato de audio soportado (no es WAV válido)
            e.printStackTrace();
        } catch (IOException e) { // Error al leer el archivo (ruta incorrecta, sin permisos, etc.)
            e.printStackTrace();
        } catch (LineUnavailableException e) { // El sistema de audio del SO no tiene líneas disponibles
            e.printStackTrace();
        }
        return null; // Si hubo cualquier error, devuelve null (el juego continuará sin ese sonido)
    }

    private void play(Clip clip) {
        if (clip == null)
            return; // Si el clip no se cargó correctamente, no hace nada (evita
                    // NullPointerException)

        if (clip.isRunning()) { // Si el sonido ya se está reproduciendo...
            clip.stop(); // ...lo detiene para poder reiniciarlo desde el principio
        }
        clip.setFramePosition(0); // Rebobina el clip al primer fotograma (inicio del audio)
        clip.start(); // Comienza la reproducción del clip
    }

    public void playJump() { // Reproduce el sonido de salto (llamado cada vez que un pájaro salta)
        play(jumpClip);
    }

    public void playPoint() { // Reproduce el sonido de punto (llamado al cruzar una tubería)
        play(pointClip);
    }

    public void playHit() { // Reproduce el sonido de golpe (llamado al morir un pájaro)
        play(hitClip);
    }

    public void playRes() { // Reproduce el sonido de reinicio (llamado al presionar R en game over)
        play(resClip);
    }

    public void cleanup() { // Libera todos los recursos de audio al cerrar el juego
        if (jumpClip != null)
            jumpClip.close(); // Cierra y libera la línea de audio del salto
        if (pointClip != null)
            pointClip.close(); // Cierra y libera la línea de audio del punto
        if (hitClip != null)
            hitClip.close(); // Cierra y libera la línea de audio del golpe
        if (resClip != null)
            resClip.close(); // Cierra y libera la línea de audio del reinicio
    }
}