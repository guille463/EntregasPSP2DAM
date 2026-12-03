// EJERCICIO 4 · Contar vocales con 5 hilos y un SEMÁFORO
//
// Cinco hilos (uno por vocal) recorren el mismo texto. Cada vez que un hilo
// encuentra SU vocal, suma 1 en la variable compartida "cantidad".
//
// 1) Rellena los huecos marcados con COMPLETAR, en orden (del 1 al 5).
// 2) Pruébalo con REPETICIONES = 1: tienen que salir 22 vocales.
// 3) Cámbialo a REPETICIONES = 100000: tienen que salir 2.200.000, SIEMPRE.
//    Ejecútalo varias veces.
// 4) Quita el semáforo (y su try/catch, o no compila) y vuelve a probar
//    con 100000: ¿qué pasa? ¿Y con REPETICIONES = 1?

import java.util.concurrent.Semaphore;

public class EjercicioSemaforos {
    static final int REPETICIONES = 1; // cuántas veces se repite la frase
    static String cadena; // compartido: solo se LEE
    static int cantidad = 0; // compartido: se ESCRIBE -> sección crítica
    static Semaphore sem; // UN semáforo para todos los hilos

    static class Contador implements Runnable {
        char letra; // la vocal que busca ESTE hilo

        Contador(char l) {
            letra = l;
        }

        @Override
        public void run() {
            // COMPLETAR 4: recorre la cadena letra a letra (pista: length() y charAt(i)).
            // Si la letra es la de este hilo, suma 1 a "cantidad".
            for (int i = 0; i < cadena.length(); i++) {
                if (cadena.charAt(i) == letra) {
                    // COMPLETAR 5: protege SOLO la suma con el semáforo (acquire / release).
                    // Recuerda: acquire() obliga a usar try/catch.
                    try {
                        sem.acquire();
                        cantidad++;
                        sem.release();

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }

                }
            }

        }
    }

    public static void main(String[] args) throws InterruptedException {
        cadena = "en un lugar de la mancha de cuyo nombre no quiero acordarme "
                .repeat(REPETICIONES);

        // COMPLETAR 1: crea el semáforo con 1 permiso (un hilo a la vez)
        sem = new Semaphore(1);
        

        char[] vocales = { 'a', 'e', 'i', 'o', 'u' };
        Thread[] hilos = new Thread[5];

        // COMPLETAR 2: para cada vocal, crea su Contador, mételo en un Thread,
        // guárdalo en el array "hilos" y arráncalo
        for (int i = 0; i < vocales.length; i++) {
            Contador contador = new Contador(vocales[i]); 
            hilos[i] = new Thread(contador);
            hilos[i].start();
        }

        // COMPLETAR 3: espera a que terminen los 5 hilos
        for (int i = 0; i < hilos.length; i++) {
            hilos[i].join();
        }

        System.out.println("Se han encontrado " + cantidad + " vocales (deberían ser "
                + 22 * REPETICIONES + ")");
    }
}
