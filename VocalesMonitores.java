
//
// Es el ejercicio 4, pero SIN semáforo: la sección crítica se protege con
// un método synchronized. Fíjate en que ya no hay import, ni acquire/release,
// ni try/catch.
//
// 1) Rellena los huecos marcados con COMPLETAR, en orden (del 1 al 4).
// 2) Pruébalo con REPETICIONES = 1: tienen que salir 22 vocales.
// 3) Cámbialo a REPETICIONES = 100000: tienen que salir 2.200.000, SIEMPRE.
//    Ejecútalo varias veces.
// 4) Quita la palabra synchronized y vuelve a probar con 100000: ¿qué pasa?

public class VocalesMonitores {
    static final int REPETICIONES = 1;   // cuántas veces se repite la frase
    static String cadena;                // compartido: solo se LEE
    static int cantidad = 0;
            // compartido: se ESCRIBE -> sección crítica

    // COMPLETAR 3: este método es la sección crítica. Haz que sume 1 a
    //              "cantidad" y que solo pueda ejecutarlo un hilo a la vez.
    synchronized static void sumarVocal() {
        cantidad++;
    }

    static class Contador implements Runnable {
        char letra;                      // la vocal que busca ESTE hilo

        Contador(char l) {
            letra = l;
        }

        @Override
        public void run() {
            // COMPLETAR 4: recorre la cadena letra a letra y, cada vez que
            //              encuentres la letra de este hilo, llama a sumarVocal().
             for (int i = 0; i < cadena.length(); i++) {
                if (cadena.charAt(i) == letra) {
                    // COMPLETAR 5: protege SOLO la suma con el semáforo (acquire / release).
                    // Recuerda: acquire() obliga a usar try/catch.
                        sumarVocal();

                }
            }

        }
    }

     public static void main(String[] args) throws InterruptedException {
        cadena = "en un lugar de la mancha de cuyo nombre no quiero acordarme "
                .repeat(REPETICIONES);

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