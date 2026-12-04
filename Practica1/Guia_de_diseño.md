# Guía de diseño · Práctica 1: Restaurante de comida rápida

## 1. ¿Qué hilos hay y cuántos de cada tipo? ¿Quién los crea y quién espera a quién?

* **Tipos y cantidad de hilos:**
  * `Pizzero`: **1 hilo**.
  * `Bocatero`: **1 hilo**.
  * `Cliente`: **N hilos** (tantos como clientes haya).
* **Quién los crea:** El hilo principal (`Restaurante`, desde el `main`) instancia y arranca (`.start()`) todos los hilos: el `Pizzero`, el `Bocatero` y los N hilos `Cliente`.
* **Quién espera a quién:**
  1. `Restaurante` espera primero a que terminen **todos los hilos `Cliente`** (mediante `.join()`).
  2. Una vez todos los clientes han sido servidos y han pagado, `Restaurante` cierra el local y espera a que terminen **`Pizzero` y `Bocatero`** (mediante `.join()`), antes de imprimir el resumen final.

---

## 2. ¿Qué variables comparten varios hilos? Para cada una: quién la lee y quién la modifica.

| Variable compartida | Tipo | Quién la lee | Quién la modifica |
| :--- | :--- | :--- | :--- |
| `pizzasMostrador` | `int` | `Pizzero`, `Cliente` (los que piden pizza) | `Pizzero` (+1 al dejar una pizza) y `Cliente` (-$k$ al coger pizzas) |
| `bocadillosMostrador` | `int` | `Bocatero`, `Cliente` (los que piden bocadillo) | `Bocatero` (+1 al dejar un bocadillo) y `Cliente` (-$k$ al coger bocadillos) |
| `pizzasVendidas` | `int` | `Cliente`, `Restaurante` (al final) | `Cliente` (al pagar su pedido de pizzas) |
| `bocadillosVendidos` | `int` | `Cliente`, `Restaurante` (al final) | `Cliente` (al pagar su pedido de bocadillos) |
| `dineroRecaudado` (o `caja`) | `int` / `double` | `Cliente`, `Restaurante` (al final) | `Cliente` (al pagar: `cantidad * 12` si es pizza, `cantidad * 6` si es bocadillo) |
| `restauranteAbierto` | `volatile boolean` | `Pizzero`, `Bocatero` | `Restaurante` (se inicia a `true` y pasa a `false` al irse todos los clientes) |

---

## 3. ¿Cuántos semáforos necesitáis, con qué valor inicial, y qué protege cada uno?

Se necesitan 3, todos compartidos entre los hilos e inicializados a 1:

1. **`semMostradorPizzas = new Semaphore(1)`**: Protege el acceso al mostrador de pizzas (`pizzasMostrador`). Garantiza que en ese mostrador solo haya una persona a la vez.
2. **`semMostradorBocadillos = new Semaphore(1)`**: Protege el acceso al mostrador de bocadillos (`bocadillosMostrador`). Garantiza que solo esté o el `Bocatero` dejando o un `Cliente` cogiendo.
3. **`semCaja = new Semaphore(1)`**: Protege la sección crítica del pago (`pizzasVendidas`, `bocadillosVendidos` y `dineroRecaudado`) para evitar condiciones de carrera si dos clientes terminan y pagan a la vez.
---

## 4. Pseudocódigo del `run()` del `Cliente` con `acquire()` y `release()`

```java
método run():
    // Elegir pedido al azar 
    producto = elegirAlAzar("pizza", "bocadillo")
    cantidad = randomEntre(1, 4)
    pendientes = cantidad
    imprimir("Cliente elige " + cantidad + " de " + producto)
    dormir(10 * SEGUNDO)

    // Seleccionar que mostrador y semáforo usar segun el producto
    si producto == "pizza":
        semMostrador = semMostradorPizzas
    si no:
        semMostrador = semMostradorBocadillos

    // Coger productos del mostrador hasta completar el pedido
    mientras pendientes > 0:
        semMostrador.acquire()
        // Inicio sección crítica del mostrador
        disponibles = leerMostrador(producto)
        si disponibles > 0:
            cogidos = minimo(pendientes, disponibles)
            restarDeMostrador(producto, cogidos)
            pendientes = pendientes - cogidos
            imprimir("Cliente coge " + cogidos + " " + producto + ". Le faltan " + pendientes)
        si no:
            imprimir("No hay " + producto + " en el mostrador")
        // --- Fin seccionn critica del mostrador ---
        semMostrador.release()

        // Si aun le faltan productos
        si pendientes > 0:
            imprimir("Cliente se aparta y espera 10s...")
            dormir(10 * SEGUNDO)

    // Pagar en caja al completar el pedido
    precioUnidad = (producto == "pizza") ? 12 : 6
    totalPagar = cantidad * precioUnidad

    semCaja.acquire()
    // Inicio seccion critica de la caja
    si producto == "pizza":
        pizzasVendidas += cantidad
    si no:
        bocadillosVendidos += cantidad
    dineroRecaudado += totalPagar
    imprimir("Cliente paga " + totalPagar + " € y se va")
    // --- Fin seccion critica de la caja ---
    semCaja.release()
```