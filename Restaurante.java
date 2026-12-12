
import java.util.Random;
import java.util.Scanner;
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

    // ------------------CLIENTE----------
    static class Cliente extends Thread {

        Cliente(int id) {
            super("Cliente " + id);             
        }

        @Override
        public void run() {
            Random r = new Random();
            String id = getName();
            try {
                
                System.out.println(id + ": entra y esta decidiendo...");
                sleep(10 * SEGUNDO);            
                boolean quierePizza = r.nextBoolean();
                int quiere = r.nextInt(4) + 1;          
                String producto = quierePizza ? "pizza(s)" : "bocadillo(s)";
                Semaphore sem = quierePizza ? semPizzas : semBocadillos;
                System.out.println(id + ": quiere " + quiere + " " + producto);

                int falta = quiere;
                while (falta > 0) {
                    sem.acquire();                      
                    int coge;
                    if (quierePizza) {
                        coge = Math.min(pizzasMostrador, falta);
                        pizzasMostrador -= coge;
                    } else {
                        coge = Math.min(bocadillosMostrador, falta);
                        bocadillosMostrador -= coge;
                    }
                    sem.release();                      

                    falta -= coge;
                    System.out.println(id + ": coge " + coge + " " + producto
                            + ", le faltan " + falta);

                    if (falta > 0) {
                        sleep(10 * SEGUNDO);
                    }
                }

                int total = quiere * (quierePizza ? PRECIO_PIZZA : PRECIO_BOCADILLO);

                semCaja.acquire();
                if (quierePizza) {
                    pizzasVendidas += quiere;
                } else {
                    bocadillosVendidos += quiere;
                }
                recaudado += total;
                semCaja.release();

                System.out.println(id + ": paga " + total
                        + " € y se despide. ¡Adiós!");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // ------------------ MAIN------------------
    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        System.out.print("¿Cuántos clientes entran en el restaurante? ");
        int numClientes = sc.nextInt();
        sc.close();

        
        Pizzero pizzero = new Pizzero();
        Bocatero bocatero = new Bocatero();
        pizzero.start();
        bocatero.start();

        
        Cliente[] clientes = new Cliente[numClientes];
        for (int i = 0; i < numClientes; i++) {
            clientes[i] = new Cliente(i + 1);
            clientes[i].start();
        }
   
        for (Cliente c : clientes) {
            c.join();
        }

        abierto = false;
        System.out.println("RESTAURANTE: todos los clientes servidos. Cerramos.");
        pizzero.join();
        bocatero.join();

        System.out.println("========== RESUMEN DEL DÍA ==========");
        System.out.println("Pizzas vendidas:     " + pizzasVendidas);
        System.out.println("Bocadillos vendidos: " + bocadillosVendidos);
        System.out.println("Recaudado:           " + recaudado + " €");
    }
}