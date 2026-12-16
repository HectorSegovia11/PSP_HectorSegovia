public static void main(String[] args) throws InterruptedException {
    EstacionITV estacion = new EstacionITV();
    Vehiculo[] coches = new Vehiculo[10]; // Cambia 10 por los que pida el enunciado

    // 1. Crear y arrancar todos a la vez (en paralelo)
    for (int i = 0; i < coches.length; i++) {
        coches[i] = new Vehiculo("Coche " + (i + 1), estacion);
        coches[i].start();
    }

    // 2. Esperar a que todos terminen (siempre en un segundo bucle separado)
    for (int i = 0; i < coches.length; i++) {
        coches[i].join();
    }

    System.out.println("Todos han terminado. Total: " + estacion.getTotalrevisados());
}
