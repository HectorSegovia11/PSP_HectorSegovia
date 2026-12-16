import java.util.LinkedList;

class BufferCompartido {
    private LinkedList<Integer> cola = new LinkedList<>();
    private final int CAPACIDAD_MAX = 5;

    public synchronized void producir(int valor, String productor) {
        while (cola.size() >= CAPACIDAD_MAX) {
            try {
                System.out.println(productor + " espera (Buffer lleno)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        cola.add(valor);
        System.out.println(productor + " produce: " + valor + " | Total en buffer: " + cola.size());
        notifyAll();
    }

    public synchronized int consumir(String consumidor) {
        while (cola.isEmpty()) {
            try {
                System.out.println(consumidor + " espera (Buffer vacío)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        int valor = cola.removeFirst();
        System.out.println(consumidor + " consume: " + valor + " | Total en buffer: " + cola.size());
        notifyAll();
        return valor;
    }
}

class Productor extends Thread {
    private BufferCompartido buffer;
    public Productor(BufferCompartido buffer) { this.buffer = buffer; }

    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            buffer.producir(i, "Productor");
            try { Thread.sleep(300); } catch (InterruptedException e) {}
        }
    }
}

class Consumidor extends Thread {
    private BufferCompartido buffer;
    public Consumidor(BufferCompartido buffer) { this.buffer = buffer; }

    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            buffer.consumir("Consumidor");
            try { Thread.sleep(600); } catch (InterruptedException e) {}
        }
    }
}

public class PlantillaProductorConsumidor {
    public static void main(String[] args) throws InterruptedException {
        BufferCompartido buffer = new BufferCompartido();
        Productor p = new Productor(buffer);
        Consumidor c = new Consumidor(buffer);

        p.start();
        c.start();

        p.join();
        c.join();
        System.out.println("Producción y consumo terminados.");
    }
}
