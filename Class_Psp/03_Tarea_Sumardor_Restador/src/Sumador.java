/**
 * Hilo que realiza un número fijo de sumas sobre el contador compartido.
 */
public class Sumador extends Thread {

    private final Contador contador;
    private final int repeticiones;

    public Sumador(Contador contador, int repeticiones) {
        super("Sumador");
        this.contador = contador;
        this.repeticiones = repeticiones;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < repeticiones; i++) {
                contador.sumar(); // La espera y la alternancia las gestiona el Contador
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Se restaura el estado de interrupción
        }
    }
}