class Turnos {
    private int turno = 1; // Empieza el hilo 1

    public synchronized void accionHilo1() {
        while (turno != 1) {
            try { wait(); } catch (InterruptedException e) {}
        }
        System.out.println("Ejecuta Hilo 1 (TIC)");
        turno = 2; // Pasa el turno al 2
        notifyAll();
    }

    public synchronized void accionHilo2() {
        while (turno != 2) {
            try { wait(); } catch (InterruptedException e) {}
        }
        System.out.println("Ejecuta Hilo 2 (TAC)");
        turno = 1; // Devuelve el turno al 1
        notifyAll();
    }
}
