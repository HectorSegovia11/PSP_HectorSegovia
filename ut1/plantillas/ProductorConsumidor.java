class Almacen {
    private int stock = 0;
    private final int MAX_STOCK = 5;

    public synchronized void producir(String nombre) {
        while (stock >= MAX_STOCK) {
            try {
                System.out.println(nombre + " espera (Almacén lleno)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        stock++;
        System.out.println(nombre + " produce 1 unidad | Stock: " + stock + "/" + MAX_STOCK);
        notifyAll();
    }

    public synchronized void consumir(String nombre) {
        while (stock == 0) {
            try {
                System.out.println(nombre + " espera (Almacén vacío)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        stock--;
        System.out.println(nombre + " consume 1 unidad | Stock: " + stock + "/" + MAX_STOCK);
        notifyAll();
    }
}

class Productor extends Thread {
    private Almacen almacen;
    private String nombre;

    public Productor(Almacen almacen, String nombre) {
        this.almacen = almacen;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            almacen.producir(nombre);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

class Consumidor extends Thread {
    private Almacen almacen;
    private String nombre;

    public Consumidor(Almacen almacen, String nombre) {
        this.almacen = almacen;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            almacen.consumir(nombre);
            try {
                Thread.sleep(600);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

public class MainProductorConsumidor {
    public static void main(String[] args) throws InterruptedException {
        Almacen almacen = new Almacen();

        Productor p1 = new Productor(almacen, "Productor 1");
        Consumidor c1 = new Consumidor(almacen, "Consumidor 1");

        p1.start();
        c1.start();

        p1.join();
        c1.join();

        System.out.println("Producción y consumo finalizados.");
    }
}
