/**
 * Hilo que realiza un número fijo de restas sobre el contador compartido.
 */
public class Restador extends Thread {

    private final Contador contador;
    private final int repeticiones;

    public Restador(Contador contador, int repeticiones) {
        super("Restador");
        this.contador = contador;
        this.repeticiones = repeticiones;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < repeticiones; i++) {
                contador.restar(); // La espera y la alternancia las gestiona el Contador
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}