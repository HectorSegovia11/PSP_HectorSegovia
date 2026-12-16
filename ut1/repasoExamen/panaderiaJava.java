class Panaderia{
    int barras_actuales = 0;
    int MAXIMAS_BARRAS = 5;

    public synchronized void hornear(String panadero){
        while (barras_actuales >= MAXIMAS_BARRAS){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        barras_actuales++;
        System.out.println("El stock es de: " + barras_actuales);
        notifyAll();
    }
    public synchronized void comprar(String cliente){
        while (barras_actuales < 1){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        barras_actuales--;
        System.out.println("El stock es de: " + barras_actuales);
        notifyAll();
    }
}

class Panadero extends Thread {
    private Panaderia panaderia;
    private String nombre;

    public Panadero(Panaderia panaderia, String nombre) {
        this.panaderia = panaderia;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            panaderia.hornear(nombre);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

class Cliente extends Thread {
    private Panaderia panaderia;
    private String nombre;

    public Cliente(Panaderia panaderia, String nombre) {
        this.panaderia = panaderia;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            panaderia.comprar(nombre);
            try {
                Thread.sleep(600);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}


public class mainPanaderia {
    public static void main(String[] args) throws InterruptedException {
        Panaderia pan = new Panaderia();
        Panadero p1 = new Panadero(pan,"Pancracio");
        Cliente c1 = new Cliente(pan,"Roberto");
        Cliente c2 = new Cliente(pan,"Reymundo");
        p1.start();
        c1.start();
        c2.start();

        p1.join();
        c1.join();
        c2.join();
        System.out.println("Panaderia Cerrada");
    }
}
