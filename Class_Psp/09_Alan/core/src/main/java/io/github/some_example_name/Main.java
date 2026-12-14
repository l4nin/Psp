
package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Implementación principal del juego. */
public class Main extends ApplicationAdapter {

    private SpriteBatch batch;

    // Camioneta
    private float velocidadCamioneta = 400f;
    private Texture camionetaImgD;
    private Texture camionetaImgI;
    private Sprite camionetaSprite;

    // Paquetes
    private Texture paqueteImg;
    private Texture paqueteAmImg;
    private final List<Sprite> paquetes = new ArrayList<>();

    // Gravedad
    private static final float GRAVEDAD = -250f;

    // Barra del almacén
    private final Texture[] almacenImagenes = new Texture[6];
    private Sprite almacenSprite;

    // Barra de vidas
    private final Texture[] vidaImagenes = new Texture[4];
    private Sprite vidaSprite;
    private int vidas = 3;

    // Almacén y productores
    private Almacen almacen;

    private Thread hiloProductor;
    private Thread hiloProductorAmarillo;
    private Thread hiloLogistica;

    // Avisos enviados por logística
    private final Queue<Boolean> avisosPaquetes =
        new ConcurrentLinkedQueue<>();

    private boolean juegoFinalizado = false;
    private boolean recursosLiberados = false;

    @Override
    public void create() {

        batch = new SpriteBatch();

        // Cargar imágenes de la camioneta
        camionetaImgD = new Texture("camionetaD.png");
        camionetaImgI = new Texture("camionetaI.png");

        camionetaSprite = new Sprite(camionetaImgD);
        camionetaSprite.setSize(128, 128);
        camionetaSprite.setPosition(10, 10);

        // Cargar paquetes
        paqueteImg = new Texture("paquete.png");
        paqueteAmImg = new Texture("paqueteAm.png");

        // Cargar imágenes del almacén
        for (int i = 0; i < almacenImagenes.length; i++) {
            almacenImagenes[i] = new Texture("almacen-" + i + ".png");
        }

        almacenSprite = new Sprite(almacenImagenes[0]);
        almacenSprite.setSize(
            160f,
            160f * almacenImagenes[0].getHeight()
                / almacenImagenes[0].getWidth()
        );

        // Cargar imágenes de las vidas
        for (int i = 0; i < vidaImagenes.length; i++) {
            vidaImagenes[i] = new Texture("vida-" + i + ".png");
        }

        vidaSprite = new Sprite(vidaImagenes[vidas]);
        vidaSprite.setSize(
            160f,
            160f * vidaImagenes[vidas].getHeight()
                / vidaImagenes[vidas].getWidth()
        );

        // Crear almacén
        almacen = new Almacen();

        // Crear los dos productores
        hiloProductor = new Thread(
            new Productor(almacen, false),
            "Productor normal"
        );

        hiloProductorAmarillo = new Thread(
            new Productor(almacen, true),
            "Productor amarillo"
        );

        // Crear logística
        hiloLogistica = new Thread(
            new Logistica(almacen, avisosPaquetes),
            "Logistica"
        );

        // Arrancar los tres hilos
        hiloProductor.start();
        hiloProductorAmarillo.start();
        hiloLogistica.start();
    }

    @Override
    public void render() {

        if (juegoFinalizado) {
            return;
        }

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        // Recibir los avisos de logística
        Boolean amarillo;

        while ((amarillo = avisosPaquetes.poll()) != null) {
            crearPaquete(amarillo);
        }

        // Actualizar barra del almacén
        int cantidad = almacen.getPaquetesAlmacenados();

        almacenSprite.setRegion(almacenImagenes[cantidad]);

        almacenSprite.setPosition(
            10f,
            Gdx.graphics.getHeight()
                - almacenSprite.getHeight() - 10f
        );

        // Actualizar barra de vidas
        vidaSprite.setRegion(vidaImagenes[vidas]);

        vidaSprite.setPosition(
            Gdx.graphics.getWidth()
                - vidaSprite.getWidth() - 10f,
            Gdx.graphics.getHeight()
                - vidaSprite.getHeight() - 10f
        );

        // Movimiento de la camioneta
        float delta = Gdx.graphics.getDeltaTime();
        float desplazamiento = velocidadCamioneta * delta;

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {

            if (camionetaSprite.getX()
                + camionetaSprite.getWidth()
                + desplazamiento < Gdx.graphics.getWidth()) {

                camionetaSprite.setRegion(camionetaImgD);
                camionetaSprite.translateX(desplazamiento);
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {

            if (camionetaSprite.getX() - desplazamiento > 0) {

                camionetaSprite.setRegion(camionetaImgI);
                camionetaSprite.translateX(-desplazamiento);
            }
        }

        // Actualizar los paquetes
        Iterator<Sprite> iterador = paquetes.iterator();

        while (iterador.hasNext()) {

            Sprite paquete = iterador.next();

            paquete.translateY(GRAVEDAD * delta);

            // Comprobar si la camioneta recoge el paquete
            if (camionetaSprite.getBoundingRectangle()
                .overlaps(paquete.getBoundingRectangle())) {

                iterador.remove();
            }

            // Comprobar si el paquete toca el suelo
            else if (paquete.getY() < 0f) {

                iterador.remove();

                vidas--;

                if (vidas <= 0) {
                    vidas = 0;
                    finalizarJuego();
                    return;
                }
            }
        }

        // Dibujar todos los elementos
        batch.begin();

        almacenSprite.draw(batch);
        vidaSprite.draw(batch);
        camionetaSprite.draw(batch);

        for (Sprite paquete : paquetes) {
            paquete.draw(batch);
        }

        batch.end();
    }

    /**
     * Crea un paquete normal o amarillo.
     *
     * @param amarillo indica el tipo de paquete.
     */
    public void crearPaquete(boolean amarillo) {

        Texture imagen = amarillo ? paqueteAmImg : paqueteImg;

        Sprite paquete = new Sprite(imagen);

        paquete.setSize(48, 48);

        float limiteX = Math.max(
            0f,
            Gdx.graphics.getWidth() - paquete.getWidth()
        );

        paquete.setPosition(
            MathUtils.random(limiteX),
            Math.max(
                0f,
                Gdx.graphics.getHeight() - paquete.getHeight()
            )
        );

        paquetes.add(paquete);
    }

    /**
     * Finaliza el juego e interrumpe todos los hilos.
     */
    private void finalizarJuego() {

        if (juegoFinalizado) {
            return;
        }

        juegoFinalizado = true;

        System.out.println("GAME OVER");

        // Interrumpir todos los hilos
        detenerHilos();

        // Cerrar el juego
        Gdx.app.exit();
    }

    /**
     * Interrumpe los hilos y espera a que terminen.
     */
    private void detenerHilos() {

        // Interrumpir los tres hilos
        if (hiloProductor != null) {
            hiloProductor.interrupt();
        }

        if (hiloProductorAmarillo != null) {
            hiloProductorAmarillo.interrupt();
        }

        if (hiloLogistica != null) {
            hiloLogistica.interrupt();
        }

        // Esperar a que terminen
        try {

            if (hiloProductor != null) {
                hiloProductor.join();
            }

            if (hiloProductorAmarillo != null) {
                hiloProductorAmarillo.join();
            }

            if (hiloLogistica != null) {
                hiloLogistica.join();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void dispose() {

        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;

        // Asegurar que los hilos están detenidos
        detenerHilos();

        // Liberar recursos gráficos
        batch.dispose();

        camionetaImgD.dispose();
        camionetaImgI.dispose();

        paqueteImg.dispose();
        paqueteAmImg.dispose();

        for (Texture imagen : almacenImagenes) {
            imagen.dispose();
        }

        for (Texture imagen : vidaImagenes) {
            imagen.dispose();
        }

        System.out.println("Recursos liberados correctamente.");
    }
}
