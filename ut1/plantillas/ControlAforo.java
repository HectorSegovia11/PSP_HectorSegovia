class RecursoAforo {
    private int dentro = 0;
    private final int MAX = 4;

    public synchronized void entrar(String nombre) {
        while (dentro >= MAX) {
            try {
                System.out.println(nombre + " esperando...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        dentro++;
        System.out.println("--> " + nombre + " ENTRA (" + dentro + "/" + MAX + ")");
    }

    public synchronized void salir(String nombre) {
        dentro--;
        System.out.println("<-- " + nombre + " SALE (" + dentro + "/" + MAX + ")");
        notifyAll();
    }
}
