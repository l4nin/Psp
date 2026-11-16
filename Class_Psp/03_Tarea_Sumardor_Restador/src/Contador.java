/**
 * Memoria compartida entre los hilos Sumador y Restador.
 * Contiene toda la lógica de sincronización y de alternancia.
 */
public class Contador {

    // Valor compartido que modifican los hilos
    private int valor;

    // Controla el turno: true = le toca al sumador, false = le toca al restador
    private boolean turnoSumador;

    public Contador(int valorInicial) {
        this.valor = valorInicial;
        this.turnoSumador = true; // Siempre empieza el sumador
    }

    /**
     * Suma 1 al contador. Solo puede ejecutarse cuando es el turno del sumador.
     * synchronized: solo un hilo a la vez puede entrar en el método.
     */
    public synchronized void sumar() throws InterruptedException {
        // Si no es mi turno, me pongo en espera y libero el monitor.
        // Se usa while (y no if) para volver a comprobar la condición al despertar.
        while (!turnoSumador) {
            wait();
        }

        valor++;
        System.out.println(Thread.currentThread().getName() + " suma -> " + valor);

        turnoSumador = false; // Ahora le toca al restador
        notifyAll();          // Despierta a los hilos que están esperando
    }

    /**
     * Resta 1 al contador. Solo puede ejecutarse cuando es el turno del restador.
     */
    public synchronized void restar() throws InterruptedException {
        // Si no es mi turno, espero
        while (turnoSumador) {
            wait();
        }

        valor--;
        System.out.println(Thread.currentThread().getName() + " resta -> " + valor);

        turnoSumador = true; // Ahora le toca al sumador
        notifyAll();         // Despierta a los hilos que están esperando
    }

    /**
     * Devuelve el valor actual del contador.
     */
    public synchronized int getValor() {
        return valor;
    }
}