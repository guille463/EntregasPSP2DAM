
import java.util.concurrent.Semaphore;

public class Restaurante {
    static final int SEGUNDO = 1000;          
    static final int PRECIO_PIZZA = 12;
    static final int PRECIO_BOCADILLO = 6;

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

    // ------------------- PIZZERO-------------------
    static class Pizzero extends Thread {
        Pizzero() {
            super("Pizzero");                   
        }

        @Override
        public void run() {
            try {
                while (abierto) {
                   
                    paso("estirando la masa", 2);
                    paso("poniendo los ingredientes", 1);
                    paso("cocinando la pizza", 5);

                    semPizzas.acquire();              
                    pizzasMostrador++;
                    System.out.println(getName() + ": pizza lista. En el mostrador hay "
                            + pizzasMostrador);
                    semPizzas.release();                
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println(getName() + ": el restaurante ha cerrado, dejo de cocinar");
        }
    }

    // -------------------- BOCATERO--------------------
    static class Bocatero extends Thread {
        Bocatero() {
            super("Bocatero");
        }

        @Override
        public void run() {
            try {
                while (abierto) {
                    paso("cortando el pan", 1);
                    paso("poniendo mayonesa", 1);
                    paso("poniendo el resto de ingredientes", 2);
                    paso("envolviendo el bocadillo", 3);

                    semBocadillos.acquire();
                    bocadillosMostrador++;
                    System.out.println(getName() + ": bocadillo listo. En el mostrador hay "
                            + bocadillosMostrador);
                    semBocadillos.release();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println(getName() + ": el restaurante ha cerrado, dejo de cocinar");
        }
    }

}