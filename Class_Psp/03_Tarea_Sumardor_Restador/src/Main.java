public class Main {

    public static void main(String[] args) throws InterruptedException {
        Contador contador = new Contador(0);
        int repeticiones = 5;

        Sumador sumador = new Sumador(contador, repeticiones);
        Restador restador = new Restador(contador, repeticiones);

        sumador.start();
        restador.start();

        // Esperamos a que ambos hilos terminen
        sumador.join();
        restador.join();

        System.out.println("Valor final: " + contador.getValor());
    }
}