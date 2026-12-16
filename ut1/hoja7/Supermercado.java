import java.util.Random;

class CajasSupermercado {
    // true = caja libre, false = caja ocupada
    private boolean[] cajasLibres = {true, true, true};

    public synchronized int entrarCaja(String cliente) {
        int cajaAsignada = -1;

        // Mientras no haya ninguna caja libre, el cliente espera
        while ((cajaAsignada = buscarCajaLibre()) == -1) {
            try {
                System.out.println(cliente + " esperando cola (todas las cajas ocupadas)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        cajasLibres[cajaAsignada] = false; // Ocupamos la caja
        System.out.println("--> " + cliente + " pasa a la CAJA " + (cajaAsignada + 1));
        return cajaAsignada; // Devolvemos el índice (0, 1 o 2) para que luego sepa cuál liberar
    }

    public synchronized void salirCaja(String cliente, int numCaja) {
        cajasLibres[numCaja] = true; // Liberamos su caja
        System.out.println("<-- " + cliente + " termina y deja libre la CAJA " + (numCaja + 1));
        notifyAll(); // Avisamos a los que esperan cola
    }

    private int buscarCajaLibre() {
        for (int i = 0; i < cajasLibres.length; i++) {
            if (cajasLibres[i]) {
                return i;
            }
        }
        return -1;
    }
}

class ClienteSuper extends Thread {
    private CajasSupermercado supermercado;
    private String nombre;

    public ClienteSuper(CajasSupermercado supermercado, String nombre) {
        this.supermercado = supermercado;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        int miCaja = supermercado.entrarCaja(nombre);
        try {
            int tiempo = new Random().nextInt(2001) + 1000; // 1 a 3 seg
            Thread.sleep(tiempo);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        supermercado.salirCaja(nombre, miCaja);
    }
}

public class Supermercado {
    public static void main(String[] args) throws InterruptedException {
        CajasSupermercado cajas = new CajasSupermercado();
        Thread[] clientes = new Thread[15];

        for (int i = 0; i < clientes.length; i++) {
            clientes[i] = new ClienteSuper(cajas, "Cliente " + (i + 1));
            clientes[i].start();
        }

        for (int i = 0; i < clientes.length; i++) {
            clientes[i].join();
        }

        System.out.println("Supermercado cerrado. Todos los clientes atendidos.");
    }
}
