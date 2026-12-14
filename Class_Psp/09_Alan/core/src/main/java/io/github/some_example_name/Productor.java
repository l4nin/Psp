package io.github.some_example_name;

import java.util.concurrent.ThreadLocalRandom;

public class Productor implements Runnable {

    private final Almacen almacen;
    private final boolean amarillo;

    public Productor(Almacen almacen, boolean amarillo) {
        this.almacen = almacen;
        this.amarillo = amarillo;
    }

    @Override
    public void run() {

        try {

            while (!Thread.currentThread().isInterrupted()) {

                // Tiempo aleatorio entre 1 y 3 segundos
                Thread.sleep(
                    ThreadLocalRandom.current().nextInt(1000, 3001)
                );

                almacen.almacenar(amarillo);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Productor finalizado.");
        }
    }
}
