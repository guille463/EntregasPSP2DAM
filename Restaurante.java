
import java.util.concurrent.Semaphore;

public class Restaurante {
    static final int SEGUNDO = 1000;          
    static final int PRECIO_PIZZA = 12;
    static final int PRECIO_BOCADILO = 6;

    static int pizzasMostrador = 0;
    static int bocadillosMostrador = 0;

    static int pizzasVendidas = 0;
    static int bocadillosVendidos = 0;
    static int recaudado = 0;

    static volatile boolean abierto = true;

    static Semaphore semPizzas = new Semaphore(1, true);
    static Semaphore semBocadillos = new Semaphore(1, true);
    static Semaphore semCaja = new Semaphore(1);

    static void paso(String texto, int segundos) throws InterruptedException {
        System.out.println(Thread.currentThread().getName() + ": " + texto
                + " (" + segundos + " s)");
        Thread.sleep(segundos * SEGUNDO);
    }

   
}