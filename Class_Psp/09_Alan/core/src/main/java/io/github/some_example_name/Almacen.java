package io.github.some_example_name;

import java.util.LinkedList;
import java.util.Queue;

public class Almacen {
    private static final int MAX_PAQUETES = 5;

    // false = paquete normal
    // true = paquete amarillo
    private final Queue<Boolean> paquetes = new LinkedList<>();

    public synchronized void almacenar(boolean amarillo)
        throws InterruptedException {

        // Esperar si el almacén está lleno
        while (paquetes.size() >= MAX_PAQUETES) {
            wait();
        }

        paquetes.offer(amarillo);

        System.out.println("Paquete almacenado: " + amarillo);

        notifyAll();
    }

    public synchronized boolean servir()
        throws InterruptedException {

        // Esperar si el almacén está vacío
        while (paquetes.isEmpty()) {
            wait();
        }

        boolean amarillo = paquetes.poll();

        System.out.println("Paquete servido: " + amarillo);

        notifyAll();

        return amarillo;
    }

    public synchronized int getPaquetesAlmacenados() {
        return paquetes.size();
    }
}
