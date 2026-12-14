package io.github.some_example_name;

import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class Logistica implements Runnable {

    private final Almacen almacen;
    private final Queue<Boolean> avisosPaquetes;

    public Logistica(Almacen almacen, Queue<Boolean> avisosPaquetes) {

        this.almacen = almacen;
        this.avisosPaquetes = avisosPaquetes;
    }

    @Override
    public void run() {

        try {

            while (!Thread.currentThread().isInterrupted()) {

                // Tiempo aleatorio de servicio
                Thread.sleep(
                    ThreadLocalRandom.current().nextInt(1000, 2501)
                );

                // Obtener el tipo de paquete
                boolean amarillo = almacen.servir();

                // Avisar al juego
                avisosPaquetes.offer(amarillo);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Logística finalizada.");
        }
    }
}
