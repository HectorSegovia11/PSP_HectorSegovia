// 1. Aleatorio entre MIN y MAX (ambos incluidos)
int aleatorio = new java.util.Random().nextInt(MAX - MIN + 1) + MIN;

// 2. Pausar hilo X milisegundos
try {
    Thread.sleep(1500);
} catch (InterruptedException e) {
    e.printStackTrace();
}

// 3. Crear, lanzar y esperar N hilos en array
Thread[] hilos = new Thread[10];
for (int i = 0; i < hilos.length; i++) {
    hilos[i] = new MiHilo(recurso, "Hilo-" + (i + 1));
    hilos[i].start();
}
for (int i = 0; i < hilos.length; i++) {
    try {
        hilos[i].join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
}
